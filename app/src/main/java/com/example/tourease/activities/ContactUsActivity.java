package com.example.tourease.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tourease.R;

public class ContactUsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        TextView contactText = findViewById(R.id.tvContactContent);
        contactText.setText("Contact Us:\n\nEmail: contact@tourease.com\nPhone: +92-300-1234567\nAddress: TourEase HQ, Lahore, Pakistan");

        findViewById(R.id.btnSendFeedback).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:contact@tourease.com"));
            startActivity(intent);
        });
    }
}
