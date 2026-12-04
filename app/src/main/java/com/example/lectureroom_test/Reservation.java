package com.example.lectureroom_test;

public class Reservation {

    private String room;
    private String date;
    private String time;
    private boolean shared;
    private String status;

    public Reservation(String room, String date, String time, boolean shared, String status) {
        this.room = room;
        this.date = date;
        this.time = time;
        this.shared = shared;
        this.status = status;
    }

    public String getRoom() {
        return room;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public boolean isShared() {
        return shared;
    }

    public String getStatus() {
        return status;
    }
}
