// ✅ SignUpActivity.java with Strong Logic
package com.example.tourease.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourease.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SignUpActivity extends AppCompatActivity {
    FirebaseAuth auth;
    EditText Editemail, Editpassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.light_green_bg)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        setContentView(R.layout.activity_sign_up);

        auth = FirebaseAuth.getInstance();

        Editemail = findViewById(R.id.email);
        Editpassword = findViewById(R.id.Password);
        Button submitButton = findViewById(R.id.SignupButton);
        TextView textView = findViewById(R.id.movetologin);

        textView.setOnClickListener(v -> startActivity(new Intent(this, SignInActivity.class)));
        submitButton.setOnClickListener(view -> registerUser());
    }

    private void registerUser() {
        String email = Editemail.getText().toString().trim();
        String password = Editpassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Editemail.setError("Invalid Email Address");
            return;
        }

        if (password.length() < 8 ||
                !password.matches(".*[A-Z].*") ||
                !password.matches(".*[a-z].*") ||
                !password.matches(".*\\d.*") ||
                !password.matches(".*[@#$%^&+=].*")) {
            Editpassword.setError("Password must be 8+ chars with A-Z, a-z, 0-9 & symbol");
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        user.sendEmailVerification().addOnCompleteListener(emailTask -> {
                            if (emailTask.isSuccessful()) {
                                Toast.makeText(this, "Verification email sent!", Toast.LENGTH_SHORT).show();
                                auth.signOut();
                                startActivity(new Intent(this, SignInActivity.class));
                                finish();
                            } else {
                                Toast.makeText(this, "Failed to send verification email", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(this, "Signup failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
