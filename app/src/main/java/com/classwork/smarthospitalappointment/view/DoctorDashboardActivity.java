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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.AppointmentAdapter;
import com.classwork.smarthospitalappointment.adapter.NotificationAdapter;
import com.classwork.smarthospitalappointment.model.AppNotification;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class DoctorDashboardActivity extends AppCompatActivity {

    private final AppRepository repo = AppRepository.get();
    private Doctor doctor;
    private User user;

    private BottomNavigationView bottomNav;
    private View tabDashboard, tabAppointments, tabAvailability, tabProfile;

    private TextView tvHeaderSubtitle, tvDoctorName, tvBellBadge;
    private TextView tvCountPending, tvCountConfirmed, tvCountDone, tvEarnings;
    private TextView tvTodayScheduleStatus, tvScheduleSummary, tvDashEmpty, tvEmpty;
    private TextView tvAvailSummary;
    private TextView tvProfileInitials, tvProfileName, tvProfileSpecialty, tvProfileRating;
    private ImageView ivProfilePhoto;
    private TextView tvProfileDept, tvProfileExp, tvProfileFee, tvProfileDays, tvProfileEmail;

    private ChipGroup chipStatusGroup, chipDays;
    private Chip chipPending, chipConfirmed, chipCompleted, chipRejected;
    private TextInputEditText etSearch;

    private AppointmentAdapter pendingPreviewAdapter;
    private AppointmentAdapter appointmentsAdapter;

    private String currentStatus = Appointment.PENDING;
    private boolean suppressChipListener = false;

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

        user = Session.currentUser;
        if (user == null || user.getDoctorId() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        doctor = repo.getDoctor(user.getDoctorId());
        if (doctor == null) {
            Session.logout(this);
            return;
        }

        setContentView(R.layout.activity_doctor_dashboard);

        bindViews();
        setupNavigation();
        setupDashboardShortcuts();
        setupAppointmentsTab();
        setupAvailabilityTab();
        setupProfileTab();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNav.getSelectedItemId() != R.id.doctor_nav_dashboard) {
                    bottomNav.setSelectedItemId(R.id.doctor_nav_dashboard);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        refreshAll();
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.doctor_bottom_nav);
        tabDashboard = findViewById(R.id.tabDashboard);
        tabAppointments = findViewById(R.id.tabAppointments);
        tabAvailability = findViewById(R.id.tabAvailability);
        tabProfile = findViewById(R.id.tabProfile);

        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle);
        tvDoctorName = findViewById(R.id.tvDoctorName);
        tvBellBadge = findViewById(R.id.tvBellBadge);

        tvCountPending = findViewById(R.id.tvCountPending);
        tvCountConfirmed = findViewById(R.id.tvCountConfirmed);
        tvCountDone = findViewById(R.id.tvCountDone);
        tvEarnings = findViewById(R.id.tvEarnings);
        tvTodayScheduleStatus = findViewById(R.id.tvTodayScheduleStatus);
        tvScheduleSummary = findViewById(R.id.tvScheduleSummary);
        tvDashEmpty = findViewById(R.id.tvDashEmpty);

        etSearch = findViewById(R.id.etSearch);
        chipStatusGroup = findViewById(R.id.chipStatusGroup);
        chipPending = findViewById(R.id.chipPending);
        chipConfirmed = findViewById(R.id.chipConfirmed);
        chipCompleted = findViewById(R.id.chipCompleted);
        chipRejected = findViewById(R.id.chipRejected);
        tvEmpty = findViewById(R.id.tvEmpty);

        tvAvailSummary = findViewById(R.id.tvAvailSummary);
        chipDays = findViewById(R.id.chipDays);

        tvProfileInitials = findViewById(R.id.tvProfileInitials);
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileSpecialty = findViewById(R.id.tvProfileSpecialty);
        tvProfileRating = findViewById(R.id.tvProfileRating);
        tvProfileDept = findViewById(R.id.tvProfileDept);
        tvProfileExp = findViewById(R.id.tvProfileExp);
        tvProfileFee = findViewById(R.id.tvProfileFee);
        tvProfileDays = findViewById(R.id.tvProfileDays);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);

        findViewById(R.id.btnNotifications).setOnClickListener(v -> showNotificationsDialog());
    }

    private void setupNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            tabDashboard.setVisibility(id == R.id.doctor_nav_dashboard ? View.VISIBLE : View.GONE);
            tabAppointments.setVisibility(id == R.id.doctor_nav_appointments ? View.VISIBLE : View.GONE);
            tabAvailability.setVisibility(id == R.id.doctor_nav_availability ? View.VISIBLE : View.GONE);
            tabProfile.setVisibility(id == R.id.doctor_nav_profile ? View.VISIBLE : View.GONE);
            return true;
        });
    }

    private void setupDashboardShortcuts() {
        findViewById(R.id.cardPending).setOnClickListener(v -> openBookingsTab(R.id.chipPending));
        findViewById(R.id.cardConfirmed).setOnClickListener(v -> openBookingsTab(R.id.chipConfirmed));
        findViewById(R.id.cardDone).setOnClickListener(v -> openBookingsTab(R.id.chipCompleted));
        findViewById(R.id.tvSeeAllAppointments).setOnClickListener(v -> openBookingsTab(R.id.chipPending));
        findViewById(R.id.tvManageSchedule).setOnClickListener(v ->
                bottomNav.setSelectedItemId(R.id.doctor_nav_availability));

        pendingPreviewAdapter = new AppointmentAdapter(AppointmentAdapter.Mode.DOCTOR, this::handleAppointmentAction);
        ((RecyclerView) findViewById(R.id.rvPendingPreview)).setAdapter(pendingPreviewAdapter);
    }

    private void setupAppointmentsTab() {
        appointmentsAdapter = new AppointmentAdapter(AppointmentAdapter.Mode.DOCTOR, this::handleAppointmentAction);
        ((RecyclerView) findViewById(R.id.rv)).setAdapter(appointmentsAdapter);

        chipStatusGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = group.getCheckedChipId();
            if (checkedId == R.id.chipConfirmed) currentStatus = Appointment.CONFIRMED;
            else if (checkedId == R.id.chipCompleted) currentStatus = Appointment.COMPLETED;
            else if (checkedId == R.id.chipRejected) currentStatus = Appointment.REJECTED;
            else currentStatus = Appointment.PENDING;
            loadAppointments();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { loadAppointments(); }
        });
    }

    private void setupAvailabilityTab() {
        for (String day : AppRepository.DAYS) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_choice, chipDays, false);
            chip.setId(View.generateViewId());
            chip.setText(day);
            chip.setTag(day);
            chip.setChecked(doctor.getAvailableDays().contains(day));
            chipDays.addView(chip);
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (!suppressChipListener) {
                    saveAvailabilityFromChips(false);
                }
            });
        }

        findViewById(R.id.btnPresetWeekdays).setOnClickListener(v ->
                applyDayPreset(Arrays.asList("Mon", "Tue", "Wed", "Thu", "Fri")));
        findViewById(R.id.btnPresetSixDays).setOnClickListener(v ->
                applyDayPreset(Arrays.asList("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")));
        findViewById(R.id.btnPresetAllWeek).setOnClickListener(v ->
                applyDayPreset(Arrays.asList(AppRepository.DAYS)));
    }

    private void setupProfileTab() {
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditProfileDialog());
        findViewById(R.id.btnLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.logout)
                        .setMessage(R.string.logout_confirm)
                        .setNegativeButton(R.string.no, null)
                        .setPositiveButton(R.string.yes, (d, w) -> Session.logout(this))
                        .show());
    }

    private void openBookingsTab(int chipId) {
        chipStatusGroup.check(chipId);
        bottomNav.setSelectedItemId(R.id.doctor_nav_appointments);
    }

    private void handleAppointmentAction(Appointment appointment, int action) {
        if (action == AppointmentAdapter.CARD_CLICK) {
            showPatientSummaryDialog(appointment);
            return;
        }
        if (action == AppointmentAdapter.ACCEPT) {
            repo.setStatus(appointment, Appointment.CONFIRMED);
            refreshAll();
        } else if (action == AppointmentAdapter.REJECT) {
            repo.setStatus(appointment, Appointment.REJECTED);
            refreshAll();
        } else if (action == AppointmentAdapter.COMPLETE) {
            showCompleteAppointmentDialog(appointment);
        }
    }

    private void showCompleteAppointmentDialog(Appointment appointment) {
        View view = getLayoutInflater().inflate(R.layout.dialog_complete_appointment, null);
        ((TextView) view.findViewById(R.id.tvPatientSummaryLine)).setText(
                appointment.getPatientName() + " · "
                        + getString(R.string.token_number, appointment.getToken()));
        TextView tvReasonInfo = view.findViewById(R.id.tvReasonInfo);
        if (appointment.getReason() != null && !appointment.getReason().trim().isEmpty()) {
            tvReasonInfo.setVisibility(View.VISIBLE);
            tvReasonInfo.setText(getString(R.string.reason_prefix, appointment.getReason().trim()));
        }
        TextInputEditText etNotes = view.findViewById(R.id.etNotes);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.complete_appointment_title)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.complete_confirm_btn, (d, w) -> {
                    String notes = etNotes.getText() == null ? "" : etNotes.getText().toString().trim();
                    repo.completeAppointment(appointment, notes);
                    Toast.makeText(this, R.string.appointment_completed, Toast.LENGTH_SHORT).show();
                    refreshAll();
                })
                .show();
    }

    private void showPatientSummaryDialog(Appointment appointment) {
        View view = getLayoutInflater().inflate(R.layout.dialog_patient_summary, null);
        User patient = repo.getUserById(appointment.getPatientId());

        String photo = patient != null ? patient.getPhotoUri() : null;
        String name = patient != null ? patient.getName() : appointment.getPatientName();
        Utils.bindAvatar(view.findViewById(R.id.ivPhoto), view.findViewById(R.id.tvInitials),
                photo, name);
        ((TextView) view.findViewById(R.id.tvName)).setText(name);

        String contact = getString(R.string.not_added);
        if (patient != null) {
            String phone = patient.getPhone();
            if (phone != null && !phone.trim().isEmpty()) {
                contact = patient.getEmail() + " · " + phone.trim();
            } else {
                contact = patient.getEmail();
            }
        }
        ((TextView) view.findViewById(R.id.tvContact)).setText(contact);

        String gender = (patient != null && patient.getGender() != null && !patient.getGender().trim().isEmpty())
                ? patient.getGender().trim() : getString(R.string.not_added);
        String age = (patient != null && patient.getAge() != null && !patient.getAge().trim().isEmpty())
                ? getString(R.string.age_years, patient.getAge().trim()) : getString(R.string.not_added);
        String blood = (patient != null && patient.getBloodGroup() != null && !patient.getBloodGroup().trim().isEmpty())
                ? patient.getBloodGroup().trim() : getString(R.string.not_added);
        String emergency = (patient != null && patient.getEmergencyContact() != null && !patient.getEmergencyContact().trim().isEmpty())
                ? patient.getEmergencyContact().trim() : getString(R.string.not_added);
        String notes = (patient != null && patient.getMedicalNotes() != null && !patient.getMedicalNotes().trim().isEmpty())
                ? patient.getMedicalNotes().trim() : getString(R.string.none_reported);

        ((TextView) view.findViewById(R.id.tvGender)).setText(gender);
        ((TextView) view.findViewById(R.id.tvAge)).setText(age);
        ((TextView) view.findViewById(R.id.tvBloodGroup)).setText(blood);
        ((TextView) view.findViewById(R.id.tvEmergency)).setText(emergency);
        ((TextView) view.findViewById(R.id.tvMedicalNotes)).setText(notes);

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

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.patient_details_title)
                .setView(view)
                .setNegativeButton(R.string.close, null);

        if (Appointment.PENDING.equals(appointment.getStatus())) {
            builder.setPositiveButton(R.string.accept, (d, w) -> {
                repo.setStatus(appointment, Appointment.CONFIRMED);
                refreshAll();
            });
        } else if (Appointment.CONFIRMED.equals(appointment.getStatus())) {
            builder.setPositiveButton(R.string.mark_completed, (d, w) ->
                    showCompleteAppointmentDialog(appointment));
        }
        builder.show();
    }

    private void applyDayPreset(List<String> presetDays) {
        suppressChipListener = true;
        for (int i = 0; i < chipDays.getChildCount(); i++) {
            Chip chip = (Chip) chipDays.getChildAt(i);
            chip.setChecked(presetDays.contains(chip.getTag()));
        }
        suppressChipListener = false;
        saveAvailabilityFromChips(true);
    }

    private void saveAvailabilityFromChips(boolean showToast) {
        List<String> days = new ArrayList<>();
        for (int i = 0; i < chipDays.getChildCount(); i++) {
            Chip chip = (Chip) chipDays.getChildAt(i);
            if (chip.isChecked()) days.add((String) chip.getTag());
        }
        repo.setAvailability(doctor, days);
        bindScheduleInfo();
        if (showToast) {
            Toast.makeText(this, R.string.availability_saved, Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshAll() {
        bindHeaderAndProfile();
        bindScheduleInfo();
        bindDashboardStats();
        loadAppointments();
    }

    private void bindHeaderAndProfile() {
        tvHeaderSubtitle.setText(doctor.getSpecialty() + " · " + doctor.getDepartment());
        tvDoctorName.setText(doctor.getName());
        int unread = repo.getUnreadNotificationCount(user.getId());
        if (unread > 0) {
            tvBellBadge.setText(unread > 9 ? "9+" : String.valueOf(unread));
            tvBellBadge.setVisibility(View.VISIBLE);
        } else {
            tvBellBadge.setVisibility(View.GONE);
        }

        Utils.bindAvatar(ivProfilePhoto, tvProfileInitials, doctor.getPhotoUri(), doctor.getName());
        tvProfileName.setText(doctor.getName());
        tvProfileSpecialty.setText(doctor.getSpecialty() + " · " + doctor.getDepartment());
        tvProfileRating.setText(doctor.getRating() > 0
                ? "★ " + String.format(Locale.US, "%.1f", doctor.getRating())
                : getString(R.string.new_label));

        tvProfileDept.setText(doctor.getDepartment());
        tvProfileExp.setText(getString(R.string.experience_years, doctor.getExperience()));
        tvProfileFee.setText(getString(R.string.fee_value, doctor.getFee()));
        tvProfileEmail.setText(user.getEmail());
    }

    private void bindScheduleInfo() {
        List<String> days = doctor.getAvailableDays();
        String summary = days.isEmpty()
                ? getString(R.string.no_working_days)
                : getString(R.string.working_days_summary, days.size(), Utils.formatDaysSummary(days));

        tvScheduleSummary.setText(Utils.formatDaysSummary(days) + " · 09:00 AM – 02:30 PM");
        tvAvailSummary.setText(summary);
        tvProfileDays.setText(Utils.formatDaysSummary(days));

        boolean availableToday = days.contains(Utils.todayShort());
        tvTodayScheduleStatus.setText(availableToday ? R.string.available_today : R.string.off_today);
        tvTodayScheduleStatus.setBackgroundResource(availableToday ? R.drawable.bg_pill_ok : R.drawable.bg_pill_done);
        tvTodayScheduleStatus.setTextColor(ContextCompat.getColor(this,
                availableToday ? R.color.pill_ok_text : R.color.pill_done_text));
    }

    private void bindDashboardStats() {
        int pendingCount = repo.countForDoctor(doctor.getId(), Appointment.PENDING);
        int confirmedCount = repo.countForDoctor(doctor.getId(), Appointment.CONFIRMED);
        int doneCount = repo.countForDoctor(doctor.getId(), Appointment.COMPLETED);
        int rejectedCount = repo.countForDoctor(doctor.getId(), Appointment.REJECTED);

        tvCountPending.setText(String.valueOf(pendingCount));
        tvCountConfirmed.setText(String.valueOf(confirmedCount));
        tvCountDone.setText(String.valueOf(doneCount));
        tvEarnings.setText(getString(R.string.fee_value, doneCount * doctor.getFee()));

        chipPending.setText(getString(R.string.filter_count, getString(R.string.status_pending), pendingCount));
        chipConfirmed.setText(getString(R.string.filter_count, getString(R.string.status_confirmed), confirmedCount));
        chipCompleted.setText(getString(R.string.filter_count, getString(R.string.status_completed), doneCount));
        chipRejected.setText(getString(R.string.filter_count, getString(R.string.status_rejected), rejectedCount));

        List<Appointment> pendingList = repo.getAppointmentsForDoctor(doctor.getId(), Appointment.PENDING);
        List<Appointment> preview = pendingList.size() > 3 ? pendingList.subList(0, 3) : pendingList;
        pendingPreviewAdapter.setData(preview);
        tvDashEmpty.setVisibility(preview.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadAppointments() {
        List<Appointment> list = repo.getAppointmentsForDoctor(doctor.getId(), currentStatus);
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (!query.isEmpty()) {
            List<Appointment> filtered = new ArrayList<>();
            for (Appointment a : list) {
                boolean matchesName = a.getPatientName().toLowerCase(Locale.ROOT).contains(query);
                boolean matchesToken = String.valueOf(a.getToken()).contains(query);
                if (matchesName || matchesToken) {
                    filtered.add(a);
                }
            }
            list = filtered;
        }
        appointmentsAdapter.setData(list);
        tvEmpty.setVisibility(appointmentsAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void showNotificationsDialog() {
        List<AppNotification> list = repo.getNotifications(user.getId());
        if (list.isEmpty()) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.notifications)
                    .setMessage(R.string.no_notifications)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return;
        }
        RecyclerView rv = new RecyclerView(this);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        rv.setPadding(pad, pad / 2, pad, 0);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new NotificationAdapter(list));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.notifications)
                .setView(rv)
                .setNeutralButton(R.string.clear_all, (d, w) -> {
                    repo.clearNotifications(user.getId());
                    Toast.makeText(this, R.string.notifications_cleared, Toast.LENGTH_SHORT).show();
                    bindHeaderAndProfile();
                })
                .setPositiveButton(R.string.close, null)
                .create();
        dialog.setOnDismissListener(d -> {
            repo.markAllNotificationsRead(user.getId());
            bindHeaderAndProfile();
        });
        dialog.show();
    }

    private void updateDialogPhotoPreview() {
        if (activeDialogPhoto == null || activeDialogInitials == null) return;
        String name = activeNameInput == null || activeNameInput.getText() == null
                ? "" : activeNameInput.getText().toString().trim();
        Utils.bindAvatar(activeDialogPhoto, activeDialogInitials, pendingPhotoUri, name);
        boolean hasPhoto = pendingPhotoUri != null && !pendingPhotoUri.isEmpty();
        if (activeChooseBtn != null) {
            activeChooseBtn.setText(hasPhoto ? R.string.change_photo : R.string.choose_photo);
        }
        if (activeRemoveBtn != null) {
            activeRemoveBtn.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
        }
    }

    private void showEditProfileDialog() {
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
        pendingPhotoUri = doctor.getPhotoUri();

        etName.setText(doctor.getName());
        etSpecialty.setText(doctor.getSpecialty());
        etExperience.setText(String.valueOf(doctor.getExperience()));
        etFee.setText(String.valueOf(doctor.getFee()));
        actDepartment.setText(doctor.getDepartment(), false);

        updateDialogPhotoPreview();
        etName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { updateDialogPhotoPreview(); }
        });

        activeChooseBtn.setOnClickListener(v ->
                pickPhotoLauncher.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        activeRemoveBtn.setOnClickListener(v -> {
            pendingPhotoUri = null;
            updateDialogPhotoPreview();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.edit_doctor_profile)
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
                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    String specialty = etSpecialty.getText() == null ? "" : etSpecialty.getText().toString().trim();
                    String department = actDepartment.getText() == null ? "" : actDepartment.getText().toString().trim();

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
                    int experience, fee;
                    try {
                        experience = Integer.parseInt(etExperience.getText() == null ? "" : etExperience.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        etExperience.setError(getString(R.string.error_field_required));
                        return;
                    }
                    try {
                        fee = Integer.parseInt(etFee.getText() == null ? "" : etFee.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        etFee.setError(getString(R.string.error_field_required));
                        return;
                    }

                    repo.updateDoctorProfile(doctor, name, specialty, department, experience, fee);
                    doctor.setPhotoUri(pendingPhotoUri);
                    repo.save();
                    Toast.makeText(this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    refreshAll();
                }));
        dialog.show();
    }
}
