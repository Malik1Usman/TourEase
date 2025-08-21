// NotificationActivity.java
package com.example.tourease.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.NotificationAdapter;
import com.example.tourease.model.NotificationModel;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerNotifications;
    private NotificationAdapter adapter;
    private Map<String, List<NotificationModel>> groupedNotifications = new LinkedHashMap<>();

    private ImageView btnBack, btnSettings;
    private SharedPreferences preferences;
    private boolean isSoundEnabled, isVibrationEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        recyclerNotifications = findViewById(R.id.recyclerNotifications);
        btnBack = findViewById(R.id.btnBack);
        btnSettings = findViewById(R.id.btnSettings);

        preferences = getSharedPreferences("notif_settings", MODE_PRIVATE);
        isSoundEnabled = preferences.getBoolean("sound", true);
        isVibrationEnabled = preferences.getBoolean("vibration", true);

        adapter = new NotificationAdapter(this, groupedNotifications, model -> {
            String title = model.getTitle();
            String bookingId = model.getBookingId();
            String source = model.getSource();
            String type = model.getType();
            String itemId = model.getItemId();

            Intent intent = new Intent(NotificationActivity.this, NotificationDetailActivity.class);
            intent.putExtra("title", model.getTitle());
            intent.putExtra("message", model.getMessage());
            intent.putExtra("type", model.getType());
            intent.putExtra("bookingId", model.getBookingId());
            intent.putExtra("timestamp", model.getTimestamp().getTime()); // convert to long
            startActivity(intent);

        });

        recyclerNotifications.setLayoutManager(new LinearLayoutManager(this));
        recyclerNotifications.setAdapter(adapter);

        enableSwipeToDelete();
        loadNotificationsFromFirebase();

        btnBack.setOnClickListener(v -> finish());
        btnSettings.setOnClickListener(v -> showAdvancedSettingsDialog());

        if (getIntent().getBooleanExtra("showDialog", false)) {
            String title = getIntent().getStringExtra("title");
            String message = getIntent().getStringExtra("message");
            showNotificationDialog(title, message);
        }
    }

    private void loadNotificationsFromFirebase() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance()
                .collection("users").document(uid)
                .collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Map<String, List<NotificationModel>> grouped = new LinkedHashMap<>();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        NotificationModel model = doc.toObject(NotificationModel.class);
                        model.setId(doc.getId());

                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        String dateKey = sdf.format(model.getTimestamp());

                        if (!grouped.containsKey(dateKey)) {
                            grouped.put(dateKey, new ArrayList<>());
                        }
                        grouped.get(dateKey).add(model);
                    }

                    showGroupedNotifications(grouped);
                });
    }

    private void showGroupedNotifications(Map<String, List<NotificationModel>> grouped) {
        groupedNotifications.clear();
        groupedNotifications.putAll(grouped);
        adapter.setGroupedNotifications(grouped);
    }

    private void enableSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Object item = adapter.getItemAt(position);

                if (item instanceof NotificationModel) {
                    NotificationModel deletedItem = (NotificationModel) item;
                    String dateKey = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(deletedItem.getTimestamp());

                    List<NotificationModel> dateList = groupedNotifications.get(dateKey);
                    dateList.remove(deletedItem);
                    if (dateList.isEmpty()) {
                        groupedNotifications.remove(dateKey);
                    }

                    adapter.setGroupedNotifications(groupedNotifications);

                    Snackbar snackbar = Snackbar.make(recyclerNotifications, "Notification deleted", Snackbar.LENGTH_LONG);
                    snackbar.setAction("Undo", v -> {
                        if (!groupedNotifications.containsKey(dateKey)) {
                            groupedNotifications.put(dateKey, new ArrayList<>());
                        }
                        groupedNotifications.get(dateKey).add(deletedItem);
                        adapter.setGroupedNotifications(groupedNotifications);
                    });

                    snackbar.addCallback(new Snackbar.Callback() {
                        @Override
                        public void onDismissed(Snackbar transientBottomBar, int event) {
                            if (event != Snackbar.Callback.DISMISS_EVENT_ACTION) {
                                deleteNotificationFromFirebase(deletedItem.getId());
                            }
                        }
                    });
                    snackbar.show();
                } else {
                    adapter.notifyItemChanged(position);
                }
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerNotifications);
    }

    private void deleteNotificationFromFirebase(String docId) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("notifications")
                .document(docId)
                .delete();
    }

    private void showAdvancedSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Notification Settings");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_advanced_settings, null);
        Switch switchSound = dialogView.findViewById(R.id.switchSound);
        Switch switchVibration = dialogView.findViewById(R.id.switchVibration);

        switchSound.setChecked(isSoundEnabled);
        switchVibration.setChecked(isVibrationEnabled);

        builder.setView(dialogView);
        builder.setPositiveButton("Save", (dialog, which) -> {
            isSoundEnabled = switchSound.isChecked();
            isVibrationEnabled = switchVibration.isChecked();

            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean("sound", isSoundEnabled);
            editor.putBoolean("vibration", isVibrationEnabled);
            editor.apply();

            Toast.makeText(this, "Settings updated", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showNotificationDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
//package com.example.tourease.activities;
//
//import android.content.DialogInterface;
//import android.os.Bundle;
//import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;
//
//public class NotificationActivity extends AppCompatActivity {
//    String title, bookingId, source, type;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//        title = getIntent().getStringExtra("title");
//        bookingId = getIntent().getStringExtra("bookingId");
//        source = getIntent().getStringExtra("source");
//        type = getIntent().getStringExtra("type");
//
//        new AlertDialog.Builder(this)
//                .setTitle(type.equals("cancel") ? "Booking Cancelled" : "Refund Completed")
//                .setMessage("Your booking for " + title + " was " + (type.equals("cancel") ? "cancelled." : "refunded successfully."))
//                .setPositiveButton("View Details", (dialog, which) -> {
//                    // open ticket activity
//                    if ("tour".equals(source)) {
//                        startActivity(new Intent(this, TourTicketActivity.class)
//                                .putExtra("tourId", getIntent().getStringExtra("itemId"))
//                                .putExtra("groupId", bookingId)
//                                .putExtra("source", "tour"));
//                    } else {
//                        startActivity(new Intent(this, HotelTicketActivity.class)
//                                .putExtra("bookingId", bookingId)
//                                .putExtra("source", "hotel"));
//                    }
//                    finish();
//                })
//                .setNegativeButton("Dismiss", (dialog, which) -> finish())
//                .setCancelable(false)
//                .show();
//    }
//}
