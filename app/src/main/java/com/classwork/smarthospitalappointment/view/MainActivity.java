package com.classwork.smarthospitalappointment.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.classwork.smarthospitalappointment.R;
import com.classwork.smarthospitalappointment.utils.Session;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Patient dashboard: hosts the bottom navigation and all patient fragments. */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private String pendingDepartment;
    private String pendingQuery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // If Android killed the app in the background, the sample session is gone.
        // Skip restoring old fragments and go back to Login instead of crashing.
        super.onCreate(Session.currentUser == null ? null : savedInstanceState);

        if (Session.currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        bottomNav = findViewById(R.id.bottom_nav);

        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });

        // Hide the bottom bar on detail screens (doctor details, booking, notifications).
        getSupportFragmentManager().addOnBackStackChangedListener(() ->
                bottomNav.setVisibility(
                        getSupportFragmentManager().getBackStackEntryCount() > 0
                                ? View.GONE : View.VISIBLE));

        if (savedInstanceState == null) {
            showTab(R.id.nav_home);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else if (bottomNav.getSelectedItemId() != R.id.nav_home) {
                    selectTab(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void showTab(int itemId) {
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        Fragment fragment;
        if (itemId == R.id.nav_doctors) fragment = new DoctorsFragment();
        else if (itemId == R.id.nav_bookings) fragment = new AppointmentsFragment();
        else if (itemId == R.id.nav_profile) fragment = new ProfileFragment();
        else fragment = new HomeFragment();

        fm.beginTransaction().replace(R.id.container, fragment).commit();
    }

    private void selectTab(int itemId) {
        if (bottomNav.getSelectedItemId() == itemId) {
            showTab(itemId);
        } else {
            bottomNav.setSelectedItemId(itemId);
        }
    }

    /** Open a detail screen on top of the current tab. */
    public void push(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit();
    }

    public void openHome() {
        selectTab(R.id.nav_home);
    }

    public void openBookings() {
        selectTab(R.id.nav_bookings);
    }

    public void openProfile() {
        selectTab(R.id.nav_profile);
    }

    /** Open the Doctors tab with an optional department / search text already applied. */
    public void openDoctors(String department, String query) {
        pendingDepartment = department;
        pendingQuery = query;
        selectTab(R.id.nav_doctors);
    }

    public String consumePendingDepartment() {
        String d = pendingDepartment;
        pendingDepartment = null;
        return d;
    }

    public String consumePendingQuery() {
        String q = pendingQuery;
        pendingQuery = null;
        return q;
    }
}
