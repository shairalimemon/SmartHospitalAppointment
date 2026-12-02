package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.DoctorAdapter;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;
import com.classwork.smarthospitalappointment.utils.Utils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        MainActivity main = (MainActivity) requireActivity();
        User user = Session.currentUser;
        AppRepository repo = AppRepository.get();

        // Greeting
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        tvGreeting.setText(getString(R.string.hello_user, Utils.firstName(user.getName())));

        // Notifications
        view.findViewById(R.id.btnBell).setOnClickListener(v -> main.push(new NotificationsFragment()));

        // Search: opens the Doctors tab with the text applied
        TextInputEditText etSearch = view.findViewById(R.id.etSearch);
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String q = etSearch.getText() == null ? "" : etSearch.getText().toString();
                main.openDoctors(null, q);
                return true;
            }
            return false;
        });

        // Next appointment card
        TextView tvNextDoctor = view.findViewById(R.id.tvNextDoctor);
        TextView tvNextInfo = view.findViewById(R.id.tvNextInfo);
        Appointment next = repo.getNextAppointment(user.getId());
        if (next == null) {
            tvNextDoctor.setText(R.string.no_upcoming);
            tvNextInfo.setVisibility(View.GONE);
        } else {
            tvNextDoctor.setText(next.getDoctorName());
            tvNextInfo.setText(next.getSpecialty() + " · " + Utils.pretty(next.getDate())
                    + ", " + next.getTime());
        }
        view.findViewById(R.id.cardNext).setOnClickListener(v -> main.openBookings());

        // Department chips
        ChipGroup chipDepartments = view.findViewById(R.id.chipDepartments);
        for (String dept : AppRepository.DEPARTMENTS) {
            Chip chip = (Chip) inflater.inflate(R.layout.chip_choice, chipDepartments, false);
            chip.setText(dept);
            chip.setCheckable(false);
            chip.setOnClickListener(v -> main.openDoctors(dept, null));
            chipDepartments.addView(chip);
        }

        // Top doctors
        RecyclerView rv = view.findViewById(R.id.rvTopDoctors);
        DoctorAdapter adapter = new DoctorAdapter(doctor ->
                main.push(DoctorDetailsFragment.newInstance(doctor.getId())));
        adapter.setData(repo.getTopDoctors(3));
        rv.setAdapter(adapter);

        view.findViewById(R.id.tvSeeAll).setOnClickListener(v -> main.openDoctors(null, null));
        return view;
    }
}
