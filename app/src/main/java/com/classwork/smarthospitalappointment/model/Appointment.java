package com.classwork.smarthospitalappointment.model;

public class Appointment {
    public static final String PENDING = "pending";
    public static final String CONFIRMED = "confirmed";
    public static final String COMPLETED = "completed";
    public static final String CANCELLED = "cancelled";
    public static final String REJECTED = "rejected";

    private final String id;
    private final String patientId;
    private String patientName;
    private final String doctorId;
    private final String doctorName;
    private final String specialty;
    private String date; // yyyy-MM-dd
    private String time; // e.g. 10:30 AM
    private String status;
    private final int token;
    private String reason;
    private String doctorNotes;
    private int rating; // 0 = not rated, 1..5 = stars
    private String reviewComment;

    public Appointment(String id, String patientId, String patientName, String doctorId,
                       String doctorName, String specialty, String date, String time,
                       String status, int token) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialty = specialty;
        this.date = date;
        this.time = time;
        this.status = status;
        this.token = token;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public String getSpecialty() { return specialty; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
    public int getToken() { return token; }
    public String getReason() { return reason; }
    public String getDoctorNotes() { return doctorNotes; }
    public int getRating() { return rating; }
    public String getReviewComment() { return reviewComment; }

    public void setPatientName(String patientName) { this.patientName = patientName; }
    public void setDate(String date) { this.date = date; }
    public void setTime(String time) { this.time = time; }
    public void setStatus(String status) { this.status = status; }
    public void setReason(String reason) { this.reason = reason; }
    public void setDoctorNotes(String doctorNotes) { this.doctorNotes = doctorNotes; }
    public void setRating(int rating) { this.rating = rating; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
}
