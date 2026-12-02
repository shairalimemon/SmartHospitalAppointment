package com.classwork.smarthospitalappointment.model;

import com.classwork.smarthospitalappointment.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class Doctor {
    private final String id;
    private String name;
    private String specialty;
    private String department;
    private int experience;
    private double rating;
    private int ratingCount;
    private int fee;
    private List<String> availableDays;
    private String photoUri;

    public Doctor(String id, String name, String specialty, String department,
                  int experience, double rating, int fee, List<String> availableDays) {
        this(id, name, specialty, department, experience, rating, rating > 0 ? 10 : 0, fee, availableDays);
    }

    public Doctor(String id, String name, String specialty, String department,
                  int experience, double rating, int ratingCount, int fee, List<String> availableDays) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.department = department;
        this.experience = experience;
        this.rating = rating;
        this.ratingCount = ratingCount;
        this.fee = fee;
        this.availableDays = new ArrayList<>(availableDays);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public String getDepartment() { return department; }
    public int getExperience() { return experience; }
    public double getRating() { return rating; }
    public int getRatingCount() { return ratingCount; }
    public int getFee() { return fee; }
    public List<String> getAvailableDays() { return availableDays; }
    public String getPhotoUri() { return photoUri; }

    public void setName(String name) { this.name = name; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public void setDepartment(String department) { this.department = department; }
    public void setExperience(int experience) { this.experience = experience; }
    public void setRating(double rating) { this.rating = rating; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
    public void setFee(int fee) { this.fee = fee; }
    public void setAvailableDays(List<String> days) { this.availableDays = new ArrayList<>(days); }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public String getInitials() { return Utils.initials(name); }
}
