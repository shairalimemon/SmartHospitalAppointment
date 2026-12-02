package com.classwork.smarthospitalappointment.repository;

import com.classwork.smarthospitalappointment.model.AppNotification;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.utils.Utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * All app data lives here (in memory, with sample data).
 * When Firebase is added, only this class needs to change:
 * the screens keep calling the same methods.
 */
public class AppRepository {

    public static final String[] DEPARTMENTS = {
            "Cardiology", "Dental", "Neurology", "Pediatrics",
            "Orthopedics", "Dermatology", "General Medicine"};

    public static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public static final String[] SLOTS = {
            "09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM",
            "12:00 PM", "12:30 PM", "01:00 PM", "01:30 PM", "02:00 PM", "02:30 PM"};

    public static final String GROUP_UPCOMING = "upcoming";
    public static final String GROUP_PAST = "past";
    public static final String GROUP_CANCELLED = "cancelled";

    private static AppRepository instance;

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
        seed();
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
        users.add(new User("u3", "Admin", "admin@test.com", "123456",  User.ADMIN, null));

        addSeedAppointment("u1", "Sherry", "d1", 1, "10:30 AM", Appointment.CONFIRMED, 7);
        addSeedAppointment("u1", "Sherry", "d3", 3, "12:00 PM", Appointment.PENDING, 8);
        addSeedAppointment("u1", "Sherry", "d5", -2, "09:00 AM", Appointment.COMPLETED, 3);
        addSeedAppointment("u1", "Sherry", "d4", -5, "11:00 AM", Appointment.CANCELLED, 2);
        addSeedAppointment("u9", "Sara Ahmed", "d1", 1, "09:00 AM", Appointment.PENDING, 5);
        addSeedAppointment("u8", "Omar Farooq", "d1", 2, "11:00 AM", Appointment.CONFIRMED, 4);

        notifications.add(new AppNotification("u1", "Appointment confirmed",
                "Dr. Ayesha Khan confirmed your appointment.", "Today"));
        notifications.add(new AppNotification("u1", "Welcome to Smart Hospital",
                "Find a doctor and book your appointment in a few taps.", "Yesterday"));
        notifications.add(new AppNotification("u2", "New appointment request",
                "Sara Ahmed requested an appointment.", "Today"));
    }

    private void addSeedAppointment(String patientId, String patientName, String doctorId,
                                    int plusDays, String time, String status, int token) {
        Doctor d = getDoctor(doctorId);
        appointments.add(new Appointment("a" + (idCounter++), patientId, patientName, doctorId,
                d.getName(), d.getSpecialty(), Utils.dateKey(plusDays), time, status, token));
    }

    // ------------------------------------------------------------ users

    public User login(String email, String password) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) return u;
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
        return u;
    }

    public int getPatientCount() {
        int n = 0;
        for (User u : users) {
            if (User.PATIENT.equals(u.getRole())) n++;
        }
        return n;
    }

    private User getUserByDoctorId(String doctorId) {
        for (User u : users) {
            if (doctorId.equals(u.getDoctorId())) return u;
        }
        return null;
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
        Doctor d = new Doctor("d" + (idCounter++), name, specialty, department,
                experience, 0.0, fee, days("Mon", "Tue", "Wed", "Thu", "Fri"));
        doctors.add(d);
        return d;
    }

    public void deleteDoctor(Doctor d) {
        doctors.remove(d);
        appointments.removeIf(a -> a.getDoctorId().equals(d.getId()));
    }

    public void setAvailability(Doctor d, List<String> days) {
        d.setAvailableDays(days);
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
        Appointment a = new Appointment("a" + (idCounter++), patient.getId(), patient.getName(),
                doctor.getId(), doctor.getName(), doctor.getSpecialty(), date, time,
                Appointment.PENDING, tokenCounter++);
        appointments.add(a);
        addNotification(patient.getId(), "Booking requested",
                "Your request with " + doctor.getName() + " on " + Utils.pretty(date)
                        + " at " + time + " is waiting for confirmation.", "Just now");
        User doctorUser = getUserByDoctorId(doctor.getId());
        if (doctorUser != null) {
            addNotification(doctorUser.getId(), "New appointment request",
                    patient.getName() + " requested " + Utils.pretty(date) + " at " + time + ".", "Just now");
        }
        return a;
    }

    public void reschedule(Appointment a, String date, String time) {
        a.setDate(date);
        a.setTime(time);
        a.setStatus(Appointment.PENDING);
        addNotification(a.getPatientId(), "Appointment rescheduled",
                "New time with " + a.getDoctorName() + ": " + Utils.pretty(date) + " at " + time
                        + ". Waiting for confirmation.", "Just now");
        User doctorUser = getUserByDoctorId(a.getDoctorId());
        if (doctorUser != null) {
            addNotification(doctorUser.getId(), "Appointment rescheduled",
                    a.getPatientName() + " moved to " + Utils.pretty(date) + " at " + time + ".", "Just now");
        }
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
    }

    // ------------------------------------------------------------ notifications

    public void addNotification(String userId, String title, String message, String time) {
        notifications.add(0, new AppNotification(userId, title, message, time));
    }

    public List<AppNotification> getNotifications(String userId) {
        List<AppNotification> list = new ArrayList<>();
        for (AppNotification n : notifications) {
            if (n.getUserId().equals(userId)) list.add(n);
        }
        return list;
    }
}
