package com.classwork.smarthospitalappointment.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.view.LoginActivity;

/** Holds and persists the logged-in user across app restarts. */
public final class Session {

    private static final String PREFS_NAME = "smart_hospital_prefs";
    private static final String KEY_USER_ID = "logged_in_user_id";

    private Session() { }

    public static User currentUser;

    public static void login(Context context, User user) {
        currentUser = user;
        if (context != null && user != null) {
            prefs(context).edit().putString(KEY_USER_ID, user.getId()).apply();
        }
    }

    public static void restore(Context context) {
        if (context == null || currentUser != null) return;
        String userId = prefs(context).getString(KEY_USER_ID, null);
        if (userId != null) {
            currentUser = AppRepository.get().getUserById(userId);
        }
    }

    public static void logout(Activity activity) {
        currentUser = null;
        prefs(activity).edit().remove(KEY_USER_ID).apply();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
