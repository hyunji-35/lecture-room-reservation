package com.example.lectureroom_test;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashSet;
import java.util.Set;

// 로그인 중 새 알림을 실시간으로 감지해서 시스템 알림 표시
public class NotificationPushWatcher {

    private static ListenerRegistration registration;

    private static final Set<String> alreadyNotifiedIds = new HashSet<>();

    private NotificationPushWatcher() {}

    public static void start() {
        stop();
        alreadyNotifiedIds.clear();

        String myId = UserSession.getInstance().getStudentId();
        if (myId == null) return;

        registration = NotificationRepository.getInstance().listenForStudent(myId, list -> {
            for (AppNotification n : list) {

                if (n.isRead() || alreadyNotifiedIds.contains(n.getId())) continue;
                alreadyNotifiedIds.add(n.getId());

                NotificationHelper.showSystemNotification(AppContext.get(), titleFor(n.getMessage()), n.getMessage());
            }
        });
    }

    private static String titleFor(String message) {
        if (message == null) return "새 알림";
        if (message.contains("수락")) return "예약 수락";
        if (message.contains("거절")) return "예약 거절";
        if (message.contains("신청")) return "새 예약 신청";
        if (message.contains("수정")) return "예약 수정";
        if (message.contains("취소")) return "예약 취소";
        return "새 알림";
    }

    public static void stop() {
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }
}
