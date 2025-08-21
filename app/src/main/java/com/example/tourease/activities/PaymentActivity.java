// Full updated PaymentActivity.java with user booking storage
package com.example.tourease.activities;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.example.tourease.R;
import com.example.tourease.model.NotificationModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.stripe.android.PaymentConfiguration;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;
import android.widget.ImageView;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

import android.view.View;

public class PaymentActivity extends AppCompatActivity {

    private PaymentSheet paymentSheet;
    private String clientSecret, source, documentId;
    private Button payButton;
    private TextView tvPrice;
    private double subtotal = 0;
    double price, rating;
    private TextView tvTitle, tvLocation, tvDetails,tvHotelPrice,tvRaing,tvGuideFee,total;
    private ImageView imgPackage,backmove;
    private TextView tvCheckIn, tvCheckOut,tvGuest;
    private AlertDialog loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.light_green_bg)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_payment);

        PaymentConfiguration.init(
                getApplicationContext(),
                "pk_test_51R27seALGsItRsxCkfKXsKGPRIM2SwpVytJFaGSARn0ad0qDQBBKlk6jlxHcNsSbBhqQAfeCZjRaM23yyQri0cf5009OUsdntY"
        );

        tvTitle = findViewById(R.id.tvTitle);
        tvLocation = findViewById(R.id.tvLocation);
        tvDetails = findViewById(R.id.tvDetails);
        tvPrice = findViewById(R.id.tv_price);
        total = findViewById(R.id.price);
        tvGuideFee=findViewById(R.id.tv_Guidefee);
        tvCheckIn = findViewById(R.id.tv_check_in);
        tvCheckOut = findViewById(R.id.tv_check_out);
        imgPackage = findViewById(R.id.imgPackage);
        payButton = findViewById(R.id.pay_button);
        backmove=findViewById(R.id.imgBack);
tvGuest=findViewById(R.id.tv_guest);
tvRaing=findViewById(R.id.tvRating);
tvGuideFee=findViewById(R.id.tv_Guidefee);
tvHotelPrice=findViewById(R.id.tv_HotelPrice);
        String title = getIntent().getStringExtra("title");
        String location = getIntent().getStringExtra("location");
        String imageUrl = getIntent().getStringExtra("image");
        int numOfRooms = getIntent().getIntExtra("numOfRooms", 1);
        int numOfDays = getIntent().getIntExtra("numOfDays", 1);
        double usdSubtotal = getIntent().getDoubleExtra("usdSubtotal", 0.0);
        int person = getIntent().getIntExtra("persons", 0);
        double totalPrice = getIntent().getDoubleExtra("totalPrice", 0);
        subtotal = getIntent().getDoubleExtra("subtotal", 0);
        rating = getIntent().getDoubleExtra("rating", 0);

        price = getIntent().getDoubleExtra("price", 0.0);
        String checkIn = getIntent().getStringExtra("checkIn");
        String checkOut = getIntent().getStringExtra("checkOut");
        documentId = getIntent().getStringExtra("documentId");
        source = getIntent().getStringExtra("source");
        if ("hotel".equals(source)) {
            tvGuideFee.setText("0");
        }else {
            tvGuideFee.setText("1000");
        }
        backmove.setOnClickListener(view -> onBackPressed());
total.setText(String.valueOf(totalPrice));
        tvTitle.setText(title);
        tvLocation.setText(location);
        tvHotelPrice.setText(" "+price);
        tvGuest.setText(String.valueOf(person));
        tvDetails.setText( " Rooms:  " + numOfRooms + "   | Days:   " + numOfDays);
        tvPrice.setText(" " + subtotal);
        tvCheckIn.setText(" " + checkIn);
        tvCheckOut.setText(" " + checkOut);
tvRaing.setText(String.valueOf(rating));
        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.bg1)
                .into(imgPackage);

        paymentSheet = new PaymentSheet(this, this::onPaymentSheetResult);

        payButton.setOnClickListener(v -> {
            payButton.setEnabled(false);
            showLottieLoadingDialog();
            createPaymentIntent((int) (usdSubtotal * 100));
        });
    }

    private void createPaymentIntent(int amount) {
        new Thread(() -> {
            try {
                URL url = new URL("https://stripe-backend-production-896c.up.railway.app/create-payment-intent");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonRequest = new JSONObject();
                jsonRequest.put("amount", amount);

                OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
                writer.write(jsonRequest.toString());
                writer.flush();
                writer.close();

                Scanner scanner = new Scanner(conn.getInputStream());
                StringBuilder jsonResponse = new StringBuilder();
                while (scanner.hasNext()) {
                    jsonResponse.append(scanner.nextLine());
                }
                scanner.close();

                JSONObject response = new JSONObject(jsonResponse.toString());
                clientSecret = response.getString("clientSecret");

                runOnUiThread(() -> {
                    payButton.setEnabled(true);
                    showPaymentSheet(clientSecret);
                    new android.os.Handler().postDelayed(this::dismissLottieLoadingDialog, 1000);
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    dismissLottieLoadingDialog();
                    payButton.setEnabled(true);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void showPaymentSheet(String clientSecret) {
        PaymentSheet.Configuration config = new PaymentSheet.Configuration("TourEase (Test)");
        paymentSheet.presentWithPaymentIntent(clientSecret, config);
    }

    private void onPaymentSheetResult(final PaymentSheetResult paymentSheetResult) {
        if (paymentSheetResult instanceof PaymentSheetResult.Completed) {
            Toast.makeText(this, "Payment Succeeded!", Toast.LENGTH_SHORT).show();
            moveToTicket();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {
            Toast.makeText(this, "Payment Cancelled", Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {
            Toast.makeText(this, "Payment Failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void moveToTicket() {
        showSuccessDialog();

    }

    private void sendPaymentNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "booking_channel_id";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Booking Notifications", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, NotificationActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_logo)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(1001, builder.build());
    }
    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentDialog);
        View view = getLayoutInflater().inflate(R.layout.dialog_booking_success, null);
        builder.setView(view);
        builder.setCancelable(false);

        AlertDialog successDialog = builder.create();
        successDialog.show();

        Button btnContinue = view.findViewById(R.id.btnContinue);
        btnContinue.setOnClickListener(v -> {
            sendPaymentNotification("Payment Successful!", "Your booking is complete. Tap to view.");
            successDialog.dismiss();
            if ("hotel".equals(source)) {
                saveHotelBookingToFirebase();
            }
            else {saveTourBookingToFirebase();}


        });
    }
    private void addUserNotification(String title, String message, String type) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        NotificationModel notification = new NotificationModel(
                "Payment Successful",
                "Your payment for Hotel XYZ was successful.",
                "payment_success",
                 new Date(),  // or use Timestamp.now()
                false
        );

        db.collection("users").document(userId)
                .collection("notifications")
                .add(notification)
                .addOnSuccessListener(docRef -> {
                    Log.d("Notification", "Stored successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e("Notification", "Failed to store", e);
                });

    }

    private void saveHotelBookingToFirebase() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = user.getUid();
        String title = getIntent().getStringExtra("title");
        String checkIn = getIntent().getStringExtra("checkIn");
        String checkOut = getIntent().getStringExtra("checkOut");
        String name = getIntent().getStringExtra("name");
        String cnic = getIntent().getStringExtra("cnic");
        String email = getIntent().getStringExtra("email");
        String mobile = getIntent().getStringExtra("mobile");
        String bookingId = source + "_" + documentId + "_" + System.currentTimeMillis();
        Map<String, Object> data = new HashMap<>();

        data.put("hotelId", documentId);
        data.put("title", getIntent().getStringExtra("title"));
        data.put("location", getIntent().getStringExtra("location"));
        data.put("image", getIntent().getStringExtra("image"));
        data.put("name", name);
        data.put("cnic", cnic);
        data.put("mobile", mobile);
        data.put("checkIn", checkIn);
        data.put("checkOut", checkOut);
        data.put("numOfRooms", getIntent().getIntExtra("numOfRooms", 1));
        data.put("numOfDays", getIntent().getIntExtra("numOfDays", 1));
        data.put("price", getIntent().getDoubleExtra("price", 0));
        data.put("subtotal", getIntent().getDoubleExtra("subtotal", 0));
        data.put("totalPrice", getIntent().getDoubleExtra("totalPrice", 0));
        data.put("stripeCustomerId", clientSecret);
        data.put("status", getInitialBookingStatus(checkIn, checkOut));
        data.put("source", source);
        data.put("userId", uid);
        data.put("name", name);
        data.put("cnic", cnic);
        data.put("email", email);
        data.put("mobile", mobile);
        data.put("timestamp", new Date());

        // Save in global bookings
        db.collection("bookings").document(bookingId).set(data);

        // Save in user's bookings as well
        db.collection("users")
                .document(uid)
                .collection("bookings")
                .document(bookingId)
                .set(data);

        Toast.makeText(this, "Hotel Booking Confirmed", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, HotelTicketActivity.class);
        intent.putExtra("showReview", true);
        intent.putExtra("hotel", documentId);
        intent.putExtra("source", source);
        intent.putExtra("title",getIntent().getStringExtra("title"));
        intent.putExtra("checkIn", checkIn);
        intent.putExtra("checkOut", checkOut);
        intent.putExtra("bookingId", bookingId);
        intent.putExtra("numOfDays", getIntent().getIntExtra("numOfDays", 1));
        intent.putExtras(getIntent().getExtras());
        startActivity(intent);
        addUserNotification("Hotel Booking Confirmed", title +" has been successfully booked!", "booking");

        finish();
    }

    private void saveTourBookingToFirebase() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = user.getUid();
        String title = getIntent().getStringExtra("title");
        String location = getIntent().getStringExtra("location");
        String tourId = getIntent().getStringExtra("documentId");
        String groupId = getIntent().getStringExtra("groupId");
        String checkIn = getIntent().getStringExtra("checkIn");
        String checkOut = getIntent().getStringExtra("checkOut");
        int groupLimit = getIntent().getIntExtra("groupLimit", 0);
        int persons = getIntent().getIntExtra("persons", 0);

        String name = getIntent().getStringExtra("name");
        String cnic = getIntent().getStringExtra("cnic");
        String mobile = getIntent().getStringExtra("mobile");

        DocumentReference bookingRef = db.collection("bookings").document(groupId + "_" + tourId);

        bookingRef.get().addOnSuccessListener(snapshot -> {
            List<Map<String, Object>> users = (List<Map<String, Object>>) snapshot.get("users");
            if (users == null) users = new ArrayList<>();
            int existingCount = snapshot.contains("currentCount") ? snapshot.getLong("currentCount").intValue() : 0;

            if ((existingCount + persons) > groupLimit) {
                Toast.makeText(this, "Group is full", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean userExists = false;
            for (Map<String, Object> userMap : users) {
                if (uid.equals(userMap.get("userId"))) {
                    int existingPersons = ((Long) userMap.get("persons")).intValue();
                    userMap.put("persons", existingPersons + persons);
                    userMap.put("stripeCustomerId", clientSecret);
                    userExists = true;
                    break;
                }
            }

            if (!userExists) {
                Map<String, Object> newUser = new HashMap<>();
                newUser.put("userId", uid);
                newUser.put("name", name);
                newUser.put("cnic", cnic);
                newUser.put("mobile", mobile);
                newUser.put("persons", persons);
                newUser.put("subtotal", subtotal);
                newUser.put("stripeCustomerId", clientSecret);
                newUser.put("timestamp", new Date());
                users.add(newUser);
            }

            bookingRef.update("currentCount", existingCount + persons, "users", users);
            updateTourScheduleVisitors(db, tourId, groupId, existingCount + persons, groupLimit);

            Map<String, Object> bookingData = new HashMap<>();
            bookingData.put("tourId", tourId);
            bookingData.put("location", location);
            bookingData.put("title", title);
            bookingData.put("groupId", groupId);
            bookingData.put("checkIn", checkIn);
            bookingData.put("checkOut", checkOut);
            bookingData.put("groupLimit", groupLimit);
            bookingData.put("source", source);
            bookingData.put("currentCount", existingCount + persons);
            bookingData.put("users", users);
            bookingData.put("timestamp", new Date());
            bookingData.put("status", getInitialBookingStatus(checkIn, checkOut));

            db.collection("users")
                    .document(uid)
                    .collection("bookings")
                    .document(groupId + "_" + tourId)
                    .set(bookingData);
            db.collection("bookings")
                    .document(groupId + "_" + tourId)
                    .set(bookingData);
            Toast.makeText(this, "Booking data saved. Launching ticket screen...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, TourTicketActivity.class);
            intent.putExtra("showReview", true);
            intent.putExtra("tourId", tourId);
            intent.putExtra("groupId", groupId);
            intent.putExtras(getIntent().getExtras());
            startActivity(intent);
            addUserNotification("Tour Booking Confirmed", title+" has been booked!", "booking");
            finish();

        }).addOnFailureListener(e ->
                Toast.makeText(this, "Failed to save booking: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    private String getInitialBookingStatus(String checkIn, String checkOut) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            Date now = new Date();
            Date inDate = sdf.parse(checkIn);
            Date outDate = sdf.parse(checkOut);

            if (now.before(inDate)) {
                return "waiting";
            } else if (!now.before(inDate) && !now.after(outDate)) {
                return "ongoing";
            } else {
                return "completed";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "waiting";
        }
    }

    private void updateTourScheduleVisitors(FirebaseFirestore db, String tourId, String groupId, int updatedCount, int groupLimit) {
        DocumentReference tourRef = db.collection("tours").document(tourId);
        tourRef.get().addOnSuccessListener(docSnapshot -> {
            if (docSnapshot.exists()) {
                List<Map<String, Object>> scheduledDates = (List<Map<String, Object>>) docSnapshot.get("scheduledDates");
                if (scheduledDates != null) {
                    for (Map<String, Object> schedule : scheduledDates) {
                        String gId = (String) schedule.get("groupId");
                        if (gId != null && gId.equals(groupId)) {
                            schedule.put("currentVisitors", updatedCount);
                            if (updatedCount >= groupLimit) {
                                schedule.put("groupStatus", "ongoing");
                            }
                            break;
                        }
                    }

                    Map<String, Object> updatedMap = new HashMap<>();
                    updatedMap.put("scheduledDates", scheduledDates);
                    tourRef.update(updatedMap);
                }
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Failed to update group status: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    private void showLottieLoadingDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentDialog);
        View view = getLayoutInflater().inflate(R.layout.dialog_loading, null);
        builder.setView(view);
        builder.setCancelable(false);
        loadingDialog = builder.create();

        if (loadingDialog.getWindow() != null) {
            loadingDialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND); // remove black background
        }

        loadingDialog.show();
    }

    private void dismissLottieLoadingDialog() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }


}
