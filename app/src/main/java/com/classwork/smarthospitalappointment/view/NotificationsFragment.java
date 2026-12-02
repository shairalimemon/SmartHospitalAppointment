package com.classwork.smarthospitalappointment.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.adapter.NotificationAdapter;
import com.classwork.smarthospitalappointment.model.AppNotification;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;

import java.util.List;

public class NotificationsFragment extends Fragment {

    private NotificationAdapter adapter;
    private View tvEmpty;
    private Button btnClearAll;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        tvEmpty = view.findViewById(R.id.tvEmpty);
        btnClearAll = view.findViewById(R.id.btnClearAll);
        RecyclerView rv = view.findViewById(R.id.rv);

        List<AppNotification> list = AppRepository.get().getNotifications(Session.currentUser.getId());
        adapter = new NotificationAdapter(list);
        rv.setAdapter(adapter);
        updateEmptyState(list.isEmpty());

        btnClearAll.setOnClickListener(v -> {
            AppRepository.get().clearNotifications(Session.currentUser.getId());
            List<AppNotification> empty = AppRepository.get().getNotifications(Session.currentUser.getId());
            adapter.setData(empty);
            updateEmptyState(true);
            Toast.makeText(requireContext(), R.string.notifications_cleared, Toast.LENGTH_SHORT).show();
        });
        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (Session.currentUser != null) {
            AppRepository.get().markAllNotificationsRead(Session.currentUser.getId());
        }
    }

    private void updateEmptyState(boolean empty) {
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        btnClearAll.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
