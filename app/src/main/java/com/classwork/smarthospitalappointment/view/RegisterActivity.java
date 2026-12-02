package com.classwork.smarthospitalappointment.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);

        findViewById(R.id.btnRegister).setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void attemptRegister() {
        String name = text(etName);

        String email = text(etEmail);
        String password = text(etPassword);
        String confirm = text(etConfirm);

        if (TextUtils.isEmpty(name)) {
            etName.setError(getString(R.string.error_name_required));
            return;
        }

        if (!Utils.validEmail(email)) {
            etEmail.setError(getString(R.string.error_email_invalid));
            return;
        }
        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password_short));
            return;
        }
        if (!password.equals(confirm)) {
            etConfirm.setError(getString(R.string.error_password_mismatch));
            return;
        }

        AppRepository repo = AppRepository.get();
        if (repo.emailExists(email)) {
            etEmail.setError(getString(R.string.error_email_taken));
            return;
        }

        // Firebase createUserWithEmailAndPassword() goes here later.
        repo.register(name, email, password);
        Toast.makeText(this, R.string.account_created, Toast.LENGTH_LONG).show();

        Intent result = new Intent();
        result.putExtra("email", email);
        setResult(RESULT_OK, result);
        finish();
    }
}
