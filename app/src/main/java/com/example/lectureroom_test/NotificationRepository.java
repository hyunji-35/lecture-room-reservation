package com.example.lectureroom_test;

import android.util.Log;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 알림(AppNotification)을 Firestore(notifications 컬렉션)로 관리
public class NotificationRepository {

    private static final String TAG = "NotificationRepository";
    private static final String COLLECTION = "notifications";

    private static NotificationRepository instance;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference notificationsRef = db.collection(COLLECTION);

    private NotificationRepository() {}

    public static synchronized NotificationRepository getInstance() {
        if (instance == null) {
            instance = new NotificationRepository();
        }
        return instance;
    }

    public interface OnNotificationsChanged {
        void onChanged(List<AppNotification> notifications);
    }

    public ListenerRegistration listenForStudent(String studentId, OnNotificationsChanged callback) {
        Query query;
        if (UserSession.getInstance().isAssistant()) {
            query = notificationsRef.whereIn("studentId",
                    java.util.Arrays.asList(studentId, AppNotification.BROADCAST_ASSISTANTS_ID));
        } else {
            query = notificationsRef.whereEqualTo("studentId", studentId);
        }
        return query.addSnapshotListener((snapshot, error) -> {
            if (error != null) {

                Log.e(TAG, "알림 동기화 실패 (studentId=" + studentId + ")", error);
                return;
            }
            if (snapshot == null) return;

            List<AppNotification> list = new ArrayList<>();
            for (com.google.firebase.firestore.DocumentSnapshot doc : snapshot.getDocuments()) {
                list.add(AppNotification.fromSnapshot(doc));
            }

            Collections.sort(list, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
            callback.onChanged(list);
        });
    }

    public void addNotification(AppNotification notification) {
        addNotification(notification, true);
    }

    private void addNotification(AppNotification notification, boolean allowRetry) {
        notificationsRef.document(notification.getId()).set(notification.toMap())
                .addOnSuccessListener(v -> Log.d(TAG, "알림 생성 성공: " + notification.getId()
                        + " (studentId=" + notification.getStudentId() + ")"))
                .addOnFailureListener(e -> {

                    Log.e(TAG, "알림 생성 실패: " + notification.getId()
                            + " (studentId=" + notification.getStudentId() + ")", e);

                    if (allowRetry) {
                        addNotification(notification, false);
                    }
                });
    }

    public void markAsRead(List<String> notificationIds) {
        if (notificationIds == null || notificationIds.isEmpty()) return;
        com.google.firebase.firestore.WriteBatch batch = db.batch();
        for (String id : notificationIds) {
            batch.update(notificationsRef.document(id), "read", true);
        }
        batch.commit().addOnFailureListener(e -> Log.e(TAG, "알림 읽음 처리 실패", e));
    }
}