package com.example.sdg;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class AquaWiseApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        try {
            FirebaseApp.initializeApp(this);
        } catch (Exception e) {
            // Handled gracefully for offline fallback
        }
    }
}
