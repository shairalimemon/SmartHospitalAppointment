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
import com.google.android.material.textfield.TextInputEditText;

public class BookAppointmentFragment extends Fragment {

    private static final String ARG_DOCTOR_ID = "doctorId";
    private static final String ARG_APPOINTMENT_ID = "appointmentId";

    private Doctor doctor;
    private Appointment reschedule; // null = new booking
    private ChipGroup chipDates, chipSlots;
    private TextView tvSlotsEmpty, tvSelectedSummary;
    private TextInputEditText etReason;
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
        Utils.bindAvatar(view.findViewById(R.id.ivPhoto), view.findViewById(R.id.tvInitials),
                doctor.getPhotoUri(), doctor.getName());
        ((TextView) view.findViewById(R.id.tvName)).setText(doctor.getName());
        ((TextView) view.findViewById(R.id.tvSpecialty)).setText(
                doctor.getSpecialty() + " · " + getString(R.string.fee_value, doctor.getFee()));

        chipDates = view.findViewById(R.id.chipDates);
        chipSlots = view.findViewById(R.id.chipSlots);
        tvSlotsEmpty = view.findViewById(R.id.tvSlotsEmpty);
        tvSelectedSummary = view.findViewById(R.id.tvSelectedSummary);
        etReason = view.findViewById(R.id.etReason);

        if (reschedule != null && reschedule.getReason() != null) {
            etReason.setText(reschedule.getReason());
        }

        buildDates();
        chipDates.setOnCheckedStateChangeListener((group, ids) -> renderSlots());
        chipSlots.setOnCheckedStateChangeListener((group, ids) -> updateSelectedSummary());
        renderSlots();

        view.findViewById(R.id.btnConfirm).setOnClickListener(v -> confirm());
        return view;
    }

    private boolean hasOpenSlot(String dateKey) {
        String excludeId = reschedule == null ? null : reschedule.getId();
        for (String slot : AppRepository.SLOTS) {
            if (!Utils.isPast(dateKey, slot)
                    && !AppRepository.get().isSlotBooked(doctor.getId(), dateKey, slot, excludeId)) {
                return true;
            }
        }
        return false;
    }

    /** Next 7 days. Days the doctor does not work are disabled. */
    private void buildDates() {
        Chip firstAvailableChip = null;
        Chip firstOpenChip = null;
        for (int i = 0; i < 7; i++) {
            String dayName = Utils.dayName(i);
            String dateKey = Utils.dateKey(i);
            Chip chip = (Chip) inflater.inflate(R.layout.chip_choice, chipDates, false);
            chip.setId(View.generateViewId());
            chip.setText(dayName + " " + Utils.dayNumber(i));
            chip.setTag(dateKey);
            boolean available = doctor.getAvailableDays().contains(dayName);
            chip.setEnabled(available);
            chipDates.addView(chip);
            if (available) {
                if (firstAvailableChip == null) firstAvailableChip = chip;
                if (firstOpenChip == null && hasOpenSlot(dateKey)) firstOpenChip = chip;
            }
        }
        if (firstOpenChip != null) firstOpenChip.setChecked(true);
        else if (firstAvailableChip != null) firstAvailableChip.setChecked(true);
    }

    /** Time slots for the selected date. Booked slots are disabled. */
    private void renderSlots() {
        chipSlots.removeAllViews();
        String date = selectedDate();
        if (date == null) {
            tvSlotsEmpty.setText(R.string.no_working_days_week);
            tvSlotsEmpty.setVisibility(View.VISIBLE);
            updateSelectedSummary();
            return;
        }

        String excludeId = reschedule == null ? null : reschedule.getId();
        int openCount = 0;
        for (String slot : AppRepository.SLOTS) {
            Chip chip = (Chip) inflater.inflate(R.layout.chip_choice, chipSlots, false);
            chip.setId(View.generateViewId());
            chip.setText(slot);
            chip.setTag(slot);
            boolean unavailable = Utils.isPast(date, slot)
                    || AppRepository.get().isSlotBooked(doctor.getId(), date, slot, excludeId);
            chip.setEnabled(!unavailable);
            if (!unavailable) openCount++;
            chipSlots.addView(chip);
        }
        if (openCount == 0) {
            tvSlotsEmpty.setText(R.string.no_slots_for_date);
            tvSlotsEmpty.setVisibility(View.VISIBLE);
        } else {
            tvSlotsEmpty.setVisibility(View.GONE);
        }
        updateSelectedSummary();
    }

    private void updateSelectedSummary() {
        String date = selectedDate();
        String time = selectedSlot();
        if (date != null && time != null) {
            tvSelectedSummary.setText(getString(R.string.selected_slot_summary,
                    Utils.pretty(date), time, getString(R.string.fee_value, doctor.getFee())));
            tvSelectedSummary.setVisibility(View.VISIBLE);
        } else {
            tvSelectedSummary.setVisibility(View.GONE);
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

        String reason = etReason.getText() == null ? "" : etReason.getText().toString().trim();
        Appointment appointment;
        if (reschedule != null) {
            repo.reschedule(reschedule, date, time, reason);
            appointment = reschedule;
        } else {
            appointment = repo.book(Session.currentUser, doctor, date, time, reason);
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
