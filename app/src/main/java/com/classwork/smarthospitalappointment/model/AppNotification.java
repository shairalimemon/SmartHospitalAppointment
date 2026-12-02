package com.classwork.smarthospitalappointment.model;

public class AppNotification {
    private final String userId;
    private final String title;
    private final String message;
    private final String time;

    public AppNotification(String userId, String title, String message, String time) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.time = time;
    }

    public String getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getTime() { return time; }
}
