package com.example.tourease.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourease.R;



import android.content.Intent;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

public class NewPassword extends AppCompatActivity {

        EditText newPassword, confirmPassword;
        Button resetPasswordButton;
        ImageButton backButton;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_new_password);

            newPassword = findViewById(R.id.newPassword);
            confirmPassword = findViewById(R.id.confirmPassword);
            resetPasswordButton = findViewById(R.id.resetPasswordButton);
            backButton = findViewById(R.id.backButton);

            backButton.setOnClickListener(v -> {
                startActivity(new Intent(this, ForgetPasswordActivity.class));
                finish(); // or navigate to previous screen
            });

            resetPasswordButton.setOnClickListener(v -> {
                String pass1 = newPassword.getText().toString();
                String pass2 = confirmPassword.getText().toString();

                if (TextUtils.isEmpty(pass1) || TextUtils.isEmpty(pass2)) {
                    Toast.makeText(this, "Please enter both passwords", Toast.LENGTH_SHORT).show();
                } else if (!pass1.equals(pass2)) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                } else {
                    // Proceed to reset logic
                    Toast.makeText(this, "Password reset successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, SignInActivity.class));
                    finish();
                }
            });
        }
    }
