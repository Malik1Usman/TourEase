package com.example.tourease.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tourease.R;

public class PrivacyPolicyActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);

        TextView privacyText = findViewById(R.id.tvPrivacyPolicy);
        privacyText.setText("We respect your privacy.\n\n" +
                "- We collect only basic info: name, email, profile image.\n" +
                "- Payments are securely handled through Stripe.\n" +
                "- No data is shared with third parties.\n" +
                "- You can request to delete your account by emailing us.");
    }
}
