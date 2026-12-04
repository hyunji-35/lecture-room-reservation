package com.example.lectureroom_test;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.google.firebase.firestore.DocumentSnapshot;

public class MainSharePost {
    private String id;
    private String author;
    private String room;
    private String date;
    private String time;
    private String purpose;
    private String title;
    private List<String> tags;
    private int currentCount;
    private int maxCount;
    private boolean joinedByViewer;

    private long createdAt;

    public MainSharePost(String author, String room, String date, String time, String purpose,
                         String title, List<String> tags, int currentCount, int maxCount) {
        this.id = UUID.randomUUID().toString();
        this.author = author;
        this.room = room;
        this.date = date;
        this.time = time;
        this.purpose = purpose;
        this.title = title;
        this.tags = tags;
        this.currentCount = currentCount;
        this.maxCount = maxCount;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAuthor() { return author; }
    public String getRoom() { return room; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getPurpose() { return purpose; }
    public String getTitle() { return title; }
    public List<String> getTags() { return tags; }
    public int getCurrentCount() { return currentCount; }
    public int getMaxCount() { return maxCount; }
    public String getCountText() { return currentCount + " / " + maxCount; }
    public boolean isFull() { return currentCount >= maxCount; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isJoinedByViewer() { return joinedByViewer; }

    public boolean isReservationPast() {
        if (date == null || time == null) return false;
        try {
            String[] dateParts = date.trim().split("\\.");
            if (dateParts.length != 3) return false;
            int year = Integer.parseInt(dateParts[0].trim());
            int month = Integer.parseInt(dateParts[1].trim());
            int day = Integer.parseInt(dateParts[2].trim());

            String endTimeText = time.contains("~") ? time.split("~")[1].trim() : time.trim();
            String[] timeParts = endTimeText.split(":");
            if (timeParts.length != 2) return false;
            int hour = Integer.parseInt(timeParts[0].trim());
            int minute = Integer.parseInt(timeParts[1].trim());

            java.util.Calendar end = java.util.Calendar.getInstance(TimeUtils.KST);
            end.set(year, month - 1, day, hour, minute, 0);
            end.set(java.util.Calendar.MILLISECOND, 0);

            return TimeUtils.nowInKst().getTimeInMillis() >= end.getTimeInMillis();
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean toggleJoin() {
        if (!joinedByViewer) {
            if (isFull()) return false;
            currentCount++;
            joinedByViewer = true;
        } else {
            currentCount--;
            joinedByViewer = false;
        }
        return true;
    }

    public String getHeaderDateText() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault());
        sdf.setTimeZone(TimeUtils.KST);
        return sdf.format(new Date(createdAt));
    }

    public String getAuthorNameOnly() {
        if (author == null) return author;
        int parenIndex = author.indexOf('(');
        if (parenIndex == -1) return author;
        return author.substring(0, parenIndex).trim();
    }

    public static int colorForTag(String tag) {
        switch (tag) {
            case "공부": return R.color.tag_study;
            case "소통": return R.color.tag_talk;
            case "회의": return R.color.tag_meeting;
            default: return R.color.tag_free;
        }
    }

    public static int drawableForTag(String tag, boolean filled) {
        switch (tag) {
            case "공부":
                return filled ? R.drawable.bg_tag_study : R.drawable.bg_tag_study_outline;
            case "소통":
                return filled ? R.drawable.bg_tag_talk : R.drawable.bg_tag_talk_outline;
            case "회의":
                return filled ? R.drawable.bg_tag_meeting : R.drawable.bg_tag_meeting_outline;
            default:
                return filled ? R.drawable.bg_tag_free : R.drawable.bg_tag_free_outline;
        }
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("author", author);
        map.put("room", room);
        map.put("date", date);
        map.put("time", time);
        map.put("purpose", purpose);
        map.put("title", title);
        map.put("tags", tags);
        map.put("currentCount", currentCount);
        map.put("maxCount", maxCount);
        map.put("joinedByViewer", joinedByViewer);
        map.put("createdAt", createdAt);
        return map;
    }

    public static MainSharePost fromSnapshot(DocumentSnapshot doc) {
        List<String> tags = (List<String>) doc.get("tags");
        if (tags == null) tags = new ArrayList<>();

        Long currentCount = doc.getLong("currentCount");
        Long maxCount = doc.getLong("maxCount");
        Boolean joinedByViewer = doc.getBoolean("joinedByViewer");
        Long createdAt = doc.getLong("createdAt");

        MainSharePost post = new MainSharePost(
                doc.getString("author"),
                doc.getString("room"),
                doc.getString("date"),
                doc.getString("time"),
                doc.getString("purpose"),
                doc.getString("title"),
                tags,
                currentCount == null ? 0 : currentCount.intValue(),
                maxCount == null ? 0 : maxCount.intValue());
        post.setId(doc.getId());
        post.joinedByViewer = joinedByViewer != null && joinedByViewer;

        if (createdAt != null) {
            post.createdAt = createdAt;
        }
        return post;
    }
}
