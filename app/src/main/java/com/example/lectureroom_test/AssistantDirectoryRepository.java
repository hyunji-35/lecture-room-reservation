package com.example.lectureroom_test;

import com.google.firebase.firestore.FirebaseFirestore;

// 조교 명부(assistants 컬렉션) 조회. 학생 명부와는 분리해서 관리
public class AssistantDirectoryRepository {

    private static final String COLLECTION = "assistants";

    private static AssistantDirectoryRepository instance;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private AssistantDirectoryRepository() {}

    public static synchronized AssistantDirectoryRepository getInstance() {
        if (instance == null) {
            instance = new AssistantDirectoryRepository();
        }
        return instance;
    }

    public interface LookupCallback {

        void onResult(boolean found, String name, String password);
        void onError(Exception e);
    }

    public void lookup(String assistantId, LookupCallback callback) {
        db.collection(COLLECTION).document(assistantId).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        callback.onResult(false, null, null);
                        return;
                    }
                    callback.onResult(true, doc.getString("name"), doc.getString("password"));
                })
                .addOnFailureListener(callback::onError);
    }
}
