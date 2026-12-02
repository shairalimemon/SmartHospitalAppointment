package com.classwork.smarthospitalappointment.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.AppointmentAdapter;
import com.classwork.smarthospitalappointment.adapter.DoctorAdapter;
import com.classwork.smarthospitalappointment.adapter.PatientAdapter;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity {

    private final AppRepository repo = AppRepository.get();

    private BottomNavigationView bottomNav;
    private View tabOverview, tabDoctors, tabBookings, tabPatients, fabAdd;

    private TextView tvCountDoctors, tvCountPatients, tvCountAppointments, tvTotalRevenue;
    private TextView tvStatPending, tvStatConfirmed, tvStatCompleted, tvStatCancelled;

    private TextInputEditText etSearchDoctors, etSearchBookings, etSearchPatients;
    private ChipGroup chipDeptGroup, chipBookingStatusGroup;
    private Chip chipBookAll, chipBookPending, chipBookConfirmed, chipBookCompleted, chipBookCancelled, chipBookRejected;
    private TextView tvDoctorsCount, tvDoctorsEmpty, tvBookingsEmpty, tvPatientsCount, tvPatientsEmpty;

    private DoctorAdapter doctorAdapter;
    private AppointmentAdapter appointmentAdapter;
    private PatientAdapter patientAdapter;

    private String selectedBookingStatus = null; // null = All

    private String pendingPhotoUri;
    private ImageView activeDialogPhoto;
    private TextView activeDialogInitials;
    private Button activeChooseBtn, activeRemoveBtn;
    private TextInputEditText activeNameInput;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) return;
                String savedPath = Utils.saveDoctorPhoto(this, uri);
                if (savedPath == null) {
                    Toast.makeText(this, R.string.photo_load_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                pendingPhotoUri = savedPath;
                updateDialogPhotoPreview();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        User user = Session.currentUser;
        if (user == null || !User.ADMIN.equals(user.getRole())) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);

        bindViews();
        setupNavigation();
        setupOverviewTab();
        setupDoctorsTab();
        setupBookingsTab();
        setupPatientsTab();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNav.getSelectedItemId() != R.id.admin_nav_overview) {
                    bottomNav.setSelectedItemId(R.id.admin_nav_overview);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        refreshAll();
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.admin_bottom_nav);
        tabOverview = findViewById(R.id.tabOverview);
        tabDoctors = findViewById(R.id.tabDoctors);
        tabBookings = findViewById(R.id.tabBookings);
        tabPatients = findViewById(R.id.tabPatients);
        fabAdd = findViewById(R.id.fabAdd);

        tvCountDoctors = findViewById(R.id.tvCountDoctors);
        tvCountPatients = findViewById(R.id.tvCountPatients);
        tvCountAppointments = findViewById(R.id.tvCountAppointments);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvStatPending = findViewById(R.id.tvStatPending);
        tvStatConfirmed = findViewById(R.id.tvStatConfirmed);
        tvStatCompleted = findViewById(R.id.tvStatCompleted);
        tvStatCancelled = findViewById(R.id.tvStatCancelled);

        etSearchDoctors = findViewById(R.id.etSearchDoctors);
        chipDeptGroup = findViewById(R.id.chipDeptGroup);
        tvDoctorsCount = findViewById(R.id.tvDoctorsCount);
        tvDoctorsEmpty = findViewById(R.id.tvDoctorsEmpty);

        etSearchBookings = findViewById(R.id.etSearchBookings);
        chipBookingStatusGroup = findViewById(R.id.chipBookingStatusGroup);
        chipBookAll = findViewById(R.id.chipBookAll);
        chipBookPending = findViewById(R.id.chipBookPending);
        chipBookConfirmed = findViewById(R.id.chipBookConfirmed);
        chipBookCompleted = findViewById(R.id.chipBookCompleted);
        chipBookCancelled = findViewById(R.id.chipBookCancelled);
        chipBookRejected = findViewById(R.id.chipBookRejected);
        tvBookingsEmpty = findViewById(R.id.tvBookingsEmpty);

        etSearchPatients = findViewById(R.id.etSearchPatients);
        tvPatientsCount = findViewById(R.id.tvPatientsCount);
        tvPatientsEmpty = findViewById(R.id.tvPatientsEmpty);

        findViewById(R.id.btnLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.logout)
                        .setMessage(R.string.logout_confirm)
                        .setNegativeButton(R.string.no, null)
                        .setPositiveButton(R.string.yes, (d, w) -> Session.logout(this))
                        .show());
    }

    private void setupNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            tabOverview.setVisibility(id == R.id.admin_nav_overview ? View.VISIBLE : View.GONE);
            tabDoctors.setVisibility(id == R.id.admin_nav_doctors ? View.VISIBLE : View.GONE);
            tabBookings.setVisibility(id == R.id.admin_nav_bookings ? View.VISIBLE : View.GONE);
            tabPatients.setVisibility(id == R.id.admin_nav_patients ? View.VISIBLE : View.GONE);
            fabAdd.setVisibility(id == R.id.admin_nav_doctors ? View.VISIBLE : View.GONE);
            return true;
        });
    }

    private void setupOverviewTab() {
        findViewById(R.id.cardDoctors).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.admin_nav_doctors));
        findViewById(R.id.cardPatients).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.admin_nav_patients));
        findViewById(R.id.cardBookings).setOnClickListener(v -> openBookings(R.id.chipBookAll));

        findViewById(R.id.rowStatPending).setOnClickListener(v -> openBookings(R.id.chipBookPending));
        findViewById(R.id.rowStatConfirmed).setOnClickListener(v -> openBookings(R.id.chipBookConfirmed));
        findViewById(R.id.rowStatCompleted).setOnClickListener(v -> openBookings(R.id.chipBookCompleted));
        findViewById(R.id.rowStatCancelled).setOnClickListener(v -> openBookings(R.id.chipBookCancelled));

        findViewById(R.id.btnQuickAddDoctor).setOnClickListener(v -> {
            bottomNav.setSelectedItemId(R.id.admin_nav_doctors);
            showDoctorDialog(null);
        });
        findViewById(R.id.btnQuickReviewPending).setOnClickListener(v -> openBookings(R.id.chipBookPending));
    }

    private void setupDoctorsTab() {
        fabAdd.setOnClickListener(v -> showDoctorDialog(null));

        addDeptChip(getString(R.string.all), "", true);
        for (String dept : AppRepository.DEPARTMENTS) {
            addDeptChip(dept, dept, false);
        }

        doctorAdapter = new DoctorAdapter(null);
        doctorAdapter.setAdminListener(new DoctorAdapter.OnAdminAction() {
            @Override
            public void onEdit(Doctor doctor) {
                showDoctorDialog(doctor);
            }

            @Override
            public void onDelete(Doctor doctor) {
                confirmDelete(doctor);
            }
        });
        ((RecyclerView) findViewById(R.id.rvDoctors)).setAdapter(doctorAdapter);

        etSearchDoctors.addTextChangedListener(simpleWatcher(this::applyDoctorFilter));
        chipDeptGroup.setOnCheckedStateChangeListener((group, checkedIds) -> applyDoctorFilter());
    }

    private void setupBookingsTab() {
        appointmentAdapter = new AppointmentAdapter(AppointmentAdapter.Mode.ADMIN, (appointment, action) -> {
            if (action == AppointmentAdapter.CARD_CLICK) {
                showBookingDetailsDialog(appointment);
                return;
            }
            if (action == AppointmentAdapter.ACCEPT) {
                repo.setStatus(appointment, Appointment.CONFIRMED);
            } else if (action == AppointmentAdapter.COMPLETE) {
                repo.setStatus(appointment, Appointment.COMPLETED);
            } else if (action == AppointmentAdapter.CANCEL) {
                repo.setStatus(appointment, Appointment.CANCELLED);
            }
            Toast.makeText(this, R.string.appointment_updated, Toast.LENGTH_SHORT).show();
            refreshAll();
        });
        ((RecyclerView) findViewById(R.id.rvBookings)).setAdapter(appointmentAdapter);

        chipBookingStatusGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = group.getCheckedChipId();
            if (checkedId == R.id.chipBookPending) selectedBookingStatus = Appointment.PENDING;
            else if (checkedId == R.id.chipBookConfirmed) selectedBookingStatus = Appointment.CONFIRMED;
            else if (checkedId == R.id.chipBookCompleted) selectedBookingStatus = Appointment.COMPLETED;
            else if (checkedId == R.id.chipBookCancelled) selectedBookingStatus = Appointment.CANCELLED;
            else if (checkedId == R.id.chipBookRejected) selectedBookingStatus = Appointment.REJECTED;
            else selectedBookingStatus = null;
            applyBookingsFilter();
        });

        etSearchBookings.addTextChangedListener(simpleWatcher(this::applyBookingsFilter));
    }

    private void setupPatientsTab() {
        patientAdapter = new PatientAdapter();
        ((RecyclerView) findViewById(R.id.rvPatients)).setAdapter(patientAdapter);
        etSearchPatients.addTextChangedListener(simpleWatcher(this::applyPatientsFilter));
    }

    private void openBookings(int chipId) {
        chipBookingStatusGroup.check(chipId);
        bottomNav.setSelectedItemId(R.id.admin_nav_bookings);
    }

    private void showBookingDetailsDialog(Appointment appointment) {
        View view = getLayoutInflater().inflate(R.layout.dialog_patient_summary, null);
        User patient = repo.getUserById(appointment.getPatientId());
        String photo = patient != null ? patient.getPhotoUri() : null;
        String name = patient != null ? patient.getName() : appointment.getPatientName();
        Utils.bindAvatar(view.findViewById(R.id.ivPhoto), view.findViewById(R.id.tvInitials), photo, name);
        ((TextView) view.findViewById(R.id.tvName)).setText(name + " → " + appointment.getDoctorName());

        String contact = appointment.getSpecialty();
        if (patient != null) {
            contact = patient.getEmail()
                    + (patient.getPhone() != null && !patient.getPhone().trim().isEmpty()
                    ? " · " + patient.getPhone().trim() : "");
        }
        ((TextView) view.findViewById(R.id.tvContact)).setText(contact);

        ((TextView) view.findViewById(R.id.tvGender)).setText(
                patient != null && patient.getGender() != null && !patient.getGender().trim().isEmpty()
                        ? patient.getGender().trim() : getString(R.string.not_added));
        ((TextView) view.findViewById(R.id.tvAge)).setText(
                patient != null && patient.getAge() != null && !patient.getAge().trim().isEmpty()
                        ? getString(R.string.age_years, patient.getAge().trim()) : getString(R.string.not_added));
        ((TextView) view.findViewById(R.id.tvBloodGroup)).setText(
                patient != null && patient.getBloodGroup() != null && !patient.getBloodGroup().trim().isEmpty()
                        ? patient.getBloodGroup().trim() : getString(R.string.not_added));
        ((TextView) view.findViewById(R.id.tvEmergency)).setText(
                patient != null && patient.getEmergencyContact() != null && !patient.getEmergencyContact().trim().isEmpty()
                        ? patient.getEmergencyContact().trim() : getString(R.string.not_added));
        ((TextView) view.findViewById(R.id.tvMedicalNotes)).setText(
                patient != null && patient.getMedicalNotes() != null && !patient.getMedicalNotes().trim().isEmpty()
                        ? patient.getMedicalNotes().trim() : getString(R.string.none_reported));

        ((TextView) view.findViewById(R.id.tvSchedule)).setText(
                Utils.pretty(appointment.getDate()) + " · " + appointment.getTime()
                        + " · " + getString(R.string.token_number, appointment.getToken()));

        if (appointment.getReason() != null && !appointment.getReason().trim().isEmpty()) {
            view.findViewById(R.id.reasonSection).setVisibility(View.VISIBLE);
            ((TextView) view.findViewById(R.id.tvReason)).setText(appointment.getReason().trim());
        }
        if (appointment.getDoctorNotes() != null && !appointment.getDoctorNotes().trim().isEmpty()) {
            view.findViewById(R.id.notesSection).setVisibility(View.VISIBLE);
            ((TextView) view.findViewById(R.id.tvDoctorNotes)).setText(appointment.getDoctorNotes().trim());
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.patient_details_title)
                .setView(view)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void addDeptChip(String label, String tag, boolean checked) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_choice, chipDeptGroup, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(tag);
        chipDeptGroup.addView(chip);
        if (checked) chip.setChecked(true);
    }

    private TextWatcher simpleWatcher(Runnable action) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { action.run(); }
        };
    }

    private void refreshAll() {
        List<Doctor> allDoctors = repo.getDoctors();
        List<User> allPatients = repo.getPatients();
        List<Appointment> allBookings = repo.getAllAppointments();

        int pendingCount = repo.countAppointmentsByStatus(Appointment.PENDING);
        int confirmedCount = repo.countAppointmentsByStatus(Appointment.CONFIRMED);
        int completedCount = repo.countAppointmentsByStatus(Appointment.COMPLETED);
        int cancelledCount = repo.countAppointmentsByStatus(Appointment.CANCELLED);
        int rejectedCount = repo.countAppointmentsByStatus(Appointment.REJECTED);

        tvCountDoctors.setText(String.valueOf(allDoctors.size()));
        tvCountPatients.setText(String.valueOf(allPatients.size()));
        tvCountAppointments.setText(String.valueOf(allBookings.size()));
        tvTotalRevenue.setText(getString(R.string.fee_value, repo.getTotalRevenue()));

        tvStatPending.setText(String.valueOf(pendingCount));
        tvStatConfirmed.setText(String.valueOf(confirmedCount));
        tvStatCompleted.setText(String.valueOf(completedCount));
        tvStatCancelled.setText(String.valueOf(cancelledCount + rejectedCount));

        chipBookAll.setText(getString(R.string.filter_count, getString(R.string.all), allBookings.size()));
        chipBookPending.setText(getString(R.string.filter_count, getString(R.string.status_pending), pendingCount));
        chipBookConfirmed.setText(getString(R.string.filter_count, getString(R.string.status_confirmed), confirmedCount));
        chipBookCompleted.setText(getString(R.string.filter_count, getString(R.string.status_completed), completedCount));
        chipBookCancelled.setText(getString(R.string.filter_count, getString(R.string.status_cancelled), cancelledCount));
        chipBookRejected.setText(getString(R.string.filter_count, getString(R.string.status_rejected), rejectedCount));

        doctorAdapter.setData(allDoctors);
        applyDoctorFilter();

        applyBookingsFilter();

        patientAdapter.setData(allPatients);
        applyPatientsFilter();
    }

    private void applyDoctorFilter() {
        String query = text(etSearchDoctors);
        String dept = null;
        Chip chip = chipDeptGroup.findViewById(chipDeptGroup.getCheckedChipId());
        if (chip != null && chip.getTag() != null && !chip.getTag().toString().isEmpty()) {
            dept = chip.getTag().toString();
        }
        doctorAdapter.filter(query, dept);
        int count = doctorAdapter.getItemCount();
        tvDoctorsCount.setText(count == 1
                ? getString(R.string.doctors_count_one)
                : getString(R.string.doctors_count_many, count));
        tvDoctorsEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    private void applyBookingsFilter() {
        String query = text(etSearchBookings).toLowerCase(Locale.ROOT);
        List<Appointment> filtered = new ArrayList<>();
        for (Appointment a : repo.getAllAppointments()) {
            boolean statusOk = selectedBookingStatus == null || selectedBookingStatus.equals(a.getStatus());
            boolean queryOk = query.isEmpty()
                    || a.getPatientName().toLowerCase(Locale.ROOT).contains(query)
                    || a.getDoctorName().toLowerCase(Locale.ROOT).contains(query)
                    || a.getSpecialty().toLowerCase(Locale.ROOT).contains(query)
                    || String.valueOf(a.getToken()).contains(query);
            if (statusOk && queryOk) filtered.add(a);
        }
        appointmentAdapter.setData(filtered);
        tvBookingsEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void applyPatientsFilter() {
        patientAdapter.filter(text(etSearchPatients));
        int count = patientAdapter.getItemCount();
        tvPatientsCount.setText(count == 1
                ? getString(R.string.patients_count_one)
                : getString(R.string.patients_count_many, count));
        tvPatientsEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete(Doctor doctor) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete)
                .setMessage(R.string.delete_doctor_confirm)
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    repo.deleteDoctor(doctor);
                    Toast.makeText(this, R.string.doctor_deleted, Toast.LENGTH_SHORT).show();
                    refreshAll();
                })
                .show();
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void updateDialogPhotoPreview() {
        if (activeDialogPhoto == null || activeDialogInitials == null) return;
        String name = activeNameInput == null ? "" : text(activeNameInput);
        Utils.bindAvatar(activeDialogPhoto, activeDialogInitials, pendingPhotoUri, name);
        boolean hasPhoto = pendingPhotoUri != null && !pendingPhotoUri.isEmpty();
        if (activeChooseBtn != null) {
            activeChooseBtn.setText(hasPhoto ? R.string.change_photo : R.string.choose_photo);
        }
        if (activeRemoveBtn != null) {
            activeRemoveBtn.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
        }
    }

    /** Add a new doctor (existing == null) or edit an existing one. */
    private void showDoctorDialog(@Nullable Doctor existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_doctor, null);
        TextInputEditText etName = view.findViewById(R.id.etName);
        TextInputEditText etSpecialty = view.findViewById(R.id.etSpecialty);
        TextInputEditText etExperience = view.findViewById(R.id.etExperience);
        TextInputEditText etFee = view.findViewById(R.id.etFee);
        MaterialAutoCompleteTextView actDepartment = view.findViewById(R.id.actDepartment);
        actDepartment.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, AppRepository.DEPARTMENTS));

        activeNameInput = etName;
        activeDialogPhoto = view.findViewById(R.id.ivDialogPhoto);
        activeDialogInitials = view.findViewById(R.id.tvDialogInitials);
        activeChooseBtn = view.findViewById(R.id.btnChoosePhoto);
        activeRemoveBtn = view.findViewById(R.id.btnRemovePhoto);
        pendingPhotoUri = existing != null ? existing.getPhotoUri() : null;

        View daysSection = view.findViewById(R.id.daysSection);
        ChipGroup chipDays = view.findViewById(R.id.chipDays);
        daysSection.setVisibility(View.VISIBLE);

        View credentialsSection = view.findViewById(R.id.credentialsSection);
        TextInputEditText etDoctorEmail = view.findViewById(R.id.etDoctorEmail);
        TextInputEditText etDoctorPassword = view.findViewById(R.id.etDoctorPassword);
        TextInputLayout tilDoctorPassword = view.findViewById(R.id.tilDoctorPassword);
        credentialsSection.setVisibility(View.VISIBLE);

        User existingDocUser = existing != null ? repo.getUserByDoctorId(existing.getId()) : null;
        if (existingDocUser != null) {
            etDoctorEmail.setText(existingDocUser.getEmail());
            tilDoctorPassword.setHint(getString(R.string.doctor_password_hint_edit));
        }

        List<String> initialDays = existing != null
                ? existing.getAvailableDays()
                : Arrays.asList("Mon", "Tue", "Wed", "Thu", "Fri");
        for (String day : AppRepository.DAYS) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_choice, chipDays, false);
            chip.setId(View.generateViewId());
            chip.setText(day);
            chip.setTag(day);
            chip.setChecked(initialDays.contains(day));
            chipDays.addView(chip);
        }

        if (existing != null) {
            etName.setText(existing.getName());
            etSpecialty.setText(existing.getSpecialty());
            etExperience.setText(String.valueOf(existing.getExperience()));
            etFee.setText(String.valueOf(existing.getFee()));
            actDepartment.setText(existing.getDepartment(), false);
        }

        updateDialogPhotoPreview();
        etName.addTextChangedListener(simpleWatcher(this::updateDialogPhotoPreview));

        activeChooseBtn.setOnClickListener(v ->
                pickPhotoLauncher.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        activeRemoveBtn.setOnClickListener(v -> {
            pendingPhotoUri = null;
            updateDialogPhotoPreview();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? R.string.add_doctor : R.string.edit_doctor)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnDismissListener(d -> {
            activeDialogPhoto = null;
            activeDialogInitials = null;
            activeChooseBtn = null;
            activeRemoveBtn = null;
            activeNameInput = null;
        });

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(b -> {
                    String name = text(etName);
                    String specialty = text(etSpecialty);
                    String department = actDepartment.getText() == null
                            ? "" : actDepartment.getText().toString().trim();

                    if (name.isEmpty()) {
                        etName.setError(getString(R.string.error_field_required));
                        return;
                    }
                    if (specialty.isEmpty()) {
                        etSpecialty.setError(getString(R.string.error_field_required));
                        return;
                    }
                    if (department.isEmpty()) {
                        actDepartment.setError(getString(R.string.error_field_required));
                        return;
                    }
                    int experience;
                    int fee;
                    try {
                        experience = Integer.parseInt(text(etExperience));
                        if (experience < 0) {
                            etExperience.setError(getString(R.string.error_positive_number));
                            return;
                        }
                    } catch (NumberFormatException e) {
                        etExperience.setError(getString(R.string.error_field_required));
                        return;
                    }
                    try {
                        fee = Integer.parseInt(text(etFee));
                        if (fee <= 0) {
                            etFee.setError(getString(R.string.error_positive_number));
                            return;
                        }
                    } catch (NumberFormatException e) {
                        etFee.setError(getString(R.string.error_field_required));
                        return;
                    }

                    String docEmail = text(etDoctorEmail);
                    String docPassword = text(etDoctorPassword);
                    String excludeDocId = existing != null ? existing.getId() : null;
                    if (existingDocUser != null) {
                        if (!Utils.validEmail(docEmail)) {
                            etDoctorEmail.setError(getString(R.string.error_email_invalid));
                            return;
                        }
                        if (repo.isEmailTakenForOtherUser(docEmail, excludeDocId)) {
                            etDoctorEmail.setError(getString(R.string.error_email_taken));
                            return;
                        }
                        if (!docPassword.isEmpty() && docPassword.length() < 6) {
                            etDoctorPassword.setError(getString(R.string.error_password_short));
                            return;
                        }
                    } else if (!docEmail.isEmpty() || !docPassword.isEmpty()) {
                        if (!Utils.validEmail(docEmail)) {
                            etDoctorEmail.setError(getString(R.string.error_email_invalid));
                            return;
                        }
                        if (repo.isEmailTakenForOtherUser(docEmail, excludeDocId)) {
                            etDoctorEmail.setError(getString(R.string.error_email_taken));
                            return;
                        }
                        if (docPassword.length() < 6) {
                            etDoctorPassword.setError(getString(R.string.error_password_short));
                            return;
                        }
                    }

                    List<String> selectedDays = new ArrayList<>();
                    for (int i = 0; i < chipDays.getChildCount(); i++) {
                        Chip c = (Chip) chipDays.getChildAt(i);
                        if (c.isChecked()) selectedDays.add((String) c.getTag());
                    }

                    Doctor targetDoctor;
                    if (existing == null) {
                        targetDoctor = repo.addDoctor(name, specialty, department, experience, fee, selectedDays);
                    } else {
                        repo.updateDoctorProfile(existing, name, specialty, department, experience, fee);
                        repo.setAvailability(existing, selectedDays);
                        targetDoctor = existing;
                    }
                    targetDoctor.setPhotoUri(pendingPhotoUri);
                    if (!docEmail.isEmpty()) {
                        repo.setDoctorCredentials(targetDoctor, docEmail, docPassword);
                    }
                    repo.save();
                    Toast.makeText(this, R.string.doctor_saved, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    refreshAll();
                }));
        dialog.show();
    }
}
