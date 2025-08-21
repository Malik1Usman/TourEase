package com.example.tourease.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

import com.example.tourease.R;

public class PinVerificationActivity extends BaseActivity {

    private EditText etPin;
    private Button btnVerify;
    private TextView tvTitle, tvAttempts;
    private SharedPreferences prefs;
    private int attemptCount = 0;
    private static final int MAX_ATTEMPTS = 3;
    private static final String PREFS_NAME = "SecurityPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.white)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_pin_verification);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etPin = findViewById(R.id.etPin);
        btnVerify = findViewById(R.id.btnVerify);
        tvTitle = findViewById(R.id.tvTitle);
        tvAttempts = findViewById(R.id.tvAttempts);

        // Set input type for PIN
        etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        updateAttemptsDisplay();
    }

    private void setupListeners() {
        btnVerify.setOnClickListener(v -> verifyPin());

        // Allow Enter key to verify PIN
        etPin.setOnEditorActionListener((v, actionId, event) -> {
            verifyPin();
            return true;
        });
    }

    private void verifyPin() {
        String enteredPin = etPin.getText().toString().trim();
        String savedPin = prefs.getString("pin_code", "");

        if (enteredPin.isEmpty()) {
            Toast.makeText(this, "Please enter your PIN", Toast.LENGTH_SHORT).show();
            return;
        }

        if (enteredPin.equals(savedPin)) {
            // PIN correct - allow access
            Toast.makeText(this, "Access granted!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            // PIN incorrect
            attemptCount++;
            etPin.setText("");

            if (attemptCount >= MAX_ATTEMPTS) {
                // Max attempts reached - close app or take security action
                Toast.makeText(this, "Too many incorrect attempts. App will close.",
                        Toast.LENGTH_LONG).show();
                finishAffinity(); // Close entire app
            } else {
                int remainingAttempts = MAX_ATTEMPTS - attemptCount;
                Toast.makeText(this, "Incorrect PIN. " + remainingAttempts +
                        " attempts remaining.", Toast.LENGTH_SHORT).show();
                updateAttemptsDisplay();
            }
        }
    }

    private void updateAttemptsDisplay() {
        int remainingAttempts = MAX_ATTEMPTS - attemptCount;
        tvAttempts.setText("Attempts remaining: " + remainingAttempts);

        if (attemptCount > 0) {
            tvAttempts.setTextColor(getColor(android.R.color.holo_red_dark));
        }
    }

    @Override
    public void onBackPressed() {
        // Prevent back button - user must enter correct PIN
        super.onBackPressed();
        Toast.makeText(this, "Please enter your PIN to continue", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Reset attempts when activity is paused and resumed
        attemptCount = 0;
    }
    private void onPinSuccess() {
        setResult(RESULT_OK);
        finish();
    }

    private void onPinFail() {
        setResult(RESULT_CANCELED);
        finish();
    }
}