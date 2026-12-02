package com.classwork.smarthospitalappointment;

import android.app.Application;

import com.classwork.smarthospitalappointment.repository.AppRepository;
import com.classwork.smarthospitalappointment.utils.Session;

public class SmartHospitalApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppRepository.init(this);
        Session.restore(this);
    }
}
