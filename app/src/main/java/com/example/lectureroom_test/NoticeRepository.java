package com.example.lectureroom_test;

import android.util.Log;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 공지사항을 Firestore(notices 컬렉션)로 관리
public class NoticeRepository {

    private static final String TAG = "NoticeRepository";
    private static final String COLLECTION = "notices";

    private static NoticeRepository instance;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference noticesRef = db.collection(COLLECTION);
    private final List<Notice> notices = new ArrayList<>();

    private boolean ready = false;
    private final List<OnReadyListener> readyListeners = new ArrayList<>();

    public interface OnReadyListener {
        void onReady();
    }

    private NoticeRepository() {
        listenForChanges();
    }

    public static synchronized NoticeRepository getInstance() {
        if (instance == null) {
            instance = new NoticeRepository();
        }
        return instance;
    }

    public void addOnReadyListener(OnReadyListener listener) {
        if (ready) {
            listener.onReady();
        } else {
            readyListeners.add(listener);
        }
    }

    private void listenForChanges() {
        noticesRef.addSnapshotListener((QuerySnapshot snapshot, FirebaseFirestoreException error) -> {
            if (error != null) {
                Log.e(TAG, "공지사항 동기화 실패", error);
                return;
            }
            if (snapshot == null) return;

            notices.clear();
            for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                notices.add(Notice.fromSnapshot(doc));
            }

            Collections.sort(notices, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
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

    public List<Notice> getNotices() {
        return notices;
    }

    public void addNotice(Notice notice) {
        notices.add(0, notice);
        noticesRef.document(notice.getId()).set(notice.toMap())
                .addOnFailureListener(e -> Log.e(TAG, "공지 등록 실패: " + notice.getId(), e));
    }
}
