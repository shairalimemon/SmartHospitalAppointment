package com.classwork.smarthospitalappointment.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButtonToggleGroup roleToggle;

    private final ActivityResultLauncher<Intent> registerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String email = result.getData().getStringExtra("email");
                    if (email != null) etEmail.setText(email);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Session.currentUser != null) {
            routeToDashboard(Session.currentUser);
            return;
        }
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        roleToggle = findViewById(R.id.roleToggle);

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                registerLauncher.launch(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.tvForgot).setOnClickListener(v -> showForgotDialog());
    }

    private String selectedRole() {
        int id = roleToggle.getCheckedButtonId();
        if (id == R.id.btnDoctor) return User.DOCTOR;
        if (id == R.id.btnAdmin) return User.ADMIN;
        return User.PATIENT;
    }

    private int roleLabel(String role) {
        if (User.DOCTOR.equals(role)) return R.string.role_doctor;
        if (User.ADMIN.equals(role)) return R.string.role_admin;
        return R.string.role_patient;
    }

    private void attemptLogin() {
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString().trim();

        if (!Utils.validEmail(email)) {
            etEmail.setError(getString(R.string.error_email_invalid));
            return;
        }
        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password_short));
            return;
        }

        User user = AppRepository.get().login(email, password);
        if (user == null) {
            Toast.makeText(this, R.string.login_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        String role = selectedRole();
        if (!user.getRole().equals(role)) {
            Toast.makeText(this,
                    getString(R.string.error_role_mismatch, getString(roleLabel(role))),
                    Toast.LENGTH_LONG).show();
            return;
        }

        Session.login(this, user);
        routeToDashboard(user);
    }

    private void routeToDashboard(User user) {
        Class<?> target;
        if (User.DOCTOR.equals(user.getRole())) target = DoctorDashboardActivity.class;
        else if (User.ADMIN.equals(user.getRole())) target = AdminDashboardActivity.class;
        else target = MainActivity.class;

        startActivity(new Intent(this, target));
        finish();
    }

    private void showForgotDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_forgot, null);
        TextInputEditText etForgotEmail = view.findViewById(R.id.etEmail);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.reset_password)
                .setView(view)
                .setPositiveButton(R.string.send_reset_link, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(b -> {
                    String email = etForgotEmail.getText() == null
                            ? "" : etForgotEmail.getText().toString().trim();
                    if (!Utils.validEmail(email)) {
                        etForgotEmail.setError(getString(R.string.error_email_invalid));
                        return;
                    }
                    // Firebase sendPasswordResetEmail() goes here later.
                    Toast.makeText(this, R.string.reset_link_sent, Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                }));
        dialog.show();
    }
}
