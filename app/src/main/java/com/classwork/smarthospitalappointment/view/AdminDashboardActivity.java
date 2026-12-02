package com.classwork.smarthospitalappointment.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.AppointmentAdapter;
import com.classwork.smarthospitalappointment.adapter.DoctorAdapter;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

public class AdminDashboardActivity extends AppCompatActivity {

    private final AppRepository repo = AppRepository.get();
    private RecyclerView rv;
    private TextView tvEmpty, tvCountDoctors, tvCountPatients, tvCountAppointments;
    private View fabAdd;
    private DoctorAdapter doctorAdapter;
    private AppointmentAdapter appointmentAdapter;
    private boolean showingDoctors = true;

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

        rv = findViewById(R.id.rv);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvCountDoctors = findViewById(R.id.tvCountDoctors);
        tvCountPatients = findViewById(R.id.tvCountPatients);
        tvCountAppointments = findViewById(R.id.tvCountAppointments);
        fabAdd = findViewById(R.id.fabAdd);

        findViewById(R.id.btnLogout).setOnClickListener(v -> Session.logout(this));
        fabAdd.setOnClickListener(v -> showDoctorDialog(null));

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
        appointmentAdapter = new AppointmentAdapter(AppointmentAdapter.Mode.ADMIN, null);

        MaterialButtonToggleGroup toggle = findViewById(R.id.tabToggle);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            showingDoctors = checkedId == R.id.btnDoctors;
            refresh();
        });

        refresh();
    }

    private void refresh() {
        tvCountDoctors.setText(String.valueOf(repo.getDoctors().size()));
        tvCountPatients.setText(String.valueOf(repo.getPatientCount()));
        tvCountAppointments.setText(String.valueOf(repo.getAllAppointments().size()));

        if (showingDoctors) {
            rv.setAdapter(doctorAdapter);
            doctorAdapter.setData(repo.getDoctors());
            fabAdd.setVisibility(View.VISIBLE);
            tvEmpty.setText(R.string.no_doctors_found);
            tvEmpty.setVisibility(doctorAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        } else {
            rv.setAdapter(appointmentAdapter);
            appointmentAdapter.setData(repo.getAllAppointments());
            fabAdd.setVisibility(View.GONE);
            tvEmpty.setText(R.string.no_appointments);
            tvEmpty.setVisibility(appointmentAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void confirmDelete(Doctor doctor) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete)
                .setMessage(R.string.delete_doctor_confirm)
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    repo.deleteDoctor(doctor);
                    Toast.makeText(this, R.string.doctor_deleted, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .show();
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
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

        if (existing != null) {
            etName.setText(existing.getName());
            etSpecialty.setText(existing.getSpecialty());
            etExperience.setText(String.valueOf(existing.getExperience()));
            etFee.setText(String.valueOf(existing.getFee()));
            actDepartment.setText(existing.getDepartment(), false);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? R.string.add_doctor : R.string.edit_doctor)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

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
                    } catch (NumberFormatException e) {
                        etExperience.setError(getString(R.string.error_field_required));
                        return;
                    }
                    try {
                        fee = Integer.parseInt(text(etFee));
                    } catch (NumberFormatException e) {
                        etFee.setError(getString(R.string.error_field_required));
                        return;
                    }

                    if (existing == null) {
                        repo.addDoctor(name, specialty, department, experience, fee);
                    } else {
                        existing.setName(name);
                        existing.setSpecialty(specialty);
                        existing.setDepartment(department);
                        existing.setExperience(experience);
                        existing.setFee(fee);
                    }
                    Toast.makeText(this, R.string.doctor_saved, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    refresh();
                }));
        dialog.show();
    }
}
