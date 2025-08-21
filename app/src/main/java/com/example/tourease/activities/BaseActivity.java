package com.example.tourease.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tourease.activities.PinVerificationActivity;
import com.example.tourease.activities.SecurityActivity;

import com.example.tourease.utils.AppLockManager;

/**
 * Base Activity that handles app lock functionality
 * Extend this activity for automatic app lock management
 */
public abstract class BaseActivity extends AppCompatActivity {
    private static boolean isFirstLaunch = true;

    private AppLockManager lockManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lockManager = AppLockManager.getInstance();

        if (isFirstLaunch) {
            AppLockManager.getInstance().lockApp(); // force lock
            isFirstLaunch = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        lockManager.onAppResumed();

        // Check if we need to show lock screen
        // Skip for PinVerificationActivity and SecurityActivity
        if (!isPinVerificationActivity() && !isSecurityActivity()) {
            lockManager.checkAndShowLockScreen(this);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!isPinVerificationActivity()) {
            lockManager.onAppPaused();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Handle PIN verification result
        if (requestCode == AppLockManager.getPinVerificationRequestCode()) {
            lockManager.handlePinVerificationResult(requestCode, resultCode);
            if (resultCode != RESULT_OK) {
                // PIN verification failed, finish activity
                finish();
            }
        }
    }

    /**
     * Check if current activity is PinVerificationActivity
     */
    private boolean isPinVerificationActivity() {
        return this instanceof PinVerificationActivity;
    }

    /**
     * Check if current activity is SecurityActivity
     */
    private boolean isSecurityActivity() {
        return this instanceof SecurityActivity;
    }

    /**
     * Force lock the app (useful for logout, etc.)
     */
    protected void lockApp() {
        lockManager.lockApp();
    }

    /**
     * Check if app lock is enabled
     */
    protected boolean isAppLockEnabled() {
        return lockManager.isAppLockEnabled(this);
    }
}