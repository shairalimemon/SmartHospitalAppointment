package com.classwork.smarthospitalappointment.model;

public class AppNotification {
    private final String userId;
    private final String title;
    private final String message;
    private final String time;
    private boolean read;

    public AppNotification(String userId, String title, String message, String time) {
        this(userId, title, message, time, false);
    }

    public AppNotification(String userId, String title, String message, String time, boolean read) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.time = time;
        this.read = read;
    }

    public String getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getTime() { return time; }
    public boolean isRead() { return read; }

    public void setRead(boolean read) { this.read = read; }
}
