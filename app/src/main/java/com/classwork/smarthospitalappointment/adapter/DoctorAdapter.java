package com.classwork.smarthospitalappointment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.Doctor;
import com.classwork.smarthospitalappointment.utils.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.VH> {

    public static final int SORT_DEFAULT = 0;
    public static final int SORT_RATING = 1;
    public static final int SORT_FEE = 2;
    public static final int SORT_EXPERIENCE = 3;
    public static final int SORT_NAME = 4;

    public interface OnDoctorClick {
        void onClick(Doctor doctor);
    }

    public interface OnAdminAction {
        void onEdit(Doctor doctor);
        void onDelete(Doctor doctor);
    }

    private final List<Doctor> all = new ArrayList<>();
    private final List<Doctor> shown = new ArrayList<>();
    private final OnDoctorClick clickListener;
    private OnAdminAction adminListener;
    private String query = "";
    private String department = null; // null = all departments
    private boolean availableTodayOnly = false;
    private int sortMode = SORT_DEFAULT;

    public DoctorAdapter(OnDoctorClick clickListener) {
        this.clickListener = clickListener;
    }

    public void setAdminListener(OnAdminAction adminListener) {
        this.adminListener = adminListener;
    }

    public void setData(List<Doctor> doctors) {
        all.clear();
        all.addAll(doctors);
        refilter();
    }

    public void filter(String query, String department) {
        filter(query, department, false, SORT_DEFAULT);
    }

    public void filter(String query, String department, boolean availableTodayOnly, int sortMode) {
        this.query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        this.department = department;
        this.availableTodayOnly = availableTodayOnly;
        this.sortMode = sortMode;
        refilter();
    }

    private void refilter() {
        shown.clear();
        String today = Utils.todayShort();
        for (Doctor d : all) {
            boolean deptOk = department == null || d.getDepartment().equals(department);
            boolean todayOk = !availableTodayOnly || d.getAvailableDays().contains(today);
            boolean queryOk = query.isEmpty()
                    || d.getName().toLowerCase(Locale.ROOT).contains(query)
                    || d.getSpecialty().toLowerCase(Locale.ROOT).contains(query)
                    || d.getDepartment().toLowerCase(Locale.ROOT).contains(query);
            if (deptOk && todayOk && queryOk) shown.add(d);
        }

        if (sortMode == SORT_RATING) {
            Collections.sort(shown, (a, b) -> Double.compare(b.getRating(), a.getRating()));
        } else if (sortMode == SORT_FEE) {
            Collections.sort(shown, (a, b) -> Integer.compare(a.getFee(), b.getFee()));
        } else if (sortMode == SORT_EXPERIENCE) {
            Collections.sort(shown, (a, b) -> Integer.compare(b.getExperience(), a.getExperience()));
        } else if (sortMode == SORT_NAME) {
            Collections.sort(shown, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_doctor, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Doctor d = shown.get(position);
        Context ctx = h.itemView.getContext();
        Utils.bindAvatar(h.ivPhoto, h.tvInitials, d.getPhotoUri(), d.getName());
        h.tvName.setText(d.getName());
        h.tvSpecialty.setText(d.getSpecialty() + " · " + d.getDepartment());
        h.tvSchedule.setText(ctx.getString(R.string.years_short, d.getExperience())
                + " · " + Utils.formatDaysSummary(d.getAvailableDays()));
        h.tvFee.setText(ctx.getString(R.string.fee_value, d.getFee()));
        h.tvRating.setText(d.getRating() > 0
                ? "★ " + String.format(Locale.US, "%.1f", d.getRating())
                : ctx.getString(R.string.new_label));

        boolean availableToday = d.getAvailableDays().contains(Utils.todayShort());
        h.tvAvailability.setText(availableToday ? R.string.available_today : R.string.off_today);
        h.tvAvailability.setBackgroundResource(availableToday ? R.drawable.bg_pill_ok : R.drawable.bg_pill_done);
        h.tvAvailability.setTextColor(ContextCompat.getColor(ctx,
                availableToday ? R.color.pill_ok_text : R.color.pill_done_text));

        h.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onClick(d);
        });

        if (adminListener != null) {
            h.adminRow.setVisibility(View.VISIBLE);
            h.btnEdit.setOnClickListener(v -> adminListener.onEdit(d));
            h.btnDelete.setOnClickListener(v -> adminListener.onDelete(d));
        } else {
            h.adminRow.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvInitials, tvName, tvSpecialty, tvSchedule, tvFee, tvRating, tvAvailability;
        final ImageView ivPhoto;
        final View adminRow, btnEdit, btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvName = itemView.findViewById(R.id.tvName);
            tvSpecialty = itemView.findViewById(R.id.tvSpecialty);
            tvSchedule = itemView.findViewById(R.id.tvSchedule);
            tvFee = itemView.findViewById(R.id.tvFee);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvAvailability = itemView.findViewById(R.id.tvAvailability);
            adminRow = itemView.findViewById(R.id.adminRow);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
