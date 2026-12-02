package com.classwork.smarthospitalappointment.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.model.Appointment;
import com.classwork.smarthospitalappointment.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.VH> {

    public enum Mode { PATIENT, DOCTOR, ADMIN }

    public static final int RESCHEDULE = 1;
    public static final int CANCEL = 2;
    public static final int ACCEPT = 3;
    public static final int REJECT = 4;
    public static final int COMPLETE = 5;
    public static final int BOOK_AGAIN = 6;
    public static final int CARD_CLICK = 7;
    public static final int RATE = 8;

    public interface Listener {
        void onAction(Appointment appointment, int action);
    }

    private final Mode mode;
    private final Listener listener;
    private final List<Appointment> items = new ArrayList<>();

    public AppointmentAdapter(Mode mode, Listener listener) {
        this.mode = mode;
        this.listener = listener;
    }

    public void setData(List<Appointment> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Appointment a = items.get(position);
        Context ctx = h.itemView.getContext();

        if (mode == Mode.DOCTOR) {
            h.tvTitle.setText(a.getPatientName());
        } else if (mode == Mode.ADMIN) {
            h.tvTitle.setText(a.getPatientName() + " → " + a.getDoctorName());
        } else {
            h.tvTitle.setText(a.getDoctorName());
        }
        h.tvSubtitle.setText(a.getSpecialty());
        h.tvDetail.setText(Utils.pretty(a.getDate()) + " · " + a.getTime() + " · "
                + ctx.getString(R.string.token_number, a.getToken()));

        StringBuilder meta = new StringBuilder();
        if (a.getReason() != null && !a.getReason().trim().isEmpty()) {
            meta.append(ctx.getString(R.string.reason_prefix, a.getReason().trim()));
        }
        if (a.getDoctorNotes() != null && !a.getDoctorNotes().trim().isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(ctx.getString(R.string.notes_available));
        }
        if (a.getRating() > 0) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(ctx.getString(R.string.rated_value, a.getRating()));
        }
        if (meta.length() > 0) {
            h.tvMeta.setVisibility(View.VISIBLE);
            h.tvMeta.setText(meta.toString());
        } else {
            h.tvMeta.setVisibility(View.GONE);
        }

        bindStatus(h.tvStatus, a.getStatus(), ctx);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onAction(a, CARD_CLICK);
        });

        String s = a.getStatus();
        boolean open = Appointment.PENDING.equals(s) || Appointment.CONFIRMED.equals(s);
        h.btnA.setVisibility(View.GONE);
        h.btnB.setVisibility(View.GONE);

        if (mode == Mode.PATIENT && open) {
            setup(h.btnA, R.string.reschedule, RESCHEDULE, a);
            setup(h.btnB, R.string.cancel, CANCEL, a);
        } else if (mode == Mode.PATIENT && Appointment.COMPLETED.equals(s)) {
            setup(h.btnA, R.string.book_again, BOOK_AGAIN, a);
            if (a.getRating() == 0) {
                setup(h.btnB, R.string.rate_doctor, RATE, a);
            }
        } else if (mode == Mode.PATIENT) {
            setup(h.btnA, R.string.book_again, BOOK_AGAIN, a);
        } else if (mode == Mode.DOCTOR && Appointment.PENDING.equals(s)) {
            setup(h.btnA, R.string.accept, ACCEPT, a);
            setup(h.btnB, R.string.reject, REJECT, a);
        } else if (mode == Mode.DOCTOR && Appointment.CONFIRMED.equals(s)) {
            setup(h.btnA, R.string.mark_completed, COMPLETE, a);
        } else if (mode == Mode.ADMIN && Appointment.PENDING.equals(s)) {
            setup(h.btnA, R.string.accept, ACCEPT, a);
            setup(h.btnB, R.string.cancel, CANCEL, a);
        } else if (mode == Mode.ADMIN && Appointment.CONFIRMED.equals(s)) {
            setup(h.btnA, R.string.mark_completed, COMPLETE, a);
            setup(h.btnB, R.string.cancel, CANCEL, a);
        }
        boolean hasActions = h.btnA.getVisibility() == View.VISIBLE;
        h.actions.setVisibility(hasActions ? View.VISIBLE : View.GONE);
    }

    private void setup(Button b, int textRes, int action, Appointment a) {
        b.setText(textRes);
        b.setVisibility(View.VISIBLE);
        b.setOnClickListener(v -> {
            if (listener != null) listener.onAction(a, action);
        });
    }

    private void bindStatus(TextView tv, String status, Context ctx) {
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
        tv.setTextColor(ContextCompat.getColor(ctx, color));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvSubtitle, tvStatus, tvDetail, tvMeta;
        final View actions;
        final Button btnA, btnB;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDetail = itemView.findViewById(R.id.tvDetail);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            actions = itemView.findViewById(R.id.actions);
            btnA = itemView.findViewById(R.id.btnA);
            btnB = itemView.findViewById(R.id.btnB);
        }
    }
}
