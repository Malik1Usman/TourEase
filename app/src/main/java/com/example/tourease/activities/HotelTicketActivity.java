package com.example.tourease.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;
//import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.print.PrintHelper;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class HotelTicketActivity extends AppCompatActivity {

    private ImageView imgHotel,backmove;
    private LinearLayout ticketLayout;
    private TextView tvHotelName, tvHotelLocation, tvNumRooms, tvNumDays, tvSubTotal, tvTitle;
    private TextView tvcheckIn, tvcheckOut, tvName, tvCnic, tvEmail, tvMobile;
    private Button btnBackToHome, btnPrintTicket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.headerView)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_hotel_ticket);
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        long lastReviewTime = prefs.getLong("last_review_time", 0);
        long currentTime = System.currentTimeMillis();

        long fifteenDays = 15L * 24 * 60 * 60 * 1000;

        if (lastReviewTime == 0 || (currentTime - lastReviewTime) >= fifteenDays) {
            new Handler().postDelayed(this::showAppReviewDialog, 1000); // 1 sec delay after ticket opens
        }
        // Initialize Views
        ticketLayout = findViewById(R.id.hotelticket);
        imgHotel = findViewById(R.id.imgHotel);
        tvHotelName = findViewById(R.id.tvHotelName);
        tvHotelLocation = findViewById(R.id.tvHotelLocation);
        tvNumRooms = findViewById(R.id.tvNumRooms);
        tvNumDays=findViewById(R.id.tvNumDays);
        tvSubTotal = findViewById(R.id.tvSubTotal);
        tvTitle = findViewById(R.id.tvTitle);
        tvcheckIn = findViewById(R.id.tv_check_in);
        tvcheckOut = findViewById(R.id.tv_check_out);
        tvName = findViewById(R.id.tvName);
        tvCnic = findViewById(R.id.tvCnic);
        tvEmail = findViewById(R.id.tvEmail);
        tvMobile = findViewById(R.id.tvMobile);
        btnBackToHome = findViewById(R.id.btnBackToHome);
        btnPrintTicket = findViewById(R.id.btnPrintTicket);
        backmove=findViewById(R.id.imgBack);
        backmove.setOnClickListener(view -> onBackPressed());

        String bookingId = getIntent().getStringExtra("bookingId");
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(
                    bookingId,
                    BarcodeFormat.QR_CODE,  // or QR_CODE
                    600, 600);  // width x height

            imgHotel.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
        if (bookingId != null && !bookingId.isEmpty()) {
            Toast.makeText(this, "booking Is not nll", Toast.LENGTH_SHORT).show();
            Toast.makeText(this, "bookinId"+bookingId, Toast.LENGTH_SHORT).show();

            // 🟢 Case 1: Came from Ongoing → Fetch from Firestore
            FirebaseFirestore.getInstance()
                    .collection("bookings")
                    .document(bookingId)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            String title = snapshot.getString("title");
                            String location = snapshot.getString("location");
                            String image = snapshot.getString("image");
                            String checkIn = snapshot.getString("checkIn");
                            String checkOut = snapshot.getString("checkOut");
                            int numRooms = snapshot.getLong("numOfRooms").intValue();
                            int numDays = snapshot.getLong("numOfDays").intValue();
                            double subtotal = snapshot.getDouble("subtotal");

                            // Get user data from booking (if available)
                            String name = snapshot.getString("name");
                            String cnic = snapshot.getString("cnic");
                            String email = snapshot.getString("email");
                            String mobile = snapshot.getString("mobile");

                            if (name == null || email == null || mobile == null || cnic == null) {
                                // 🟡 If missing → fetch from users collection
                                String userId = snapshot.getString("userId");
                                if (userId != null && !userId.isEmpty()) {
                                    FirebaseFirestore.getInstance()
                                            .collection("users")
                                            .document(userId)
                                            .get()
                                            .addOnSuccessListener(userSnap -> {
                                                String uName = userSnap.getString("name");
                                                String uCnic = userSnap.getString("cnic");
                                                String uEmail = userSnap.getString("email");
                                                String uMobile = userSnap.getString("mobile");

                                                setData(title, location, image, checkIn, checkOut,
                                                        uName, uCnic, uEmail, uMobile, numRooms, numDays,subtotal);
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(this, "User info not found", Toast.LENGTH_SHORT).show();
                                                setData(title, location, image, checkIn, checkOut,
                                                        "N/A", "N/A", "N/A", "N/A", numRooms,numDays, subtotal);
                                            });
                                } else {
                                    setData(title, location, image, checkIn, checkOut,
                                            "N/A", "N/A", "N/A", "N/A", numRooms, numDays,subtotal);
                                }
                            } else {
                                // ✅ Use data from booking
                                setData(title, location, image, checkIn, checkOut,
                                        name, cnic, email, mobile, numRooms,numDays, subtotal);
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to load booking!", Toast.LENGTH_SHORT).show();
                        finish();
                    });

        } else {
            // 🔵 Case 2: Came from PaymentActivity → Use intent extras
            Toast.makeText(this, "booking Is nlll", Toast.LENGTH_SHORT).show();
            String title = getIntent().getStringExtra("title");
            String location = getIntent().getStringExtra("location");
            String image = getIntent().getStringExtra("image");
            String checkIn = getIntent().getStringExtra("checkIn");
            String checkOut = getIntent().getStringExtra("checkOut");
            String name = getIntent().getStringExtra("name");
            String cnic = getIntent().getStringExtra("cnic");
            String email = getIntent().getStringExtra("email");
            String mobile = getIntent().getStringExtra("mobile");
            int numRooms = getIntent().getIntExtra("numOfRooms", 1);
            int numDays = getIntent().getIntExtra("numOfDays", 1);
            double subtotal = getIntent().getDoubleExtra("subtotal", 0);

            setData(title, location, image, checkIn, checkOut, name, cnic, email, mobile, numRooms,numDays, subtotal);
        }

        // Buttons
        btnBackToHome.setOnClickListener(v -> {
            Intent homeIntent = new Intent(HotelTicketActivity.this, MainActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finish();
        });

        btnPrintTicket.setOnClickListener(v -> printTicket());
    }

    private void setData(String title, String location, String image, String checkIn, String checkOut,
                         String name, String cnic, String email, String mobile,
                         int numRooms,int numDays, double subtotal) {

        tvTitle.setText(title);
        tvHotelName.setText(title);
        tvHotelLocation.setText(location);
        tvcheckIn.setText(checkIn);
        tvcheckOut.setText(checkOut);
        tvName.setText(name);
        tvCnic.setText(cnic);
        tvEmail.setText(email);
        tvMobile.setText(mobile);
        tvNumRooms.setText(String.valueOf(numRooms));
        tvNumDays.setText(String.valueOf(numDays));
        tvSubTotal.setText(String.valueOf(subtotal));

    }

    private void printTicket() {
        Bitmap bitmap = Bitmap.createBitmap(ticketLayout.getWidth(), ticketLayout.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        ticketLayout.draw(canvas);

        PrintHelper printHelper = new PrintHelper(this);
        printHelper.setScaleMode(PrintHelper.SCALE_MODE_FIT);
        printHelper.printBitmap("Hotel Ticket", bitmap);
    }
    private void showAppReviewDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.RoundedDialogTheme);
        View view = getLayoutInflater().inflate(R.layout.dialog_app_review, null);

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        EditText etComment = view.findViewById(R.id.etComment);
        Button btnSubmit = view.findViewById(R.id.btnSubmit);
        TextView tvCharCount = view.findViewById(R.id.tvCharCount);

        etComment.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText(s.length() + "/250");
            }
            public void afterTextChanged(Editable s) {}
        });

        builder.setView(view);
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.show();
        TextView btnCancel = view.findViewById(R.id.btnCancel); // Add this line

        btnCancel.setOnClickListener(v -> {
            CheckBox cbDontAskAgain = view.findViewById(R.id.cbDontAskAgain);
            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            if (cbDontAskAgain.isChecked()) {
                prefs.edit().putLong("last_review_time", Long.MAX_VALUE).apply(); // never show again
            }
            dialog.dismiss(); // Just close dialog
        });
        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comment = etComment.getText().toString().trim();

            if (rating == 0 || comment.isEmpty() || comment.length() < 10) {
                Toast.makeText(this, "Please provide at least 10 characters and a rating", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save timestamp so dialog doesn't show again soon
            SharedPreferences.Editor editor = getSharedPreferences("app_prefs", MODE_PRIVATE).edit();
            editor.putLong("last_review_time", System.currentTimeMillis());
            editor.apply();
            String userId = FirebaseAuth.getInstance().getUid();
            FirebaseFirestore.getInstance().collection("users")
                    .document(userId)
                    .get()
                    .addOnSuccessListener(userDoc -> {
                        String userName = userDoc.getString("name");
                        String profileImageUrl = userDoc.getString("profileImageUrl");
            // ✅ Fetch user name and profileImageUrl from Firestore first

            Map<String, Object> reviewMap = new HashMap<>();
            reviewMap.put("userId", FirebaseAuth.getInstance().getUid());
            reviewMap.put("rating", rating);
            reviewMap.put("comment", comment);
            reviewMap.put("timestamp", new Date());
                        reviewMap.put("userName", userName);
                        reviewMap.put("userImageUrl", profileImageUrl);

            FirebaseFirestore.getInstance().collection("app_reviews")
                    .add(reviewMap)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Thanks for your review!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
        });
        });
    }

}
