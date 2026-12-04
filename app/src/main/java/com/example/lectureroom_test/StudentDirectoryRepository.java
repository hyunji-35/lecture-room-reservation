package com.example.lectureroom_test;

import com.google.firebase.firestore.FirebaseFirestore;

// 학생 명부(students 컬렉션) 조회
public class StudentDirectoryRepository {

    private static final String COLLECTION = "students";

    private static StudentDirectoryRepository instance;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private StudentDirectoryRepository() {}

    public static synchronized StudentDirectoryRepository getInstance() {
        if (instance == null) {
            instance = new StudentDirectoryRepository();
        }
        return instance;
    }

    public interface LookupCallback {

        void onResult(boolean found, String name, String password);
        void onError(Exception e);
    }

    public void lookup(String studentId, LookupCallback callback) {
        db.collection(COLLECTION).document(studentId).get()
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
