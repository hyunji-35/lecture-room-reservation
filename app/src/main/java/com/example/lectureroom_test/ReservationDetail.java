package com.example.lectureroom_test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.google.firebase.firestore.DocumentSnapshot;

// 예약 한 건의 전체 정보를 담는 모델
public class ReservationDetail {

    public static class Student {
        private String studentId;
        private String name;

        public Student(String studentId, String name) {
            this.studentId = studentId;
            this.name = name;
        }

        public String getStudentId() { return studentId; }
        public String getName() { return name; }
    }

    private final String id;
    private String room;
    private String date;
    private int startHour, startMinute, endHour, endMinute;
    private int headCount;
    private List<Student> students;
    private String reason;
    private boolean shared;
    private String sharePostId;
    private boolean past;

    private String ownerId;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    private String status = STATUS_PENDING;

    private String rejectReason;

    public ReservationDetail(String room, String date,
                             int startHour, int startMinute, int endHour, int endMinute,
                             int headCount, List<Student> students, String reason,
                             boolean shared, boolean past) {
        this(UUID.randomUUID().toString(), room, date, startHour, startMinute, endHour, endMinute,
                headCount, students, reason, shared, null, past);
    }

    public ReservationDetail(String id, String room, String date,
                             int startHour, int startMinute, int endHour, int endMinute,
                             int headCount, List<Student> students, String reason,
                             boolean shared, String sharePostId, boolean past) {
        this.id = id;
        this.room = room;
        this.date = date;
        this.startHour = startHour;
        this.startMinute = startMinute;
        this.endHour = endHour;
        this.endMinute = endMinute;
        this.headCount = headCount;
        this.students = students != null ? students : new ArrayList<>();
        this.reason = reason;
        this.shared = shared;
        this.sharePostId = sharePostId;
        this.past = past;
    }

    public String getId() { return id; }
    public String getRoom() { return room; }
    public String getDate() { return date; }
    public int getStartHour() { return startHour; }
    public int getStartMinute() { return startMinute; }
    public int getEndHour() { return endHour; }
    public int getEndMinute() { return endMinute; }
    public int getHeadCount() { return headCount; }
    public List<Student> getStudents() { return students; }
    public String getReason() { return reason; }
    public boolean isShared() { return shared; }
    public String getSharePostId() { return sharePostId; }
    public void setSharePostId(String sharePostId) { this.sharePostId = sharePostId; }
    public boolean isPast() { return past; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getTimeText() {
        return String.format(Locale.getDefault(), "%02d:%02d~%02d:%02d",
                startHour, startMinute, endHour, endMinute);
    }

    public Reservation toReservation() {
        return new Reservation(room, date, getTimeText(), shared, status);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("room", room);
        map.put("date", date);
        map.put("startHour", startHour);
        map.put("startMinute", startMinute);
        map.put("endHour", endHour);
        map.put("endMinute", endMinute);
        map.put("headCount", headCount);
        map.put("reason", reason);
        map.put("shared", shared);
        map.put("sharePostId", sharePostId);
        map.put("past", past);
        map.put("status", status);
        map.put("ownerId", ownerId);
        map.put("rejectReason", rejectReason);

        List<Map<String, Object>> studentMaps = new ArrayList<>();
        for (Student s : students) {
            Map<String, Object> sm = new HashMap<>();
            sm.put("studentId", s.getStudentId());
            sm.put("name", s.getName());
            studentMaps.add(sm);
        }
        map.put("students", studentMaps);
        return map;
    }

    public static ReservationDetail fromSnapshot(DocumentSnapshot doc) {
        List<Student> studentList = new ArrayList<>();
        List<Map<String, Object>> rawStudents = (List<Map<String, Object>>) doc.get("students");
        if (rawStudents != null) {
            for (Map<String, Object> sm : rawStudents) {
                studentList.add(new Student(
                        String.valueOf(sm.get("studentId")),
                        String.valueOf(sm.get("name"))));
            }
        }

        Long startHour = doc.getLong("startHour");
        Long startMinute = doc.getLong("startMinute");
        Long endHour = doc.getLong("endHour");
        Long endMinute = doc.getLong("endMinute");
        Long headCount = doc.getLong("headCount");
        Boolean shared = doc.getBoolean("shared");
        Boolean past = doc.getBoolean("past");

        ReservationDetail detail = new ReservationDetail(
                doc.getId(),
                doc.getString("room"),
                doc.getString("date"),
                startHour == null ? 0 : startHour.intValue(),
                startMinute == null ? 0 : startMinute.intValue(),
                endHour == null ? 0 : endHour.intValue(),
                endMinute == null ? 0 : endMinute.intValue(),
                headCount == null ? 0 : headCount.intValue(),
                studentList,
                doc.getString("reason"),
                shared != null && shared,
                doc.getString("sharePostId"),
                past != null && past)
                .withStatus(doc.getString("status"));
        detail.setOwnerId(doc.getString("ownerId"));
        detail.setRejectReason(doc.getString("rejectReason"));
        return detail;
    }

    private ReservationDetail withStatus(String status) {
        this.status = status != null ? status : STATUS_APPROVED;
        return this;
    }
}