package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Locale;

public class DoctorDetailsFragment extends Fragment {

    private static final String ARG_DOCTOR_ID = "doctorId";

    public static DoctorDetailsFragment newInstance(String doctorId) {
        DoctorDetailsFragment f = new DoctorDetailsFragment();
        Bundle b = new Bundle();
        b.putString(ARG_DOCTOR_ID, doctorId);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_doctor_details, container, false);
        MainActivity main = (MainActivity) requireActivity();

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        Doctor doctor = AppRepository.get().getDoctor(requireArguments().getString(ARG_DOCTOR_ID));
        if (doctor == null) {
            view.post(() -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
            return view;
        }

        ((TextView) view.findViewById(R.id.tvInitials)).setText(doctor.getInitials());
        ((TextView) view.findViewById(R.id.tvName)).setText(doctor.getName());
        ((TextView) view.findViewById(R.id.tvSpecialty)).setText(
                doctor.getSpecialty() + " · " + doctor.getDepartment());
        ((TextView) view.findViewById(R.id.tvExperienceValue)).setText(
                getString(R.string.years_short, doctor.getExperience()));
        ((TextView) view.findViewById(R.id.tvRatingValue)).setText(doctor.getRating() > 0
                ? String.format(Locale.US, "%.1f", doctor.getRating())
                : getString(R.string.new_label));
        ((TextView) view.findViewById(R.id.tvFeeValue)).setText(
                getString(R.string.fee_value, doctor.getFee()));
        ((TextView) view.findViewById(R.id.tvAbout)).setText(getString(
                R.string.doctor_about_template, doctor.getSpecialty(), doctor.getExperience()));

        ChipGroup chipDays = view.findViewById(R.id.chipDays);
        for (String day : AppRepository.DAYS) {
            if (!doctor.getAvailableDays().contains(day)) continue;
            Chip chip = (Chip) inflater.inflate(R.layout.chip_choice, chipDays, false);
            chip.setText(day);
            chip.setCheckable(false);
            chipDays.addView(chip);
        }

        view.findViewById(R.id.btnBook).setOnClickListener(v ->
                main.push(BookAppointmentFragment.newInstance(doctor.getId(), null)));
        return view;
    }
}
