package com.classwork.smarthospitalappointment.model;

public class User {
    public static final String PATIENT = "patient";
    public static final String DOCTOR = "doctor";
    public static final String ADMIN = "admin";

    private final String id;
    private String name;
    private final String email;
    private final String password;
    private String phone;
    private final String role;
    private final String doctorId; // only for doctor accounts

    public User(String id, String name, String email, String password,
                String role, String doctorId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;

        this.role = role;
        this.doctorId = doctorId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getDoctorId() { return doctorId; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
}
