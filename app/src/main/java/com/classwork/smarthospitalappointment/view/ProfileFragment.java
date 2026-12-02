package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.utils.Session;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_profile, container, false);
        bindUser();

        root.findViewById(R.id.btnEdit).setOnClickListener(v -> showEditDialog());
        root.findViewById(R.id.btnLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.logout)
                        .setMessage(R.string.logout_confirm)
                        .setNegativeButton(R.string.no, null)
                        .setPositiveButton(R.string.yes, (d, w) -> Session.logout(requireActivity()))
                        .show());
        return root;
    }

    private void bindUser() {
        User user = Session.currentUser;
        ((TextView) root.findViewById(R.id.tvInitials)).setText(Utils.initials(user.getName()));
        ((TextView) root.findViewById(R.id.tvName)).setText(user.getName());
        ((TextView) root.findViewById(R.id.tvRole)).setText(R.string.role_patient);
        ((TextView) root.findViewById(R.id.tvEmail)).setText(user.getEmail());
        ((TextView) root.findViewById(R.id.tvPhone)).setText(user.getPhone());
    }

    private void showEditDialog() {
        User user = Session.currentUser;
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        TextInputEditText etName = view.findViewById(R.id.etName);
        TextInputEditText etPhone = view.findViewById(R.id.etPhone);
        etName.setText(user.getName());
        etPhone.setText(user.getPhone());

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_profile)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(b -> {
                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    String phone = etPhone.getText() == null ? "" : etPhone.getText().toString().trim();
                    if (name.isEmpty()) {
                        etName.setError(getString(R.string.error_name_required));
                        return;
                    }
                    if (phone.length() < 10) {
                        etPhone.setError(getString(R.string.error_phone_invalid));
                        return;
                    }
                    user.setName(name);
                    user.setPhone(phone);
                    bindUser();
                    Toast.makeText(requireContext(), R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));
        dialog.show();
    }
}
