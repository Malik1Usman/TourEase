package com.example.tourease.notification;

import static com.stripe.android.model.ConsumerPaymentDetails.BankAccount.type;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.example.tourease.R;
import com.example.tourease.activities.NotificationActivity;
import com.example.tourease.activities.NotificationDetailActivity;
import com.example.tourease.model.NotificationModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private final String CHANNEL_ID = "tourease_channel";
    String message ;
    String title ;

    String bookingId,source,itemId,type,image;

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {

        // ✅ Step 1: Check from notification payload
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            message = remoteMessage.getNotification().getBody();
        }

        // ✅ Step 2: Override if data payload contains more updated title/body
        Map<String, String> data = remoteMessage.getData();
        if (data.containsKey("title")) {
            title = data.get("title");
        }
        if (data.containsKey("body")) {
            message = data.get("body");
        }

        bookingId = remoteMessage.getData().get("bookingId");
        source = remoteMessage.getData().get("source");
        itemId = remoteMessage.getData().get("itemId");
        type = remoteMessage.getData().get("type");
        image = remoteMessage.getData().get("image");
        Date now = new Date();
        // 2. Save to Firestore
//        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
//                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
//                : remoteMessage.getData().get("uid"); // fallback

//        if (uid != null) {
//            Map<String, Object> notif = new HashMap<>();
//            notif.put("title", title);
//            notif.put("message", message);
//            notif.put("timestamp", now);
//            notif.put("type", type);
//            notif.put("bookingId", bookingId);
//            notif.put("source", source);
//            notif.put("itemId", itemId);
//            notif.put("image", image);
//
//            FirebaseFirestore.getInstance()
//                    .collection("users")
//                    .document(uid)
//                    .collection("notifications")
//                    .add(notif);
//        }

        // 3. Show system status-bar notification
        showStatusBarNotification(title, message,now.getTime());
    }

    private void showStatusBarNotification(String title, String message,long timestamp) {
        Intent intent = new Intent(this, NotificationDetailActivity.class);  // 👈 Open detail screen

        intent.putExtra("title", title);
        intent.putExtra("message", message);
        intent.putExtra("bookingId", bookingId);
        intent.putExtra("source", source);
        intent.putExtra("itemId", itemId);
        intent.putExtra("type", type);
        intent.putExtra("image", image);
        intent.putExtra("timestamp", timestamp);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.ic_logo))
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setSound(sound)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Tourease Alerts", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

}
