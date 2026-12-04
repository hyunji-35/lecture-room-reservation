package com.example.lectureroom_test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.google.firebase.firestore.DocumentSnapshot;

// 공지사항 모델. 조교가 작성하고 학생은 최신순으로 확인
public class Notice {

    private final String id;
    private final String message;
    private final long timestamp;

    public Notice(String message, long timestamp) {
        this(UUID.randomUUID().toString(), message, timestamp);
    }

    public Notice(String id, String message, long timestamp) {
        this.id = id;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("message", message);
        map.put("timestamp", timestamp);
        return map;
    }

    public static Notice fromSnapshot(DocumentSnapshot doc) {
        Long ts = doc.getLong("timestamp");
        return new Notice(doc.getId(), doc.getString("message"), ts == null ? 0L : ts);
    }
}