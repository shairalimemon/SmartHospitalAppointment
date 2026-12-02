package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileFragment extends Fragment {

    private View root;

    private boolean pickingForDialog = false;
    private String pendingPhotoUri;
    private ImageView activeDialogPhoto;
    private TextView activeDialogInitials;
    private Button activeChooseBtn, activeRemoveBtn;
    private TextInputEditText activeNameInput;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null || getContext() == null) return;
                String savedPath = Utils.savePatientPhoto(requireContext(), uri);
                if (savedPath == null) {
                    Toast.makeText(requireContext(), R.string.photo_load_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (pickingForDialog) {
                    pendingPhotoUri = savedPath;
                    updateDialogPhotoPreview();
                } else {
                    User user = Session.currentUser;
                    if (user != null) {
                        user.setPhotoUri(savedPath);
                        AppRepository.get().save();
                        bindUser();
                        Toast.makeText(requireContext(), R.string.photo_updated, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_profile, container, false);
        bindUser();

        root.findViewById(R.id.avatarContainer).setOnClickListener(v -> onAvatarTapped());
        root.findViewById(R.id.statsRow).setOnClickListener(v ->
                ((MainActivity) requireActivity()).openBookings());
        root.findViewById(R.id.btnEdit).setOnClickListener(v -> showEditDialog());
        root.findViewById(R.id.btnChangePassword).setOnClickListener(v -> showChangePasswordDialog());
        root.findViewById(R.id.btnLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.logout)
                        .setMessage(R.string.logout_confirm)
                        .setNegativeButton(R.string.no, null)
                        .setPositiveButton(R.string.yes, (d, w) -> Session.logout(requireActivity()))
                        .show());
        return root;
    }

    private void onAvatarTapped() {
        User user = Session.currentUser;
        if (user == null) return;
        if (user.getPhotoUri() == null || user.getPhotoUri().isEmpty()) {
            launchPhotoPicker(false);
            return;
        }
        String[] options = {getString(R.string.change_photo), getString(R.string.remove_photo)};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.patient_photo)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        launchPhotoPicker(false);
                    } else {
                        user.setPhotoUri(null);
                        AppRepository.get().save();
                        bindUser();
                        Toast.makeText(requireContext(), R.string.photo_removed, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void launchPhotoPicker(boolean forDialog) {
        pickingForDialog = forDialog;
        pickPhotoLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void bindUser() {
        User user = Session.currentUser;
        if (user == null || root == null) return;
        AppRepository repo = AppRepository.get();

        Utils.bindAvatar(root.findViewById(R.id.ivPhoto),
                root.findViewById(R.id.tvInitials), user.getPhotoUri(), user.getName());
        ((TextView) root.findViewById(R.id.tvName)).setText(user.getName());
        ((TextView) root.findViewById(R.id.tvRole)).setText(R.string.role_patient);
        ((TextView) root.findViewById(R.id.tvEmail)).setText(user.getEmail());

        bindOptionalText(root.findViewById(R.id.tvPhone), user.getPhone(), R.string.phone_not_added);
        bindOptionalText(root.findViewById(R.id.tvGender), user.getGender(), R.string.not_added);
        String ageText = (user.getAge() != null && !user.getAge().trim().isEmpty())
                ? getString(R.string.age_years, user.getAge().trim()) : null;
        bindOptionalText(root.findViewById(R.id.tvAge), ageText, R.string.not_added);
        bindOptionalText(root.findViewById(R.id.tvAddress), user.getAddress(), R.string.not_added);
        bindOptionalText(root.findViewById(R.id.tvBloodGroup), user.getBloodGroup(), R.string.not_added);
        bindOptionalText(root.findViewById(R.id.tvEmergencyContact),
                user.getEmergencyContact(), R.string.not_added);
        bindOptionalText(root.findViewById(R.id.tvMedicalNotes),
                user.getMedicalNotes(), R.string.none_reported);

        int upcoming = repo.getAppointmentsForPatient(user.getId(), AppRepository.GROUP_UPCOMING).size();
        int completed = repo.getAppointmentsForPatient(user.getId(), AppRepository.GROUP_PAST).size();
        int total = repo.countAppointmentsForPatient(user.getId());
        ((TextView) root.findViewById(R.id.tvStatUpcoming)).setText(String.valueOf(upcoming));
        ((TextView) root.findViewById(R.id.tvStatCompleted)).setText(String.valueOf(completed));
        ((TextView) root.findViewById(R.id.tvStatTotal)).setText(String.valueOf(total));
    }

    private void bindOptionalText(TextView tv, String value, int emptyRes) {
        boolean empty = value == null || value.trim().isEmpty();
        tv.setText(empty ? getString(emptyRes) : value.trim());
        tv.setTextColor(ContextCompat.getColor(requireContext(),
                empty ? R.color.text_muted : R.color.text_dark));
    }

    private void showEditDialog() {
        User user = Session.currentUser;
        if (user == null) return;
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);

        activeDialogPhoto = view.findViewById(R.id.ivDialogPhoto);
        activeDialogInitials = view.findViewById(R.id.tvDialogInitials);
        activeChooseBtn = view.findViewById(R.id.btnChoosePhoto);
        activeRemoveBtn = view.findViewById(R.id.btnRemovePhoto);

        TextInputEditText etName = view.findViewById(R.id.etName);
        activeNameInput = etName;
        TextInputEditText etPhone = view.findViewById(R.id.etPhone);
        MaterialAutoCompleteTextView actGender = view.findViewById(R.id.actGender);
        TextInputEditText etAge = view.findViewById(R.id.etAge);
        MaterialAutoCompleteTextView actBloodGroup = view.findViewById(R.id.actBloodGroup);
        TextInputEditText etAddress = view.findViewById(R.id.etAddress);
        TextInputEditText etEmergency = view.findViewById(R.id.etEmergencyContact);
        TextInputEditText etNotes = view.findViewById(R.id.etMedicalNotes);

        actGender.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, AppRepository.GENDERS));
        actBloodGroup.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, AppRepository.BLOOD_GROUPS));

        etName.setText(user.getName());
        etPhone.setText(nonNull(user.getPhone()));
        actGender.setText(nonNull(user.getGender()), false);
        etAge.setText(nonNull(user.getAge()));
        actBloodGroup.setText(nonNull(user.getBloodGroup()), false);
        etAddress.setText(nonNull(user.getAddress()));
        etEmergency.setText(nonNull(user.getEmergencyContact()));
        etNotes.setText(nonNull(user.getMedicalNotes()));

        pendingPhotoUri = user.getPhotoUri();
        updateDialogPhotoPreview();

        activeChooseBtn.setOnClickListener(v -> launchPhotoPicker(true));
        activeRemoveBtn.setOnClickListener(v -> {
            pendingPhotoUri = null;
            updateDialogPhotoPreview();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_profile)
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
                    String name = textOf(etName);
                    String phone = textOf(etPhone);
                    String gender = actGender.getText() == null ? "" : actGender.getText().toString().trim();
                    String ageStr = textOf(etAge);
                    String bloodGroup = actBloodGroup.getText() == null ? "" : actBloodGroup.getText().toString().trim();
                    String address = textOf(etAddress);
                    String emergency = textOf(etEmergency);
                    String notes = textOf(etNotes);

                    if (name.isEmpty()) {
                        etName.setError(getString(R.string.error_name_required));
                        return;
                    }
                    if (!phone.isEmpty() && phone.length() < 10) {
                        etPhone.setError(getString(R.string.error_phone_invalid));
                        return;
                    }
                    if (!ageStr.isEmpty()) {
                        try {
                            int ageVal = Integer.parseInt(ageStr);
                            if (ageVal < 1 || ageVal > 120) {
                                etAge.setError(getString(R.string.error_age_invalid));
                                return;
                            }
                        } catch (NumberFormatException e) {
                            etAge.setError(getString(R.string.error_age_invalid));
                            return;
                        }
                    }

                    user.setName(name);
                    user.setPhone(phone);
                    user.setPhotoUri(pendingPhotoUri);
                    user.setGender(gender);
                    user.setAge(ageStr);
                    user.setBloodGroup(bloodGroup);
                    user.setAddress(address);
                    user.setEmergencyContact(emergency);
                    user.setMedicalNotes(notes);
                    AppRepository.get().updatePatientName(user.getId(), name);

                    bindUser();
                    Toast.makeText(requireContext(), R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void showChangePasswordDialog() {
        User user = Session.currentUser;
        if (user == null) return;
        View view = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        TextInputEditText etCurrent = view.findViewById(R.id.etCurrentPassword);
        TextInputEditText etNew = view.findViewById(R.id.etNewPassword);
        TextInputEditText etConfirm = view.findViewById(R.id.etConfirmPassword);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.change_password)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(b -> {
                    String current = textOf(etCurrent);
                    String next = textOf(etNew);
                    String confirm = textOf(etConfirm);

                    if (!user.getPassword().equals(current)) {
                        etCurrent.setError(getString(R.string.error_current_password));
                        return;
                    }
                    if (next.length() < 6) {
                        etNew.setError(getString(R.string.error_password_short));
                        return;
                    }
                    if (!next.equals(confirm)) {
                        etConfirm.setError(getString(R.string.error_password_mismatch));
                        return;
                    }
                    user.setPassword(next);
                    AppRepository.get().save();
                    Toast.makeText(requireContext(), R.string.password_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void updateDialogPhotoPreview() {
        if (activeDialogPhoto == null || activeDialogInitials == null) return;
        String previewName = activeNameInput != null && activeNameInput.getText() != null
                && !activeNameInput.getText().toString().trim().isEmpty()
                ? activeNameInput.getText().toString().trim()
                : (Session.currentUser != null ? Session.currentUser.getName() : "");
        Utils.bindAvatar(activeDialogPhoto, activeDialogInitials, pendingPhotoUri, previewName);
        boolean hasPhoto = pendingPhotoUri != null && !pendingPhotoUri.isEmpty();
        if (activeChooseBtn != null) {
            activeChooseBtn.setText(hasPhoto ? R.string.change_photo : R.string.choose_photo);
        }
        if (activeRemoveBtn != null) {
            activeRemoveBtn.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
        }
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }

    private static String textOf(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
