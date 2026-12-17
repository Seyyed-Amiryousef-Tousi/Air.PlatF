package com.airplat.app;

import android.app.Application;

import com.airplat.app.utilities.ThemeManager;

/**
 * Application entry point. Applies the saved theme preference before any
 * Activity is created, so the correct Light / Dark / System appearance is
 * used from the very first frame. No analytics, no network calls, no
 * third-party SDK initialization — everything here is local only.
 */
public class AirPlatApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
    }
}
