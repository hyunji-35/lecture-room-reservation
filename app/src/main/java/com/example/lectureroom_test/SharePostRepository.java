package com.example.lectureroom_test;

import android.util.Log;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 강의실 공유 게시글을 Firestore(sharePosts 컬렉션)로 관리
public class SharePostRepository {

    private static final String TAG = "SharePostRepository";
    private static final String COLLECTION = "sharePosts";

    private static SharePostRepository instance;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference postsRef = db.collection(COLLECTION);
    private final List<MainSharePost> posts = new ArrayList<>();

    private boolean ready = false;
    private final List<OnReadyListener> readyListeners = new ArrayList<>();

    public interface OnReadyListener {
        void onReady();
    }

    private SharePostRepository() {
        listenForChanges();
    }

    public static synchronized SharePostRepository getInstance() {
        if (instance == null) {
            instance = new SharePostRepository();
        }
        return instance;
    }

    public boolean isReady() {
        return ready;
    }

    public void addOnReadyListener(OnReadyListener listener) {
        if (ready) {
            listener.onReady();
        } else {
            readyListeners.add(listener);
        }
    }

    private void listenForChanges() {
        postsRef.addSnapshotListener((QuerySnapshot snapshot, FirebaseFirestoreException error) -> {
            if (error != null) {
                Log.e(TAG, "공유글 동기화 실패", error);
                return;
            }
            if (snapshot == null) return;

            if (snapshot.isEmpty() && !ready) {

                markReady();
                return;
            }

            posts.clear();
            for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                posts.add(MainSharePost.fromSnapshot(doc));
            }
            sortPosts();
            markReady();
        });
    }

    private void markReady() {
        if (ready) return;
        ready = true;
        for (OnReadyListener l : readyListeners) {
            l.onReady();
        }
        readyListeners.clear();
    }

    public List<MainSharePost> getPosts() {
        return posts;
    }

    private void sortPosts() {
        Collections.sort(posts, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
    }

    public void addPost(MainSharePost post) {
        posts.add(0, post);
        sortPosts();
        postsRef.document(post.getId()).set(post.toMap())
                .addOnFailureListener(e -> Log.e(TAG, "공유글 등록 실패: " + post.getId(), e));
    }

    public void updateCount(String id, int currentCount) {
        if (id == null) return;
        postsRef.document(id).update("currentCount", currentCount)
                .addOnFailureListener(e -> Log.e(TAG, "인원 수 업데이트 실패: " + id, e));
    }

    public MainSharePost getById(String id) {
        if (id == null) return null;
        for (MainSharePost post : posts) {
            if (id.equals(post.getId())) return post;
        }
        return null;
    }

    public void removeById(String id) {
        if (id == null) return;
        posts.removeIf(post -> id.equals(post.getId()));
        postsRef.document(id).delete()
                .addOnFailureListener(e -> Log.e(TAG, "공유글 삭제 실패: " + id, e));
    }

    public void replacePost(String id, MainSharePost newPost) {
        if (id == null) return;
        newPost.setId(id);

        boolean found = false;
        for (int i = 0; i < posts.size(); i++) {
            if (id.equals(posts.get(i).getId())) {
                posts.set(i, newPost);
                found = true;
                break;
            }
        }
        if (!found) {

            posts.add(0, newPost);
        }
        sortPosts();

        postsRef.document(id).set(newPost.toMap())
                .addOnFailureListener(e -> Log.e(TAG, "공유글 수정 실패: " + id, e));
    }
}