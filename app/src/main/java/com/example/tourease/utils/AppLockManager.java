package com.example.tourease.utils;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.tourease.activities.PinVerificationActivity;
import com.example.tourease.activities.SecurityActivity;

public class AppLockManager {

    private static final String PREFS_NAME = "SecurityPrefs";
    private static final int PIN_VERIFICATION_REQUEST = 1001;

    private static AppLockManager instance;
    private boolean isAppUnlocked = false;
    private long lastPauseTime = 0;
    private static final long LOCK_TIMEOUT = 30000; // 30 seconds

    private AppLockManager() {}

    public static synchronized AppLockManager getInstance() {
        if (instance == null) {
            instance = new AppLockManager();
        }
        return instance;
    }

    /**
     * Check if app lock is enabled and any security method is active
     */
    public boolean isAppLockEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return SecurityActivity.isAppLockEnabled(prefs);
    }

    /**
     * Check if app should be locked (considering timeout)
     */
    public boolean shouldLockApp(Context context) {
        if (!isAppLockEnabled(context)) {
            return false;
        }

        if (!isAppUnlocked) {
            return true; // ✅ Always lock if not yet unlocked
        }

        // ✅ Check if timeout passed
        long currentTime = System.currentTimeMillis();
        if (lastPauseTime > 0 && (currentTime - lastPauseTime) > LOCK_TIMEOUT) {
            isAppUnlocked = false;
            return true;
        }

        return false;
    }


    /**
     * Show PIN verification if needed
     */
    public boolean checkAndShowLockScreen(Activity activity) {
        if (shouldLockApp(activity)) {
            showPinVerification(activity);
            return true;
        }
        return false;
    }

    /**
     * Show PIN verification activity
     */
    private void showPinVerification(Activity activity) {
        Intent intent = new Intent(activity, PinVerificationActivity.class);
        activity.startActivityForResult(intent, PIN_VERIFICATION_REQUEST);
    }

    /**
     * Handle PIN verification result
     */
    public void handlePinVerificationResult(int requestCode, int resultCode) {
        if (requestCode == PIN_VERIFICATION_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                unlockApp();
            }
        }
    }

    /**
     * Mark app as unlocked
     */
    public void unlockApp() {
        isAppUnlocked = true;
        lastPauseTime = 0;
    }

    /**
     * Mark app as locked
     */
    public void lockApp() {
        isAppUnlocked = false;
    }

    /**
     * Call this when app goes to background
     */
    public void onAppPaused() {
        lastPauseTime = System.currentTimeMillis();
    }

    /**
     * Call this when app comes to foreground
     */
    public void onAppResumed() {
        // Check if app should be locked due to timeout
        if (lastPauseTime > 0) {
            long currentTime = System.currentTimeMillis();
            if ((currentTime - lastPauseTime) > LOCK_TIMEOUT) {
                lockApp();
            }
        }
    }

    /**
     * Get the PIN verification request code
     */
    public static int getPinVerificationRequestCode() {
        return PIN_VERIFICATION_REQUEST;
    }

    /**
     * Reset app lock state (useful for testing or after settings change)
     */
    public void resetLockState() {
        isAppUnlocked = false;
        lastPauseTime = 0;
    }
}