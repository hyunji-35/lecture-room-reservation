package com.example.lectureroom_test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.google.firebase.firestore.DocumentSnapshot;

// 알림 모델. 조교 알림은 전원 방송 방식(BROADCAST_ASSISTANTS_ID)으로 처리
public class AppNotification {

    public static final String BROADCAST_ASSISTANTS_ID = "ALL_ASSISTANTS";

    private final String id;
    private final String studentId;
    private final String message;
    private final long timestamp;
    private final boolean read;

    public AppNotification(String studentId, String message, long timestamp) {
        this(UUID.randomUUID().toString(), studentId, message, timestamp, false);
    }

    public AppNotification(String id, String studentId, String message, long timestamp, boolean read) {
        this.id = id;
        this.studentId = studentId;
        this.message = message;
        this.timestamp = timestamp;
        this.read = read;
    }

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }
    public boolean isRead() { return read; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("studentId", studentId);
        map.put("message", message);
        map.put("timestamp", timestamp);
        map.put("read", read);
        return map;
    }

    public static AppNotification fromSnapshot(DocumentSnapshot doc) {
        Long ts = doc.getLong("timestamp");
        Boolean readValue = doc.getBoolean("read");

        boolean read = readValue == null || readValue;
        return new AppNotification(
                doc.getId(),
                doc.getString("studentId"),
                doc.getString("message"),
                ts == null ? 0L : ts,
                read);
    }
}