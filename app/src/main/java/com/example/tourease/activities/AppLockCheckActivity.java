package com.example.tourease.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tourease.R;

public class AppLockCheckActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private static final String PREFS_NAME = "SecurityPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        boolean isAppLock = prefs.getBoolean("app_lock", false);
        boolean isPin = prefs.getBoolean("pin_lock", false);
        boolean isPattern = prefs.getBoolean("pattern_lock", false);
        boolean isFingerprint = prefs.getBoolean("fingerprint_lock", false);

        if (!isAppLock || (!isPin && !isPattern && !isFingerprint)) {
            goToMain();
            return;
        }

        if (isPin) {
            showPinAuthDialog();
        } else if (isPattern) {
            Toast.makeText(this, "Pattern Lock coming soon", Toast.LENGTH_SHORT).show();
            goToMain();
        } else if (isFingerprint) {
            Toast.makeText(this, "Fingerprint Lock coming soon", Toast.LENGTH_SHORT).show();
            goToMain();
        }
    }

    private void showPinAuthDialog() {
        final EditText input = new EditText(this);
        input.setHint("Enter 4-digit PIN");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("App Lock")
                .setMessage("Please enter your PIN")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton("Unlock", null) // set null to override later
                .setNegativeButton("Exit", (d, w) -> finishAffinity())
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String enteredPin = input.getText().toString().trim();
                String savedPin = prefs.getString("pin_code", "");

                if (enteredPin.equals(savedPin)) {
                    Toast.makeText(this, "Unlocked", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    goToMain();
                } else {
                    input.setError("Incorrect PIN");
                }
            });
        });

        dialog.show();
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
