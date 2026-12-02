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
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.AppointmentAdapter;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AppointmentsFragment extends Fragment {

    private AppointmentAdapter adapter;
    private TextView tvEmpty;
    private String group = AppRepository.GROUP_UPCOMING;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_appointments, container, false);
        MainActivity main = (MainActivity) requireActivity();

        tvEmpty = view.findViewById(R.id.tvEmpty);
        RecyclerView rv = view.findViewById(R.id.rv);

        adapter = new AppointmentAdapter(AppointmentAdapter.Mode.PATIENT, (appointment, action) -> {
            if (action == AppointmentAdapter.RESCHEDULE) {
                main.push(BookAppointmentFragment.newInstance(
                        appointment.getDoctorId(), appointment.getId()));
            } else if (action == AppointmentAdapter.CANCEL) {
                confirmCancel(appointment);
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

        load();
        return view;
    }

    private void load() {
        adapter.setData(AppRepository.get()
                .getAppointmentsForPatient(Session.currentUser.getId(), group));
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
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
}
