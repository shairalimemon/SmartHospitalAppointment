package com.classwork.smarthospitalappointment.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.AppointmentAdapter;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class DoctorDashboardActivity extends AppCompatActivity {

    private final AppRepository repo = AppRepository.get();
    private Doctor doctor;
    private AppointmentAdapter adapter;
    private String currentStatus = Appointment.PENDING;
    private TextView tvCountPending, tvCountConfirmed, tvCountDone, tvEarnings, tvEmpty;
    private ChipGroup chipDays;
    private TextInputEditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        User user = Session.currentUser;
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

        BottomNavigationView bottomNav = findViewById(R.id.doctor_bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            ScrollView scroll = findViewById(R.id.doctor_dashboard_scroll);
            if (itemId == R.id.doctor_nav_profile) {
                scroll.post(() -> scroll.smoothScrollTo(0, 0));
                showEditProfileDialog();
                return true;
            }
            int targetId = itemId == R.id.doctor_nav_appointments
                    ? R.id.statusToggle
                    : itemId == R.id.doctor_nav_availability
                    ? R.id.chipDays : R.id.tvDoctorName;
            View target = findViewById(targetId);
            scroll.post(() -> scroll.smoothScrollTo(0, target.getTop()));
            return true;
        });

        ((TextView) findViewById(R.id.tvDoctorName)).setText(user.getName());
        tvCountPending = findViewById(R.id.tvCountPending);
        tvCountConfirmed = findViewById(R.id.tvCountConfirmed);
        tvCountDone = findViewById(R.id.tvCountDone);
        tvEarnings = findViewById(R.id.tvEarnings);
        tvEmpty = findViewById(R.id.tvEmpty);
        chipDays = findViewById(R.id.chipDays);
        etSearch = findViewById(R.id.etSearch);

        findViewById(R.id.btnLogout).setOnClickListener(v -> Session.logout(this));

        buildAvailabilityChips();

        adapter = new AppointmentAdapter(AppointmentAdapter.Mode.DOCTOR, (appointment, action) -> {
            if (action == AppointmentAdapter.ACCEPT) {
                repo.setStatus(appointment, Appointment.CONFIRMED);
            } else if (action == AppointmentAdapter.REJECT) {
                repo.setStatus(appointment, Appointment.REJECTED);
            } else if (action == AppointmentAdapter.COMPLETE) {
                repo.setStatus(appointment, Appointment.COMPLETED);
            }
            load();
        });
        ((RecyclerView) findViewById(R.id.rv)).setAdapter(adapter);

        MaterialButtonToggleGroup toggle = findViewById(R.id.statusToggle);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnConfirmed) currentStatus = Appointment.CONFIRMED;
            else if (checkedId == R.id.btnDone) currentStatus = Appointment.COMPLETED;
            else currentStatus = Appointment.PENDING;
            load();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { load(); }
        });

        load();
    }

    private void buildAvailabilityChips() {
        for (String day : AppRepository.DAYS) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_choice, chipDays, false);
            chip.setId(View.generateViewId());
            chip.setText(day);
            chip.setTag(day);
            chip.setChecked(doctor.getAvailableDays().contains(day));
            chipDays.addView(chip);
            chip.setOnCheckedChangeListener((button, checked) -> saveAvailability());
        }
    }

    private void saveAvailability() {
        List<String> days = new ArrayList<>();
        for (int i = 0; i < chipDays.getChildCount(); i++) {
            Chip chip = (Chip) chipDays.getChildAt(i);
            if (chip.isChecked()) days.add((String) chip.getTag());
        }
        repo.setAvailability(doctor, days);
        Toast.makeText(this, R.string.availability_saved, Toast.LENGTH_SHORT).show();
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

        etName.setText(doctor.getName());
        etSpecialty.setText(doctor.getSpecialty());
        etExperience.setText(String.valueOf(doctor.getExperience()));
        etFee.setText(String.valueOf(doctor.getFee()));
        actDepartment.setText(doctor.getDepartment(), false);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.edit_doctor_profile)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(b -> {
                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    String specialty = etSpecialty.getText() == null ? "" : etSpecialty.getText().toString().trim();
                    String department = actDepartment.getText() == null ? "" : actDepartment.getText().toString().trim();

                    if (name.isEmpty() || specialty.isEmpty() || department.isEmpty()) {
                        Toast.makeText(this, R.string.error_field_required, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int experience, fee;
                    try {
                        experience = Integer.parseInt(etExperience.getText().toString().trim());
                        fee = Integer.parseInt(etFee.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, R.string.error_field_required, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    doctor.setName(name);
                    doctor.setSpecialty(specialty);
                    doctor.setDepartment(department);
                    doctor.setExperience(experience);
                    doctor.setFee(fee);
                    if (Session.currentUser != null) {
                        Session.currentUser.setName(name);
                    }

                    ((TextView) findViewById(R.id.tvDoctorName)).setText(name);
                    Toast.makeText(this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    load();
                }));
        dialog.show();
    }

    private void load() {
        List<Appointment> list = repo.getAppointmentsForDoctor(doctor.getId(), currentStatus);
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString().trim().toLowerCase();
        if (!query.isEmpty()) {
            List<Appointment> filtered = new ArrayList<>();
            for (Appointment a : list) {
                if (a.getPatientName().toLowerCase().contains(query)) {
                    filtered.add(a);
                }
            }
            list = filtered;
        }
        adapter.setData(list);
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        tvCountPending.setText(String.valueOf(repo.countForDoctor(doctor.getId(), Appointment.PENDING)));
        tvCountConfirmed.setText(String.valueOf(repo.countForDoctor(doctor.getId(), Appointment.CONFIRMED)));
        tvCountDone.setText(String.valueOf(repo.countForDoctor(doctor.getId(), Appointment.COMPLETED)));

        int completedCount = repo.countForDoctor(doctor.getId(), Appointment.COMPLETED);
        int totalEarnings = completedCount * doctor.getFee();
        tvEarnings.setText(getString(R.string.fee_value, totalEarnings));
    }
}
