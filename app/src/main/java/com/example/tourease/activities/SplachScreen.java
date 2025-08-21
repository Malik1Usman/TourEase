package com.example.tourease.activities;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.tourease.R;
import com.example.tourease.utils.AppLockManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplachScreen extends Activity {
    private static final int SPLASH_DURATION = 1500; // 1.5 seconds

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.primary)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        setContentView(R.layout.activity_splach_screen);

        // Always lock app on cold start
        AppLockManager.getInstance().lockApp();

        new Handler().postDelayed(() -> {
            // If lock is required, show PinVerificationActivity
            if (AppLockManager.getInstance().checkAndShowLockScreen(this)) {
                // Do nothing — PIN screen will handle redirection
                return;
            }

            // No lock needed → continue to appropriate screen
            goToNextScreen();
        }, SPLASH_DURATION);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == AppLockManager.getPinVerificationRequestCode()) {
            if (resultCode == RESULT_OK) {
                goToNextScreen();
            } else {
                // PIN failed or cancelled
                finish(); // close app or return to splash
            }
        }
    }

    private void goToNextScreen() {
        SharedPreferences prefs = getSharedPreferences("my_pref", MODE_PRIVATE);
        boolean isFirstTime = prefs.getBoolean("isFirstTime", true);

        if (isFirstTime) {
            // Mark as not first time anymore
            prefs.edit().putBoolean("isFirstTime", false).apply();
            startActivity(new Intent(SplachScreen.this, IntroActivity.class));
        } else {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                // Already logged in
                startActivity(new Intent(SplachScreen.this, MainActivity.class));
            } else {
                // Not logged in
                startActivity(new Intent(SplachScreen.this, SignInActivity.class));
            }
        }

        finish();
    }
}
