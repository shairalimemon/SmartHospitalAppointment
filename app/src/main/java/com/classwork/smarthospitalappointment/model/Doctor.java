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
    private int fee;
    private List<String> availableDays;

    public Doctor(String id, String name, String specialty, String department,
                  int experience, double rating, int fee, List<String> availableDays) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.department = department;
        this.experience = experience;
        this.rating = rating;
        this.fee = fee;
        this.availableDays = new ArrayList<>(availableDays);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public String getDepartment() { return department; }
    public int getExperience() { return experience; }
    public double getRating() { return rating; }
    public int getFee() { return fee; }
    public List<String> getAvailableDays() { return availableDays; }

    public void setName(String name) { this.name = name; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public void setDepartment(String department) { this.department = department; }
    public void setExperience(int experience) { this.experience = experience; }
    public void setFee(int fee) { this.fee = fee; }
    public void setAvailableDays(List<String> days) { this.availableDays = new ArrayList<>(days); }

    public String getInitials() { return Utils.initials(name); }
}
