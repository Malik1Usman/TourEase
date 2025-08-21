package com.example.tourease.activities;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.example.tourease.R;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Random;

public class ForgetPasswordActivity extends AppCompatActivity {
    private static final String CHANNEL_ID = "random_number_channel";
public EditText username;
 public Button sendEmailButton;
 public ImageView btnback;;
    FirebaseAuth firebaseAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forget_password);

btnback=findViewById(R.id.forgetbackbtn);
       sendEmailButton = findViewById(R.id.forgetButton);
        firebaseAuth = FirebaseAuth.getInstance();
        username=findViewById(R.id.username);
        btnback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent mbSignin = new Intent(ForgetPasswordActivity.this, SignInActivity.class);
                startActivity(mbSignin);
                finish();
            }
        });





        sendEmailButton.setOnClickListener(v -> {
            String email = username.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                Toast.makeText(ForgetPasswordActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                return;
            }

            firebaseAuth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(sendTask -> {
                        if (sendTask.isSuccessful()) {
                            Toast.makeText(this, "Reset email sent. Check your inbox.", Toast.LENGTH_LONG).show();

                            // 📣 Show notification
                            showNotification("Password Reset Sent", "A reset link has been sent to " + email);

                            // ⏳ Redirect after 2 seconds
                            new Handler().postDelayed(() -> {
                                startActivity(new Intent(ForgetPasswordActivity.this, SignInActivity.class));
                                finish();
                            }, 2000);
                        } else {
                            Toast.makeText(this, "Failed to send reset email: " + sendTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

        });
    }
    private void showNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "reset_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Reset Email Channel", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifications for password reset emails");
            notificationManager.createNotificationChannel(channel);
        }

        // Open Gmail specifically
        Intent gmailIntent = getPackageManager().getLaunchIntentForPackage("com.google.android.gm");
        if (gmailIntent == null) {
            // Fallback: open any email app
            gmailIntent = new Intent(Intent.ACTION_MAIN);
            gmailIntent.addCategory(Intent.CATEGORY_APP_EMAIL);
            gmailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                gmailIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_mail)
                .setContentTitle(title)
                .setContentText(message)
                .setContentIntent(pendingIntent) // Open Gmail
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        notificationManager.notify(1001, builder.build());
    }



//    private void showNotification(int number) {
//        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
//
//        // Create Notification Channel (required for Android 8.0 and above)
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            NotificationChannel channel = new NotificationChannel(
//                    CHANNEL_ID,
//                    "Random Number Notifications",
//                    NotificationManager.IMPORTANCE_DEFAULT
//            );
//            channel.setDescription("Channel for random number notifications");
//            notificationManager.createNotificationChannel(channel);
//        }
//
//        // Build the notification
//        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
//                .setSmallIcon(R.drawable.ic_launcher_foreground)
//                .setContentTitle("Random Number")
//                .setContentText("Your random 5-digit number is: " + number)
//                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
//
//        // Display the notification
//        notificationManager.notify(1, builder.build());
//    }
}