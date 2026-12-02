package com.classwork.smarthospitalappointment.model;

public class User {
    public static final String PATIENT = "patient";
    public static final String DOCTOR = "doctor";
    public static final String ADMIN = "admin";

    private final String id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String photoUri;
    private String gender;
    private String age;
    private String bloodGroup;
    private String address;
    private String emergencyContact;
    private String medicalNotes;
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
    public String getPhotoUri() { return photoUri; }
    public String getGender() { return gender; }
    public String getAge() { return age; }
    public String getBloodGroup() { return bloodGroup; }
    public String getAddress() { return address; }
    public String getEmergencyContact() { return emergencyContact; }
    public String getMedicalNotes() { return medicalNotes; }
    public String getRole() { return role; }
    public String getDoctorId() { return doctorId; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }
    public void setGender(String gender) { this.gender = gender; }
    public void setAge(String age) { this.age = age; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public void setAddress(String address) { this.address = address; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public void setMedicalNotes(String medicalNotes) { this.medicalNotes = medicalNotes; }
}
