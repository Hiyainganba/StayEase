package com.hiyai.stayease;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class StayEaseApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
    }
}
