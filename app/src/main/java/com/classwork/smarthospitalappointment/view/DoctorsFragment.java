package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.DoctorAdapter;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

public class DoctorsFragment extends Fragment {

    private TextInputEditText etSearch;
    private ChipGroup chipGroup;
    private TextView tvEmpty;
    private DoctorAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_doctors, container, false);
        MainActivity main = (MainActivity) requireActivity();

        etSearch = view.findViewById(R.id.etSearch);
        chipGroup = view.findViewById(R.id.chipGroup);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        RecyclerView rv = view.findViewById(R.id.rvDoctors);

        String startDepartment = main.consumePendingDepartment(); // null = All
        String startQuery = main.consumePendingQuery();

        // Chips: All + every department. The chip tag holds the department ("" = All).
        addChip(inflater, getString(R.string.all), "", startDepartment == null);
        for (String dept : AppRepository.DEPARTMENTS) {
            addChip(inflater, dept, dept, dept.equals(startDepartment));
        }

        adapter = new DoctorAdapter(doctor ->
                main.push(DoctorDetailsFragment.newInstance(doctor.getId())));
        adapter.setData(AppRepository.get().getDoctors());
        rv.setAdapter(adapter);

        if (startQuery != null) etSearch.setText(startQuery);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> applyFilter());

        applyFilter();
        return view;
    }

    private void addChip(LayoutInflater inflater, String label, String tag, boolean checked) {
        Chip chip = (Chip) inflater.inflate(R.layout.chip_choice, chipGroup, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(tag);
        chipGroup.addView(chip);
        if (checked) chip.setChecked(true);
    }

    private void applyFilter() {
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString();

        String department = null;
        Chip chip = chipGroup.findViewById(chipGroup.getCheckedChipId());
        if (chip != null && chip.getTag() != null && !chip.getTag().toString().isEmpty()) {
            department = chip.getTag().toString();
        }

        adapter.filter(query, department);
        tvEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
