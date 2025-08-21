package com.example.tourease.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tourease.R;

public class VerifyEmail extends AppCompatActivity {

    TextView countdownText;
    Button resendButton;
    EditText otp1, otp2, otp3, otp4;
    Button verifyButton;
    ImageView backButton;

    final String correctCode = "1234"; // Simulated correct code

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_verify_email);

        // Move these inside onCreate AFTER setContentView
        countdownText = findViewById(R.id.countdownText);
        resendButton = findViewById(R.id.resendButton);
        otp1 = findViewById(R.id.otp1);
        otp2 = findViewById(R.id.otp2);
        otp3 = findViewById(R.id.otp3);
        otp4 = findViewById(R.id.otp4);
        verifyButton = findViewById(R.id.verifyButton);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> {
            startActivity(new Intent(VerifyEmail.this, ForgetPasswordActivity.class));
            finish();
        });

        setupOtpInputs();

        verifyButton.setOnClickListener(v -> {
            String code = otp1.getText().toString()
                    + otp2.getText().toString()
                    + otp3.getText().toString()
                    + otp4.getText().toString();

            if (TextUtils.isEmpty(code) || code.length() < 4) {
                Toast.makeText(this, "Enter all 4 digits", Toast.LENGTH_SHORT).show();
            } else if (code.equals(correctCode)) {
                Toast.makeText(this, "Verification Successful", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(VerifyEmail.this, NewPassword.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid Code", Toast.LENGTH_SHORT).show();
            }
        });

        startCountdown();

        resendButton.setOnClickListener(v -> {
            Toast.makeText(VerifyEmail.this, "Code resent to your email!", Toast.LENGTH_SHORT).show();
            resendButton.setVisibility(View.GONE);
            countdownText.setVisibility(View.VISIBLE);
            startCountdown();
        });
    }

    private void setupOtpInputs() {
        otp1.addTextChangedListener(new OtpTextWatcher(otp1, otp2, null));
        otp2.addTextChangedListener(new OtpTextWatcher(otp2, otp3, otp1));
        otp3.addTextChangedListener(new OtpTextWatcher(otp3, otp4, otp2));
        otp4.addTextChangedListener(new OtpTextWatcher(otp4, null, otp3));
    }



    private void startCountdown() {
        new CountDownTimer(60000, 1000) {
            public void onTick(long millisUntilFinished) {
                countdownText.setText("You can resend the code in " + millisUntilFinished / 1000 + " seconds");
            }

            public void onFinish() {
                countdownText.setVisibility(View.GONE);
                resendButton.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    private static class OtpTextWatcher implements TextWatcher, View.OnKeyListener {
        private final EditText current;
        private final EditText next;
        private final EditText previous;

        OtpTextWatcher(EditText current, EditText next, EditText previous) {
            this.current = current;
            this.next = next;
            this.previous = previous;
            this.current.setOnKeyListener(this);
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (s.length() == 1 && next != null) {
                next.requestFocus();
            }
        }

        @Override
        public boolean onKey(View v, int keyCode, KeyEvent event) {
            // If backspace key is pressed and current is empty, move to previous
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                if (current.getText().toString().isEmpty() && previous != null) {
                    previous.requestFocus();
                    return true;
                }
            }
            return false;
        }
    }

}
