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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class DoctorsFragment extends Fragment {

    private TextInputEditText etSearch;
    private ChipGroup chipGroup;
    private Chip chipAvailableToday, chipSort;
    private TextView tvEmpty, tvCount;
    private DoctorAdapter adapter;
    private int sortMode = DoctorAdapter.SORT_RATING;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_doctors, container, false);
        MainActivity main = (MainActivity) requireActivity();

        etSearch = view.findViewById(R.id.etSearch);
        chipGroup = view.findViewById(R.id.chipGroup);
        chipAvailableToday = view.findViewById(R.id.chipAvailableToday);
        chipSort = view.findViewById(R.id.chipSort);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        tvCount = view.findViewById(R.id.tvCount);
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
        chipAvailableToday.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilter());
        chipSort.setOnClickListener(v -> showSortDialog());

        updateSortLabel();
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

    private void showSortDialog() {
        String[] options = {
                getString(R.string.sort_option_rating),
                getString(R.string.sort_option_fee),
                getString(R.string.sort_option_experience),
                getString(R.string.sort_option_name)
        };
        int[] modes = {
                DoctorAdapter.SORT_RATING,
                DoctorAdapter.SORT_FEE,
                DoctorAdapter.SORT_EXPERIENCE,
                DoctorAdapter.SORT_NAME
        };
        int checkedItem = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i] == sortMode) {
                checkedItem = i;
                break;
            }
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.sort_by_title)
                .setSingleChoiceItems(options, checkedItem, (dialog, which) -> {
                    sortMode = modes[which];
                    updateSortLabel();
                    applyFilter();
                    dialog.dismiss();
                })
                .show();
    }

    private void updateSortLabel() {
        int labelRes;
        if (sortMode == DoctorAdapter.SORT_FEE) labelRes = R.string.sort_lowest_fee;
        else if (sortMode == DoctorAdapter.SORT_EXPERIENCE) labelRes = R.string.sort_most_experienced;
        else if (sortMode == DoctorAdapter.SORT_NAME) labelRes = R.string.sort_name;
        else labelRes = R.string.sort_top_rated;
        chipSort.setText(labelRes);
    }

    private void applyFilter() {
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString();

        String department = null;
        Chip chip = chipGroup.findViewById(chipGroup.getCheckedChipId());
        if (chip != null && chip.getTag() != null && !chip.getTag().toString().isEmpty()) {
            department = chip.getTag().toString();
        }

        adapter.filter(query, department, chipAvailableToday.isChecked(), sortMode);
        int count = adapter.getItemCount();
        tvCount.setText(count == 1
                ? getString(R.string.doctors_count_one)
                : getString(R.string.doctors_count_many, count));
        tvEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }
}
