package com.classwork.smarthospitalappointment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.Doctor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.VH> {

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
        this.query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        this.department = department;
        refilter();
    }

    private void refilter() {
        shown.clear();
        for (Doctor d : all) {
            boolean deptOk = department == null || d.getDepartment().equals(department);
            boolean queryOk = query.isEmpty()
                    || d.getName().toLowerCase(Locale.ROOT).contains(query)
                    || d.getSpecialty().toLowerCase(Locale.ROOT).contains(query)
                    || d.getDepartment().toLowerCase(Locale.ROOT).contains(query);
            if (deptOk && queryOk) shown.add(d);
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
        h.tvInitials.setText(d.getInitials());
        h.tvName.setText(d.getName());
        h.tvSpecialty.setText(ctx.getString(R.string.experience_years, d.getExperience())
                + " · " + d.getSpecialty());
        h.tvFee.setText(ctx.getString(R.string.fee_value, d.getFee()));
        h.tvRating.setText(d.getRating() > 0
                ? String.format(Locale.US, "%.1f", d.getRating())
                : ctx.getString(R.string.new_label));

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
        final TextView tvInitials, tvName, tvSpecialty, tvFee, tvRating;
        final View adminRow, btnEdit, btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvName = itemView.findViewById(R.id.tvName);
            tvSpecialty = itemView.findViewById(R.id.tvSpecialty);
            tvFee = itemView.findViewById(R.id.tvFee);
            tvRating = itemView.findViewById(R.id.tvRating);
            adminRow = itemView.findViewById(R.id.adminRow);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
