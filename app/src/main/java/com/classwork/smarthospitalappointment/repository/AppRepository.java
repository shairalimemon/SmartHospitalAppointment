package com.classwork.smarthospitalappointment.repository;

import android.content.Context;

import com.classwork.smarthospitalappointment.model.AppNotification;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.utils.Utils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * All app data lives here and is automatically persisted to app-private JSON storage.
 */
public class AppRepository {

    public static final String[] DEPARTMENTS = {
            "Cardiology", "Dental", "Neurology", "Pediatrics",
            "Orthopedics", "Dermatology", "General Medicine"};

    public static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public static final String[] GENDERS = {"Male", "Female", "Other"};

    public static final String[] BLOOD_GROUPS = {
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    public static final String[] SLOTS = {
            "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM",
            "12:00 PM", "12:30 PM", "01:00 PM", "01:30 PM", "02:00 PM", "02:30 PM"};

    public static final String GROUP_UPCOMING = "upcoming";
    public static final String GROUP_PAST = "past";
    public static final String GROUP_CANCELLED = "cancelled";

    private static final String STORAGE_FILE = "smart_hospital_data.json";

    private static AppRepository instance;
    private static File storageFile;

    public static synchronized void init(Context context) {
        if (context != null) {
            storageFile = new File(context.getApplicationContext().getFilesDir(), STORAGE_FILE);
        }
        if (instance == null) {
            instance = new AppRepository();
        }
    }

    public static synchronized AppRepository get() {
        if (instance == null) instance = new AppRepository();
        return instance;
    }

    private final List<User> users = new ArrayList<>();
    private final List<Doctor> doctors = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<AppNotification> notifications = new ArrayList<>();
    private int idCounter = 100;
    private int tokenCounter = 20;

    private AppRepository() {
        if (!loadFromDisk()) {
            seed();
            save();
        }
    }

    // ------------------------------------------------------------ sample data

    private static List<String> days(String... d) {
        return new ArrayList<>(Arrays.asList(d));
    }

    private void seed() {
        List<String> sixDays = days("Mon", "Tue", "Wed", "Thu", "Fri", "Sat");
        List<String> weekdays = days("Mon", "Tue", "Wed", "Thu", "Fri");
        List<String> allWeek = days("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");

        doctors.add(new Doctor("d1", "Dr. Ayesha Khan", "Cardiologist", "Cardiology", 12, 4.8, 2000, sixDays));
        doctors.add(new Doctor("d2", "Dr. Hira Ansari", "Heart Specialist", "Cardiology", 7, 4.5, 1800, weekdays));
        doctors.add(new Doctor("d3", "Dr. Bilal Memon", "Dentist", "Dental", 8, 4.6, 1200, allWeek));
        doctors.add(new Doctor("d4", "Dr. Farhan Siddiqui", "Orthodontist", "Dental", 10, 4.7, 1500, sixDays));
        doctors.add(new Doctor("d5", "Dr. Sana Qureshi", "Neurologist", "Neurology", 15, 4.9, 2500, weekdays));
        doctors.add(new Doctor("d6", "Dr. Nida Abbasi", "Neurologist", "Neurology", 6, 4.4, 2000, sixDays));
        doctors.add(new Doctor("d7", "Dr. Imran Shaikh", "Child Specialist", "Pediatrics", 11, 4.7, 1500, allWeek));
        doctors.add(new Doctor("d8", "Dr. Usman Raza", "Pediatrician", "Pediatrics", 5, 4.3, 1000, weekdays));
        doctors.add(new Doctor("d9", "Dr. Zara Hussain", "Bone Specialist", "Orthopedics", 9, 4.5, 1800, sixDays));
        doctors.add(new Doctor("d10", "Dr. Kamran Lashari", "Skin Specialist", "Dermatology", 7, 4.4, 1500, weekdays));
        doctors.add(new Doctor("d11", "Dr. Mehwish Tariq", "General Physician", "General Medicine", 10, 4.6, 1000, allWeek));

        // Demo accounts (password for all: 123456)
        users.add(new User("u1", "Sherry", "patient@test.com", "123456", User.PATIENT, null));
        users.add(new User("u2", "Dr. Ayesha Khan", "doctor@test.com", "123456", User.DOCTOR, "d1"));
        users.add(new User("u3", "Admin", "admin@test.com", "123456", User.ADMIN, null));

        Appointment a1 = addSeedAppointment("u1", "Sherry", "d1", 1, "10:30 AM", Appointment.CONFIRMED, 7);
        a1.setReason("Routine heart checkup");
        Appointment a2 = addSeedAppointment("u1", "Sherry", "d3", 3, "12:00 PM", Appointment.PENDING, 8);
        a2.setReason("Dental cleaning & sensitivity");
        Appointment a3 = addSeedAppointment("u1", "Sherry", "d5", -2, "09:00 AM", Appointment.COMPLETED, 3);
        a3.setReason("Frequent headaches");
        a3.setDoctorNotes("Stay hydrated and maintain regular sleep. Follow up in 2 weeks if headaches continue.");
        addSeedAppointment("u1", "Sherry", "d4", -5, "11:00 AM", Appointment.CANCELLED, 2);
        Appointment a5 = addSeedAppointment("u9", "Sara Ahmed", "d1", 1, "09:00 AM", Appointment.PENDING, 5);
        a5.setReason("Blood pressure follow-up");
        addSeedAppointment("u8", "Omar Farooq", "d1", 2, "11:00 AM", Appointment.CONFIRMED, 4);

        notifications.add(new AppNotification("u1", "Appointment confirmed",
                "Dr. Ayesha Khan confirmed your appointment.", "Today"));
        notifications.add(new AppNotification("u1", "Welcome to Smart Hospital",
                "Find a doctor and book your appointment in a few taps.", "Yesterday", true));
        notifications.add(new AppNotification("u2", "New appointment request",
                "Sara Ahmed requested an appointment.", "Today"));
    }

    private Appointment addSeedAppointment(String patientId, String patientName, String doctorId,
                                           int plusDays, String time, String status, int token) {
        Doctor d = getDoctor(doctorId);
        Appointment a = new Appointment("a" + (idCounter++), patientId, patientName, doctorId,
                d.getName(), d.getSpecialty(), Utils.dateKey(plusDays), time, status, token);
        appointments.add(a);
        return a;
    }

    // ------------------------------------------------------------ persistence

    public synchronized void save() {
        if (storageFile == null) return;
        try {
            JSONObject root = new JSONObject();
            root.put("idCounter", idCounter);
            root.put("tokenCounter", tokenCounter);

            JSONArray usersArr = new JSONArray();
            for (User u : users) {
                JSONObject o = new JSONObject();
                o.put("id", u.getId());
                o.put("name", u.getName());
                o.put("email", u.getEmail());
                o.put("password", u.getPassword());
                o.put("phone", opt(u.getPhone()));
                o.put("photoUri", opt(u.getPhotoUri()));
                o.put("gender", opt(u.getGender()));
                o.put("age", opt(u.getAge()));
                o.put("bloodGroup", opt(u.getBloodGroup()));
                o.put("address", opt(u.getAddress()));
                o.put("emergencyContact", opt(u.getEmergencyContact()));
                o.put("medicalNotes", opt(u.getMedicalNotes()));
                o.put("role", u.getRole());
                o.put("doctorId", opt(u.getDoctorId()));
                usersArr.put(o);
            }
            root.put("users", usersArr);

            JSONArray docsArr = new JSONArray();
            for (Doctor d : doctors) {
                JSONObject o = new JSONObject();
                o.put("id", d.getId());
                o.put("name", d.getName());
                o.put("specialty", d.getSpecialty());
                o.put("department", d.getDepartment());
                o.put("experience", d.getExperience());
                o.put("rating", d.getRating());
                o.put("ratingCount", d.getRatingCount());
                o.put("fee", d.getFee());
                o.put("photoUri", opt(d.getPhotoUri()));
                o.put("availableDays", new JSONArray(d.getAvailableDays()));
                docsArr.put(o);
            }
            root.put("doctors", docsArr);

            JSONArray apptsArr = new JSONArray();
            for (Appointment a : appointments) {
                JSONObject o = new JSONObject();
                o.put("id", a.getId());
                o.put("patientId", a.getPatientId());
                o.put("patientName", a.getPatientName());
                o.put("doctorId", a.getDoctorId());
                o.put("doctorName", a.getDoctorName());
                o.put("specialty", a.getSpecialty());
                o.put("date", a.getDate());
                o.put("time", a.getTime());
                o.put("status", a.getStatus());
                o.put("token", a.getToken());
                o.put("reason", opt(a.getReason()));
                o.put("doctorNotes", opt(a.getDoctorNotes()));
                o.put("rating", a.getRating());
                o.put("reviewComment", opt(a.getReviewComment()));
                apptsArr.put(o);
            }
            root.put("appointments", apptsArr);

            JSONArray notifArr = new JSONArray();
            for (AppNotification n : notifications) {
                JSONObject o = new JSONObject();
                o.put("userId", n.getUserId());
                o.put("title", n.getTitle());
                o.put("message", n.getMessage());
                o.put("time", n.getTime());
                o.put("read", n.isRead());
                notifArr.put(o);
            }
            root.put("notifications", notifArr);

            try (FileOutputStream fos = new FileOutputStream(storageFile)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception ignored) {
        }
    }

    private boolean loadFromDisk() {
        if (storageFile == null || !storageFile.exists()) return false;
        try (FileInputStream fis = new FileInputStream(storageFile);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) bos.write(buf, 0, n);
            String json = bos.toString(StandardCharsets.UTF_8.name());
            JSONObject root = new JSONObject(json);

            users.clear();
            doctors.clear();
            appointments.clear();
            notifications.clear();

            idCounter = root.optInt("idCounter", 100);
            tokenCounter = root.optInt("tokenCounter", 20);

            JSONArray usersArr = root.optJSONArray("users");
            if (usersArr != null) {
                for (int i = 0; i < usersArr.length(); i++) {
                    JSONObject o = usersArr.getJSONObject(i);
                    String doctorId = blankToNull(o.optString("doctorId", ""));
                    User u = new User(o.getString("id"), o.getString("name"),
                            o.getString("email"), o.getString("password"),
                            o.getString("role"), doctorId);
                    u.setPhone(blankToNull(o.optString("phone", "")));
                    u.setPhotoUri(blankToNull(o.optString("photoUri", "")));
                    u.setGender(blankToNull(o.optString("gender", "")));
                    u.setAge(blankToNull(o.optString("age", "")));
                    u.setBloodGroup(blankToNull(o.optString("bloodGroup", "")));
                    u.setAddress(blankToNull(o.optString("address", "")));
                    u.setEmergencyContact(blankToNull(o.optString("emergencyContact", "")));
                    u.setMedicalNotes(blankToNull(o.optString("medicalNotes", "")));
                    users.add(u);
                }
            }

            JSONArray docsArr = root.optJSONArray("doctors");
            if (docsArr != null) {
                for (int i = 0; i < docsArr.length(); i++) {
                    JSONObject o = docsArr.getJSONObject(i);
                    List<String> avail = new ArrayList<>();
                    JSONArray daysArr = o.optJSONArray("availableDays");
                    if (daysArr != null) {
                        for (int j = 0; j < daysArr.length(); j++) {
                            avail.add(daysArr.getString(j));
                        }
                    }
                    double rating = o.optDouble("rating", 0.0);
                    int ratingCount = o.has("ratingCount")
                            ? o.optInt("ratingCount", 0)
                            : (rating > 0 ? 10 : 0);
                    Doctor d = new Doctor(o.getString("id"), o.getString("name"),
                            o.getString("specialty"), o.getString("department"),
                            o.getInt("experience"), rating, ratingCount, o.getInt("fee"), avail);
                    d.setPhotoUri(blankToNull(o.optString("photoUri", "")));
                    doctors.add(d);
                }
            }

            JSONArray apptsArr = root.optJSONArray("appointments");
            if (apptsArr != null) {
                for (int i = 0; i < apptsArr.length(); i++) {
                    JSONObject o = apptsArr.getJSONObject(i);
                    Appointment a = new Appointment(
                            o.getString("id"), o.getString("patientId"),
                            o.getString("patientName"), o.getString("doctorId"),
                            o.getString("doctorName"), o.getString("specialty"),
                            o.getString("date"), o.getString("time"),
                            o.getString("status"), o.getInt("token"));
                    a.setReason(blankToNull(o.optString("reason", "")));
                    a.setDoctorNotes(blankToNull(o.optString("doctorNotes", "")));
                    a.setRating(o.optInt("rating", 0));
                    a.setReviewComment(blankToNull(o.optString("reviewComment", "")));
                    appointments.add(a);
                }
            }

            JSONArray notifArr = root.optJSONArray("notifications");
            if (notifArr != null) {
                for (int i = 0; i < notifArr.length(); i++) {
                    JSONObject o = notifArr.getJSONObject(i);
                    notifications.add(new AppNotification(
                            o.getString("userId"), o.getString("title"),
                            o.getString("message"), o.getString("time"),
                            o.optBoolean("read", false)));
                }
            }
            return !users.isEmpty() && !doctors.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private static String opt(String s) {
        return s == null ? "" : s;
    }

    private static String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s;
    }

    // ------------------------------------------------------------ users

    public User login(String email, String password) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) return u;
        }
        return null;
    }

    public User getUserById(String userId) {
        if (userId == null) return null;
        for (User u : users) {
            if (userId.equals(u.getId())) return u;
        }
        return null;
    }

    public boolean emailExists(String email) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) return true;
        }
        return false;
    }

    public User register(String name, String email, String password) {
        User u = new User("u" + (idCounter++), name, email.toLowerCase(Locale.ROOT),
                password, User.PATIENT, null);
        users.add(u);
        addNotification(u.getId(), "Welcome to Smart Hospital",
                "Your account is ready. Find a doctor and book your first appointment.", "Just now");
        save();
        return u;
    }

    public int getPatientCount() {
        return getPatients().size();
    }

    public List<User> getPatients() {
        List<User> list = new ArrayList<>();
        for (User u : users) {
            if (User.PATIENT.equals(u.getRole())) list.add(u);
        }
        return list;
    }

    public User getUserByDoctorId(String doctorId) {
        if (doctorId == null) return null;
        for (User u : users) {
            if (doctorId.equals(u.getDoctorId())) return u;
        }
        return null;
    }

    public boolean isEmailTakenForOtherUser(String email, String excludeDoctorId) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                if (excludeDoctorId != null && excludeDoctorId.equals(u.getDoctorId())) {
                    continue;
                }
                return true;
            }
        }
        return false;
    }

    public void setDoctorCredentials(Doctor doctor, String email, String password) {
        if (doctor == null || email == null || email.trim().isEmpty()) return;
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User existing = getUserByDoctorId(doctor.getId());
        if (existing != null) {
            existing.setName(doctor.getName());
            existing.setEmail(normalizedEmail);
            if (password != null && !password.isEmpty()) {
                existing.setPassword(password);
            }
        } else if (password != null && !password.isEmpty()) {
            users.add(new User("u" + (idCounter++), doctor.getName(), normalizedEmail,
                    password, User.DOCTOR, doctor.getId()));
        }
        save();
    }

    public void updatePatientName(String patientId, String newName) {
        if (patientId == null || newName == null || newName.trim().isEmpty()) return;
        for (Appointment a : appointments) {
            if (patientId.equals(a.getPatientId())) {
                a.setPatientName(newName.trim());
            }
        }
        save();
    }

    // ------------------------------------------------------------ doctors

    public List<Doctor> getDoctors() {
        return new ArrayList<>(doctors);
    }

    public Doctor getDoctor(String id) {
        for (Doctor d : doctors) {
            if (d.getId().equals(id)) return d;
        }
        return null;
    }

    public List<Doctor> getTopDoctors(int count) {
        List<Doctor> sorted = new ArrayList<>(doctors);
        Collections.sort(sorted, (a, b) -> Double.compare(b.getRating(), a.getRating()));
        return new ArrayList<>(sorted.subList(0, Math.min(count, sorted.size())));
    }

    public Doctor addDoctor(String name, String specialty, String department, int experience, int fee) {
        return addDoctor(name, specialty, department, experience, fee,
                days("Mon", "Tue", "Wed", "Thu", "Fri"));
    }

    public Doctor addDoctor(String name, String specialty, String department, int experience,
                            int fee, List<String> availableDays) {
        List<String> workingDays = (availableDays == null || availableDays.isEmpty())
                ? days("Mon", "Tue", "Wed", "Thu", "Fri")
                : new ArrayList<>(availableDays);
        Doctor d = new Doctor("d" + (idCounter++), name, specialty, department,
                experience, 0.0, 0, fee, workingDays);
        doctors.add(d);
        save();
        return d;
    }

    public void deleteDoctor(Doctor d) {
        doctors.remove(d);
        appointments.removeIf(a -> a.getDoctorId().equals(d.getId()));
        users.removeIf(u -> d.getId().equals(u.getDoctorId()));
        save();
    }

    public void setAvailability(Doctor d, List<String> days) {
        d.setAvailableDays(days);
        save();
    }

    public int countAppointmentsForPatient(String patientId) {
        int n = 0;
        for (Appointment a : appointments) {
            if (a.getPatientId().equals(patientId)) n++;
        }
        return n;
    }

    public int countAppointmentsByStatus(String status) {
        int n = 0;
        for (Appointment a : appointments) {
            if (status.equals(a.getStatus())) n++;
        }
        return n;
    }

    public int getTotalRevenue() {
        int total = 0;
        for (Appointment a : appointments) {
            if (Appointment.COMPLETED.equals(a.getStatus())) {
                Doctor d = getDoctor(a.getDoctorId());
                if (d != null) total += d.getFee();
            }
        }
        return total;
    }

    public void updateDoctorProfile(Doctor d, String name, String specialty, String department,
                                    int experience, int fee) {
        d.setName(name);
        d.setSpecialty(specialty);
        d.setDepartment(department);
        d.setExperience(experience);
        d.setFee(fee);
        User u = getUserByDoctorId(d.getId());
        if (u != null) {
            u.setName(name);
        }
        save();
    }

    // ------------------------------------------------------------ appointments

    private final Comparator<Appointment> byDateTime = (x, y) -> {
        int c = x.getDate().compareTo(y.getDate());
        return c != 0 ? c : slotIndex(x.getTime()) - slotIndex(y.getTime());
    };

    private int slotIndex(String time) {
        for (int i = 0; i < SLOTS.length; i++) {
            if (SLOTS[i].equals(time)) return i;
        }
        return 0;
    }

    private boolean isOpen(Appointment a) {
        return Appointment.PENDING.equals(a.getStatus()) || Appointment.CONFIRMED.equals(a.getStatus());
    }

    public Appointment getAppointment(String id) {
        for (Appointment a : appointments) {
            if (a.getId().equals(id)) return a;
        }
        return null;
    }

    public List<Appointment> getAppointmentsForPatient(String patientId, String group) {
        List<Appointment> list = new ArrayList<>();
        for (Appointment a : appointments) {
            if (!a.getPatientId().equals(patientId)) continue;
            String s = a.getStatus();
            boolean match;
            if (GROUP_UPCOMING.equals(group)) match = isOpen(a);
            else if (GROUP_PAST.equals(group)) match = Appointment.COMPLETED.equals(s);
            else match = Appointment.CANCELLED.equals(s) || Appointment.REJECTED.equals(s);
            if (match) list.add(a);
        }
        Collections.sort(list, byDateTime);
        return list;
    }

    public Appointment getNextAppointment(String patientId) {
        List<Appointment> upcoming = getAppointmentsForPatient(patientId, GROUP_UPCOMING);
        return upcoming.isEmpty() ? null : upcoming.get(0);
    }

    public List<Appointment> getAppointmentsForDoctor(String doctorId, String status) {
        List<Appointment> list = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getDoctorId().equals(doctorId) && a.getStatus().equals(status)) list.add(a);
        }
        Collections.sort(list, byDateTime);
        return list;
    }

    public int countForDoctor(String doctorId, String status) {
        return getAppointmentsForDoctor(doctorId, status).size();
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> list = new ArrayList<>(appointments);
        Collections.sort(list, byDateTime);
        return list;
    }

    public boolean isSlotBooked(String doctorId, String date, String time, String excludeId) {
        for (Appointment a : appointments) {
            if (a.getDoctorId().equals(doctorId) && a.getDate().equals(date)
                    && a.getTime().equals(time) && isOpen(a)
                    && (excludeId == null || !a.getId().equals(excludeId))) {
                return true;
            }
        }
        return false;
    }

    public Appointment book(User patient, Doctor doctor, String date, String time) {
        return book(patient, doctor, date, time, null);
    }

    public Appointment book(User patient, Doctor doctor, String date, String time, String reason) {
        Appointment a = new Appointment("a" + (idCounter++), patient.getId(), patient.getName(),
                doctor.getId(), doctor.getName(), doctor.getSpecialty(), date, time,
                Appointment.PENDING, tokenCounter++);
        a.setReason(blankToNull(reason));
        appointments.add(a);
        addNotification(patient.getId(), "Booking requested",
                "Your request with " + doctor.getName() + " on " + Utils.pretty(date)
                        + " at " + time + " is waiting for confirmation.", "Just now");
        User doctorUser = getUserByDoctorId(doctor.getId());
        if (doctorUser != null) {
            addNotification(doctorUser.getId(), "New appointment request",
                    patient.getName() + " requested " + Utils.pretty(date) + " at " + time + ".", "Just now");
        }
        save();
        return a;
    }

    public void reschedule(Appointment a, String date, String time) {
        reschedule(a, date, time, a.getReason());
    }

    public void reschedule(Appointment a, String date, String time, String reason) {
        a.setDate(date);
        a.setTime(time);
        a.setReason(blankToNull(reason));
        a.setStatus(Appointment.PENDING);
        addNotification(a.getPatientId(), "Appointment rescheduled",
                "New time with " + a.getDoctorName() + ": " + Utils.pretty(date) + " at " + time
                        + ". Waiting for confirmation.", "Just now");
        User doctorUser = getUserByDoctorId(a.getDoctorId());
        if (doctorUser != null) {
            addNotification(doctorUser.getId(), "Appointment rescheduled",
                    a.getPatientName() + " moved to " + Utils.pretty(date) + " at " + time + ".", "Just now");
        }
        save();
    }

    public void completeAppointment(Appointment a, String doctorNotes) {
        a.setDoctorNotes(blankToNull(doctorNotes));
        a.setStatus(Appointment.COMPLETED);
        String msg = (a.getDoctorNotes() != null)
                ? "Your visit with " + a.getDoctorName() + " is completed. Consultation notes are available."
                : "Your visit with " + a.getDoctorName() + " is marked as completed.";
        addNotification(a.getPatientId(), "Appointment completed", msg, "Just now");
        save();
    }

    public void rateAppointment(Appointment a, int stars, String comment) {
        if (a == null || stars < 1 || stars > 5 || a.getRating() > 0) return;
        a.setRating(stars);
        a.setReviewComment(blankToNull(comment));
        Doctor d = getDoctor(a.getDoctorId());
        if (d != null) {
            int oldCount = d.getRatingCount();
            double total = d.getRating() * oldCount + stars;
            int newCount = oldCount + 1;
            double newAvg = Math.round((total / newCount) * 10.0) / 10.0;
            d.setRating(newAvg);
            d.setRatingCount(newCount);
        }
        User doctorUser = getUserByDoctorId(a.getDoctorId());
        if (doctorUser != null) {
            addNotification(doctorUser.getId(), "New patient rating",
                    a.getPatientName() + " rated your visit " + stars + " ★.", "Just now");
        }
        save();
    }

    public List<Appointment> getReviewsForDoctor(String doctorId) {
        List<Appointment> list = new ArrayList<>();
        for (Appointment a : appointments) {
            if (a.getDoctorId().equals(doctorId) && a.getRating() > 0) {
                list.add(a);
            }
        }
        Collections.reverse(list);
        return list;
    }

    public void setStatus(Appointment a, String status) {
        a.setStatus(status);
        switch (status) {
            case Appointment.CONFIRMED:
                addNotification(a.getPatientId(), "Appointment confirmed",
                        a.getDoctorName() + " confirmed your appointment on "
                                + Utils.pretty(a.getDate()) + " at " + a.getTime() + ".", "Just now");
                break;
            case Appointment.REJECTED:
                addNotification(a.getPatientId(), "Appointment rejected",
                        a.getDoctorName() + " could not accept your request. Please choose another time.", "Just now");
                break;
            case Appointment.COMPLETED:
                addNotification(a.getPatientId(), "Appointment completed",
                        "Your visit with " + a.getDoctorName() + " is marked as completed.", "Just now");
                break;
            case Appointment.CANCELLED:
                User doctorUser = getUserByDoctorId(a.getDoctorId());
                if (doctorUser != null) {
                    addNotification(doctorUser.getId(), "Appointment cancelled",
                            a.getPatientName() + " cancelled " + Utils.pretty(a.getDate())
                                    + " at " + a.getTime() + ".", "Just now");
                }
                break;
            default:
                break;
        }
        save();
    }

    // ------------------------------------------------------------ notifications

    public void addNotification(String userId, String title, String message, String time) {
        notifications.add(0, new AppNotification(userId, title, message, time, false));
        save();
    }

    public List<AppNotification> getNotifications(String userId) {
        List<AppNotification> list = new ArrayList<>();
        for (AppNotification n : notifications) {
            if (n.getUserId().equals(userId)) list.add(n);
        }
        return list;
    }

    public int getUnreadNotificationCount(String userId) {
        int count = 0;
        for (AppNotification n : notifications) {
            if (n.getUserId().equals(userId) && !n.isRead()) count++;
        }
        return count;
    }

    public void markAllNotificationsRead(String userId) {
        boolean changed = false;
        for (AppNotification n : notifications) {
            if (n.getUserId().equals(userId) && !n.isRead()) {
                n.setRead(true);
                changed = true;
            }
        }
        if (changed) save();
    }

    public void clearNotifications(String userId) {
        boolean removed = notifications.removeIf(n -> n.getUserId().equals(userId));
        if (removed) save();
    }
}
