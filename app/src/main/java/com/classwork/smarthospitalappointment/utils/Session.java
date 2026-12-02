package com.classwork.smarthospitalappointment.utils;

import android.app.Activity;
import android.content.Intent;

import com.classwork.smarthospitalappointment.model.User;
import com.classwork.smarthospitalappointment.view.LoginActivity;

/** Holds the logged-in user. Firebase Auth will replace this later. */
public final class Session {

    private Session() { }

    public static User currentUser;

    public static void logout(Activity activity) {
        currentUser = null;
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
