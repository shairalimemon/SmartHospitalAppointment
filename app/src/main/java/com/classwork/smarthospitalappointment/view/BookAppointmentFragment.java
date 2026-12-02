package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class BookAppointmentFragment extends Fragment {

    private static final String ARG_DOCTOR_ID = "doctorId";
    private static final String ARG_APPOINTMENT_ID = "appointmentId";

    private Doctor doctor;
    private Appointment reschedule; // null = new booking
    private ChipGroup chipDates, chipSlots;
    private LayoutInflater inflater;

    public static BookAppointmentFragment newInstance(String doctorId, @Nullable String appointmentId) {
        BookAppointmentFragment f = new BookAppointmentFragment();
        Bundle b = new Bundle();
        b.putString(ARG_DOCTOR_ID, doctorId);
        b.putString(ARG_APPOINTMENT_ID, appointmentId);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        this.inflater = inflater;
        View view = inflater.inflate(R.layout.fragment_book_appointment, container, false);
        AppRepository repo = AppRepository.get();

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        doctor = repo.getDoctor(requireArguments().getString(ARG_DOCTOR_ID));
        String appointmentId = requireArguments().getString(ARG_APPOINTMENT_ID);
        reschedule = appointmentId == null ? null : repo.getAppointment(appointmentId);

        if (doctor == null) {
            view.post(() -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
            return view;
        }

        if (reschedule != null) {
            ((TextView) view.findViewById(R.id.tvTitle)).setText(R.string.reschedule_title);
        }
        ((TextView) view.findViewById(R.id.tvInitials)).setText(doctor.getInitials());
        ((TextView) view.findViewById(R.id.tvName)).setText(doctor.getName());
        ((TextView) view.findViewById(R.id.tvSpecialty)).setText(
                doctor.getSpecialty() + " · " + getString(R.string.fee_value, doctor.getFee()));

        chipDates = view.findViewById(R.id.chipDates);
        chipSlots = view.findViewById(R.id.chipSlots);

        buildDates();
        chipDates.setOnCheckedStateChangeListener((group, ids) -> renderSlots());
        renderSlots();

        view.findViewById(R.id.btnConfirm).setOnClickListener(v -> confirm());
        return view;
    }

    /** Next 7 days. Days the doctor does not work are disabled. */
    private void buildDates() {
        boolean selected = false;
        for (int i = 0; i < 7; i++) {
            String dayName = Utils.dayName(i);
            Chip chip = (Chip) inflater.inflate(R.layout.chip_choice, chipDates, false);
            chip.setId(View.generateViewId());
            chip.setText(dayName + " " + Utils.dayNumber(i));
            chip.setTag(Utils.dateKey(i));
            boolean available = doctor.getAvailableDays().contains(dayName);
            chip.setEnabled(available);
            chipDates.addView(chip);
            if (available && !selected) {
                chip.setChecked(true);
                selected = true;
            }
        }
    }

    /** Time slots for the selected date. Booked slots are disabled. */
    private void renderSlots() {
        chipSlots.removeAllViews();
        String date = selectedDate();
        if (date == null) return;

        String excludeId = reschedule == null ? null : reschedule.getId();
        for (String slot : AppRepository.SLOTS) {
            Chip chip = (Chip) inflater.inflate(R.layout.chip_choice, chipSlots, false);
            chip.setId(View.generateViewId());
            chip.setText(slot);
            chip.setTag(slot);
            boolean unavailable = Utils.isPast(date, slot)
                    || AppRepository.get().isSlotBooked(doctor.getId(), date, slot, excludeId);
            chip.setEnabled(!unavailable);
            chipSlots.addView(chip);
        }
    }

    private String selectedDate() {
        Chip chip = chipDates.findViewById(chipDates.getCheckedChipId());
        return chip == null ? null : (String) chip.getTag();
    }

    private String selectedSlot() {
        Chip chip = chipSlots.findViewById(chipSlots.getCheckedChipId());
        return chip == null ? null : (String) chip.getTag();
    }

    private void confirm() {
        String date = selectedDate();
        String time = selectedSlot();
        if (date == null || time == null) {
            Toast.makeText(requireContext(), R.string.select_slot_first, Toast.LENGTH_SHORT).show();
            return;
        }

        if (Utils.isPast(date, time)) {
            Toast.makeText(requireContext(), R.string.slot_past, Toast.LENGTH_LONG).show();
            renderSlots();
            return;
        }

        AppRepository repo = AppRepository.get();
        String excludeId = reschedule == null ? null : reschedule.getId();
        if (repo.isSlotBooked(doctor.getId(), date, time, excludeId)) {
            Toast.makeText(requireContext(), R.string.slot_taken, Toast.LENGTH_LONG).show();
            renderSlots();
            return;
        }

        // Firestore transaction (no double booking) goes here later.
        Appointment appointment;
        if (reschedule != null) {
            repo.reschedule(reschedule, date, time);
            appointment = reschedule;
        } else {
            appointment = repo.book(Session.currentUser, doctor, date, time);
        }

        MainActivity main = (MainActivity) requireActivity();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.booking_confirmed)
                .setMessage(getString(R.string.booking_confirmed_msg, doctor.getName(),
                        Utils.pretty(date), time, appointment.getToken()))
                .setCancelable(false)
                .setPositiveButton(R.string.view_appointments, (d, w) -> main.openBookings())
                .setNegativeButton(R.string.go_home, (d, w) -> main.openHome())
                .show();
    }
}
