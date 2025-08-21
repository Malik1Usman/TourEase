package com.example.tourease.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.tourease.R;

public class SecurityActivity extends BaseActivity {

    private Switch switchAppLock, switchPin, switchPattern, switchFingerprint;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "SecurityPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.light_green_bg)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_security);

        // Initialize SharedPreferences
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Initialize views
        initViews();
        applySwitchColors();


        // Load saved preferences
        loadPreferences();

        // Set up listeners
        setUpListeners();
    }

    private void initViews() {
        switchAppLock = findViewById(R.id.switchAppLock);
        switchPin = findViewById(R.id.switchPin);
        switchPattern = findViewById(R.id.switchPattern);
        switchFingerprint = findViewById(R.id.switchFingerprint);

        ImageView backArrow = findViewById(R.id.backArrow);
        backArrow.setOnClickListener(v -> finish());
    }

    private void loadPreferences() {
        // Load switch states
        boolean appLockEnabled = prefs.getBoolean("app_lock", false);
        boolean pinEnabled = prefs.getBoolean("pin_lock", false);
        boolean patternEnabled = prefs.getBoolean("pattern_lock", false);
        boolean fingerprintEnabled = prefs.getBoolean("fingerprint_lock", false);

        // Set switch values
        switchAppLock.setChecked(appLockEnabled);
        switchPin.setChecked(pinEnabled);
        switchPattern.setChecked(patternEnabled);
        switchFingerprint.setChecked(fingerprintEnabled);

        // Update UI visibility
        updateSubOptionsVisibility(appLockEnabled);
    }

    private void setUpListeners() {
        View pinContainer = findViewById(R.id.pinLockContainer);
        View patternContainer = findViewById(R.id.patternLockContainer);
        View fingerprintContainer = findViewById(R.id.fingerprintLockContainer);

        // App Lock Switch - Master switch
        switchAppLock.setOnCheckedChangeListener((btn, isChecked) -> {
            prefs.edit().putBoolean("app_lock", isChecked).apply();
            updateSubOptionsVisibility(isChecked);

            // If disabling app lock, disable all sub-options
            if (!isChecked) {
                disableAllSubOptions();
            }

            Toast.makeText(this, isChecked ? "App Lock Enabled" : "App Lock Disabled",
                    Toast.LENGTH_SHORT).show();
        });

        // PIN Lock Switch
        switchPin.setOnCheckedChangeListener((btn, isChecked) -> {
            if (!switchAppLock.isChecked()) {
                switchPin.setChecked(false);
                Toast.makeText(this, "Please enable App Lock first", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isChecked) {
                // Check if PIN already exists
                String existingPin = prefs.getString("pin_code", "");
                if (existingPin.isEmpty()) {
                    showPinSetupDialog();
                } else {
                    // PIN exists, just enable it
                    prefs.edit().putBoolean("pin_lock", true).apply();
                    Toast.makeText(this, "PIN Lock Enabled", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Disable PIN lock
                prefs.edit().putBoolean("pin_lock", false).apply();
                Toast.makeText(this, "PIN Lock Disabled", Toast.LENGTH_SHORT).show();
            }
        });

        // Pattern Lock Switch
        switchPattern.setOnCheckedChangeListener((btn, isChecked) -> {
            if (!switchAppLock.isChecked()) {
                switchPattern.setChecked(false);
                Toast.makeText(this, "Please enable App Lock first", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit().putBoolean("pattern_lock", isChecked).apply();
            if (isChecked) {
                Toast.makeText(this, "Pattern Lock Enabled (Coming Soon!)", Toast.LENGTH_SHORT).show();
                // For now, disable it since it's not implemented
                switchPattern.setChecked(false);
                prefs.edit().putBoolean("pattern_lock", false).apply();
            } else {
                Toast.makeText(this, "Pattern Lock Disabled", Toast.LENGTH_SHORT).show();
            }
        });

        // Fingerprint Lock Switch
        switchFingerprint.setOnCheckedChangeListener((btn, isChecked) -> {
            if (!switchAppLock.isChecked()) {
                switchFingerprint.setChecked(false);
                Toast.makeText(this, "Please enable App Lock first", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit().putBoolean("fingerprint_lock", isChecked).apply();
            if (isChecked) {
                Toast.makeText(this, "Fingerprint Lock Enabled (Coming Soon!)", Toast.LENGTH_SHORT).show();
                // For now, disable it since it's not implemented
                switchFingerprint.setChecked(false);
                prefs.edit().putBoolean("fingerprint_lock", false).apply();
            } else {
                Toast.makeText(this, "Fingerprint Lock Disabled", Toast.LENGTH_SHORT).show();
            }
        });

        // Add click listeners for containers to toggle switches
        pinContainer.setOnClickListener(v -> {
            if (switchAppLock.isChecked()) {
                switchPin.toggle();
            }
        });

        patternContainer.setOnClickListener(v -> {
            if (switchAppLock.isChecked()) {
                switchPattern.toggle();
            }
        });

        fingerprintContainer.setOnClickListener(v -> {
            if (switchAppLock.isChecked()) {
                switchFingerprint.toggle();
            }
        });
    }

    private void updateSubOptionsVisibility(boolean appLockEnabled) {
        View pinContainer = findViewById(R.id.pinLockContainer);
        View patternContainer = findViewById(R.id.patternLockContainer);
        View fingerprintContainer = findViewById(R.id.fingerprintLockContainer);

        int visibility = appLockEnabled ? View.VISIBLE : View.GONE;
        pinContainer.setVisibility(visibility);
        patternContainer.setVisibility(visibility);
        fingerprintContainer.setVisibility(visibility);
    }

    private void disableAllSubOptions() {
        switchPin.setChecked(false);
        switchPattern.setChecked(false);
        switchFingerprint.setChecked(false);

        prefs.edit()
                .putBoolean("pin_lock", false)
                .putBoolean("pattern_lock", false)
                .putBoolean("fingerprint_lock", false)
                .apply();
    }

    private void showPinSetupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set PIN Lock");
        builder.setMessage("Enter a 4-digit PIN to secure your app");

        final EditText input = new EditText(this);
        input.setHint("Enter 4-digit PIN");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setPadding(50, 30, 50, 30);
        builder.setView(input);

        builder.setPositiveButton("Set PIN", (dialog, which) -> {
            String pin = input.getText().toString().trim();
            if (validatePin(pin)) {
                showConfirmPinDialog(pin);
            } else {
                switchPin.setChecked(false);
                showInvalidPinMessage();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            switchPin.setChecked(false);
            dialog.dismiss();
        });

        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showConfirmPinDialog(String originalPin) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm PIN");
        builder.setMessage("Re-enter your PIN to confirm");

        final EditText input = new EditText(this);
        input.setHint("Confirm your PIN");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setPadding(50, 30, 50, 30);
        builder.setView(input);

        builder.setPositiveButton("Confirm", (dialog, which) -> {
            String confirmPin = input.getText().toString().trim();
            if (originalPin.equals(confirmPin)) {
                // Save PIN and enable PIN lock
                prefs.edit()
                        .putString("pin_code", originalPin)
                        .putBoolean("pin_lock", true)
                        .apply();
                Toast.makeText(this, "PIN Lock enabled successfully!", Toast.LENGTH_SHORT).show();
            } else {
                switchPin.setChecked(false);
                Toast.makeText(this, "PINs don't match. Please try again.", Toast.LENGTH_LONG).show();
            }
        });

        builder.setNegativeButton("Back", (dialog, which) -> {
            dialog.dismiss();
            showPinSetupDialog(); // Go back to PIN setup
        });

        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private boolean validatePin(String pin) {
        return pin != null && pin.length() == 4 && pin.matches("\\d{4}");
    }

    private void showInvalidPinMessage() {
        Toast.makeText(this, "Invalid PIN! Please enter exactly 4 digits.", Toast.LENGTH_LONG).show();
    }

    // Utility method to check if any security method is enabled
    public static boolean isAppLockEnabled(SharedPreferences prefs) {
        return prefs.getBoolean("app_lock", false) &&
                (prefs.getBoolean("pin_lock", false) ||
                        prefs.getBoolean("pattern_lock", false) ||
                        prefs.getBoolean("fingerprint_lock", false));
    }

    // Utility method to get enabled security method
    public static String getEnabledSecurityMethod(SharedPreferences prefs) {
        if (!prefs.getBoolean("app_lock", false)) return "none";

        if (prefs.getBoolean("pin_lock", false)) return "pin";
        if (prefs.getBoolean("pattern_lock", false)) return "pattern";
        if (prefs.getBoolean("fingerprint_lock", false)) return "fingerprint";

        return "none";
    }
    private void applySwitchColors() {
        ColorStateList thumbColor = ContextCompat.getColorStateList(this, R.color.thumb_selector);
        ColorStateList trackColor = ContextCompat.getColorStateList(this, R.color.track_selector);

        switchAppLock.setThumbTintList(thumbColor);
        switchAppLock.setTrackTintList(trackColor);

        switchPin.setThumbTintList(thumbColor);
        switchPin.setTrackTintList(trackColor);

        switchPattern.setThumbTintList(thumbColor);
        switchPattern.setTrackTintList(trackColor);

        switchFingerprint.setThumbTintList(thumbColor);
        switchFingerprint.setTrackTintList(trackColor);
    }

}