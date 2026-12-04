package com.example.lectureroom_test;

public class MainRoom {

    public enum Status {
        IN_USE("사용 중", R.color.brand_blue),
        IN_CLASS("수업 중", R.color.brand_red),
        AVAILABLE("비어있음", R.color.brand_green);

        final String label;
        final int colorRes;

        Status(String label, int colorRes){
            this.label = label;
            this.colorRes = colorRes;
        }
    }

    private String roomName;
    private String floor;
    private Status status;

    public MainRoom(String roomName, String floor, Status status) {
        this.roomName = roomName;
        this.floor = floor;
        this.status = status;
    }

    public String getRoomName() { return roomName; }
    public String getFloor() { return floor; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
