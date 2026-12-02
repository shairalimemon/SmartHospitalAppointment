package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.AppointmentAdapter;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AppointmentsFragment extends Fragment {

    private AppointmentAdapter adapter;
    private View emptyBox;
    private Button btnFindDoctor, btnUpcoming, btnPast, btnCancelled;
    private TextInputEditText etSearch;
    private String group = AppRepository.GROUP_UPCOMING;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_appointments, container, false);
        MainActivity main = (MainActivity) requireActivity();

        emptyBox = view.findViewById(R.id.emptyBox);
        btnFindDoctor = view.findViewById(R.id.btnFindDoctor);
        btnUpcoming = view.findViewById(R.id.btnUpcoming);
        btnPast = view.findViewById(R.id.btnPast);
        btnCancelled = view.findViewById(R.id.btnCancelled);
        etSearch = view.findViewById(R.id.etSearch);
        RecyclerView rv = view.findViewById(R.id.rv);

        btnFindDoctor.setOnClickListener(v -> main.openDoctors(null, null));

        adapter = new AppointmentAdapter(AppointmentAdapter.Mode.PATIENT, (appointment, action) -> {
            if (action == AppointmentAdapter.RESCHEDULE) {
                main.push(BookAppointmentFragment.newInstance(
                        appointment.getDoctorId(), appointment.getId()));
            } else if (action == AppointmentAdapter.CANCEL) {
                confirmCancel(appointment);
            } else if (action == AppointmentAdapter.BOOK_AGAIN) {
                bookAgain(main, appointment);
            } else if (action == AppointmentAdapter.RATE) {
                showRateDialog(appointment);
            } else if (action == AppointmentAdapter.CARD_CLICK) {
                showDetailsDialog(main, appointment);
            }
        });
        rv.setAdapter(adapter);

        MaterialButtonToggleGroup toggle = view.findViewById(R.id.statusToggle);
        toggle.addOnButtonCheckedListener((g, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnPast) group = AppRepository.GROUP_PAST;
            else if (checkedId == R.id.btnCancelled) group = AppRepository.GROUP_CANCELLED;
            else group = AppRepository.GROUP_UPCOMING;
            load();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { load(); }
        });

        load();
        return view;
    }

    private void bookAgain(MainActivity main, Appointment appointment) {
        if (AppRepository.get().getDoctor(appointment.getDoctorId()) != null) {
            main.push(BookAppointmentFragment.newInstance(appointment.getDoctorId(), null));
        } else {
            main.openDoctors(null, null);
        }
    }

    private void load() {
        AppRepository repo = AppRepository.get();
        String uid = Session.currentUser.getId();

        int upcomingCount = repo.getAppointmentsForPatient(uid, AppRepository.GROUP_UPCOMING).size();
        int pastCount = repo.getAppointmentsForPatient(uid, AppRepository.GROUP_PAST).size();
        int cancelledCount = repo.getAppointmentsForPatient(uid, AppRepository.GROUP_CANCELLED).size();

        btnUpcoming.setText(getString(R.string.filter_count, getString(R.string.tab_upcoming), upcomingCount));
        btnPast.setText(getString(R.string.filter_count, getString(R.string.tab_past), pastCount));
        btnCancelled.setText(getString(R.string.filter_count, getString(R.string.tab_cancelled), cancelledCount));

        List<Appointment> list = repo.getAppointmentsForPatient(uid, group);
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (!query.isEmpty()) {
            List<Appointment> filtered = new ArrayList<>();
            for (Appointment a : list) {
                if (a.getDoctorName().toLowerCase(Locale.ROOT).contains(query)
                        || a.getSpecialty().toLowerCase(Locale.ROOT).contains(query)
                        || String.valueOf(a.getToken()).contains(query)) {
                    filtered.add(a);
                }
            }
            list = filtered;
        }

        adapter.setData(list);
        boolean isEmpty = adapter.getItemCount() == 0;
        emptyBox.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        btnFindDoctor.setVisibility(isEmpty && query.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmCancel(Appointment appointment) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_appointment_title)
                .setMessage(R.string.cancel_appointment_confirm)
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    AppRepository.get().setStatus(appointment, Appointment.CANCELLED);
                    Toast.makeText(requireContext(), R.string.appointment_cancelled,
                            Toast.LENGTH_SHORT).show();
                    load();
                })
                .show();
    }

    private void showRateDialog(Appointment appointment) {
        View view = getLayoutInflater().inflate(R.layout.dialog_rate_doctor, null);
        ((TextView) view.findViewById(R.id.tvDoctorName)).setText(appointment.getDoctorName());
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        TextInputEditText etReview = view.findViewById(R.id.etReview);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.rate_doctor_title)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.submit_rating, (d, w) -> {
                    int stars = Math.max(1, Math.round(ratingBar.getRating()));
                    String comment = etReview.getText() == null ? "" : etReview.getText().toString().trim();
                    AppRepository.get().rateAppointment(appointment, stars, comment);
                    Toast.makeText(requireContext(), R.string.rating_submitted, Toast.LENGTH_SHORT).show();
                    load();
                })
                .show();
    }

    private void showDetailsDialog(MainActivity main, Appointment a) {
        View view = getLayoutInflater().inflate(R.layout.dialog_appointment_details, null);
        Doctor doctor = AppRepository.get().getDoctor(a.getDoctorId());

        ((TextView) view.findViewById(R.id.tvPassToken)).setText(
                getString(R.string.token_pass_number, a.getToken()));
        bindPassStatus(view.findViewById(R.id.tvPassStatus), a.getStatus());

        Utils.bindAvatar(view.findViewById(R.id.ivPhoto), view.findViewById(R.id.tvInitials),
                doctor != null ? doctor.getPhotoUri() : null, a.getDoctorName());
        ((TextView) view.findViewById(R.id.tvDoctorName)).setText(a.getDoctorName());
        String feeSuffix = doctor != null
                ? " · " + getString(R.string.fee_value, doctor.getFee())
                : "";
        ((TextView) view.findViewById(R.id.tvSpecialty)).setText(a.getSpecialty() + feeSuffix);
        ((TextView) view.findViewById(R.id.tvSchedule)).setText(
                Utils.pretty(a.getDate()) + " · " + a.getTime());

        if (a.getReason() != null && !a.getReason().trim().isEmpty()) {
            view.findViewById(R.id.reasonSection).setVisibility(View.VISIBLE);
            ((TextView) view.findViewById(R.id.tvReason)).setText(a.getReason().trim());
        }
        if (a.getDoctorNotes() != null && !a.getDoctorNotes().trim().isEmpty()) {
            view.findViewById(R.id.notesCard).setVisibility(View.VISIBLE);
            ((TextView) view.findViewById(R.id.tvDoctorNotes)).setText(a.getDoctorNotes().trim());
        }
        if (a.getRating() > 0) {
            view.findViewById(R.id.ratingSection).setVisibility(View.VISIBLE);
            String ratingText = getString(R.string.rated_value, a.getRating());
            if (a.getReviewComment() != null && !a.getReviewComment().trim().isEmpty()) {
                ratingText += " — \"" + a.getReviewComment().trim() + "\"";
            }
            ((TextView) view.findViewById(R.id.tvRating)).setText(ratingText);
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.appointment_pass_title)
                .setView(view)
                .setNegativeButton(R.string.close, null);

        String s = a.getStatus();
        if (Appointment.PENDING.equals(s) || Appointment.CONFIRMED.equals(s)) {
            builder.setPositiveButton(R.string.reschedule, (d, w) ->
                    main.push(BookAppointmentFragment.newInstance(a.getDoctorId(), a.getId())));
        } else if (Appointment.COMPLETED.equals(s) && a.getRating() == 0) {
            builder.setPositiveButton(R.string.rate_doctor, (d, w) -> showRateDialog(a));
        } else {
            builder.setPositiveButton(R.string.book_again, (d, w) -> bookAgain(main, a));
        }
        builder.show();
    }

    private void bindPassStatus(TextView tv, String status) {
        int label, bg, color;
        switch (status) {
            case Appointment.CONFIRMED:
                label = R.string.status_confirmed; bg = R.drawable.bg_pill_ok; color = R.color.pill_ok_text;
                break;
            case Appointment.COMPLETED:
                label = R.string.status_completed; bg = R.drawable.bg_pill_done; color = R.color.pill_done_text;
                break;
            case Appointment.CANCELLED:
                label = R.string.status_cancelled; bg = R.drawable.bg_pill_bad; color = R.color.pill_bad_text;
                break;
            case Appointment.REJECTED:
                label = R.string.status_rejected; bg = R.drawable.bg_pill_bad; color = R.color.pill_bad_text;
                break;
            default:
                label = R.string.status_pending; bg = R.drawable.bg_pill_warn; color = R.color.pill_warn_text;
                break;
        }
        tv.setText(label);
        tv.setBackgroundResource(bg);
        tv.setTextColor(ContextCompat.getColor(requireContext(), color));
    }
}
