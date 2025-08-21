package com.example.tourease.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourease.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationDetailActivity extends AppCompatActivity {

    TextView tvTitle, tvMessage, tvBookingId, tvType, tvTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_detail);

        tvTitle = findViewById(R.id.tvTitle);
        tvMessage = findViewById(R.id.tvMessage);
        tvBookingId = findViewById(R.id.tvBookingId);
        tvType = findViewById(R.id.tvType);
        tvTime = findViewById(R.id.tvTime);

        // Get Intent Extras
        String title = getIntent().getStringExtra("title");
        String message = getIntent().getStringExtra("message");
        String type = getIntent().getStringExtra("type");
        String bookingId = getIntent().getStringExtra("bookingId");
        long timestampMillis = getIntent().getLongExtra("timestamp", 0L);

        // Format timestamp
        String formattedTime = formatTimestamp(timestampMillis);

        // Set values
        tvTitle.setText(title);
        tvMessage.setText(message);
        tvType.setText(capitalizeFirst(type));
        tvBookingId.setText(String.valueOf(bookingId));
        tvTime.setText(formattedTime);
    }

    private String formatTimestamp(long millis) {
        if (millis == 0) return "N/A";
        Date date = new Date(millis);
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy • hh:mm a", Locale.getDefault());
        return sdf.format(date);
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}
