package com.classwork.smarthospitalappointment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.VH> {

    private final List<User> all = new ArrayList<>();
    private final List<User> shown = new ArrayList<>();
    private String query = "";

    public void setData(List<User> patients) {
        all.clear();
        all.addAll(patients);
        refilter();
    }

    public void filter(String query) {
        this.query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        refilter();
    }

    private void refilter() {
        shown.clear();
        for (User u : all) {
            if (query.isEmpty()
                    || u.getName().toLowerCase(Locale.ROOT).contains(query)
                    || u.getEmail().toLowerCase(Locale.ROOT).contains(query)) {
                shown.add(u);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_patient, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        User u = shown.get(position);
        Context ctx = h.itemView.getContext();
        Utils.bindAvatar(h.ivPhoto, h.tvInitials, u.getPhotoUri(), u.getName());
        h.tvName.setText(u.getName());
        h.tvEmail.setText(u.getEmail());

        StringBuilder meta = new StringBuilder();
        if (u.getPhone() != null && !u.getPhone().trim().isEmpty()) {
            meta.append(u.getPhone().trim());
        }
        if (u.getGender() != null && !u.getGender().trim().isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(u.getGender().trim());
        }
        if (u.getAge() != null && !u.getAge().trim().isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(ctx.getString(R.string.age_years, u.getAge().trim()));
        }
        if (u.getBloodGroup() != null && !u.getBloodGroup().trim().isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(u.getBloodGroup().trim());
        }
        if (meta.length() > 0) {
            h.tvPhone.setVisibility(View.VISIBLE);
            h.tvPhone.setText(meta.toString());
        } else {
            h.tvPhone.setVisibility(View.GONE);
        }

        int bookings = AppRepository.get().countAppointmentsForPatient(u.getId());
        if (bookings == 0) {
            h.tvBookings.setText(R.string.no_bookings_yet);
            h.tvBookings.setBackgroundResource(R.drawable.bg_pill_done);
            h.tvBookings.setTextColor(ContextCompat.getColor(ctx, R.color.pill_done_text));
        } else {
            h.tvBookings.setText(bookings == 1
                    ? ctx.getString(R.string.bookings_count_one)
                    : ctx.getString(R.string.bookings_count_many, bookings));
            h.tvBookings.setBackgroundResource(R.drawable.bg_pill_ok);
            h.tvBookings.setTextColor(ContextCompat.getColor(ctx, R.color.pill_ok_text));
        }
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final android.widget.ImageView ivPhoto;
        final TextView tvInitials, tvName, tvEmail, tvPhone, tvBookings;

        VH(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvBookings = itemView.findViewById(R.id.tvBookings);
        }
    }
}
