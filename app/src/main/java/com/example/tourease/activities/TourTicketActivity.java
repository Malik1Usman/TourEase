package com.example.tourease.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.content.Context;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.print.PrintDocumentAdapter;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.example.tourease.adapter.ViewPrintAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TourTicketActivity extends AppCompatActivity {

    TextView tvTitle, tvLocation, tvDate, tvPrice, tvPersons, tvSubtotal,ticketDays,tvHotelName,tvAvailableSeats;
    TextView tvName, tvCnic, tvMobile,tv_check_in,tv_check_Out;
ImageView tvTicketImg,backmove;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.headerView)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_ticket);
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        long lastReviewTime = prefs.getLong("last_review_time", 0);
        long currentTime = System.currentTimeMillis();

        long fifteenDays = 15L * 24 * 60 * 60 * 1000;

        if (lastReviewTime == 0 || (currentTime - lastReviewTime) >= fifteenDays) {
            new Handler().postDelayed(this::showAppReviewDialog, 1000); // 1 sec delay after ticket opens
        }
        Button btnPrint = findViewById(R.id.btnPrint);
        View ticketView = findViewById(R.id.ticket);
        // Init views
        tvHotelName = findViewById(R.id.tvHotelName);
        tvTitle = findViewById(R.id.tvTitle);
        tvLocation = findViewById(R.id.tvLocation);
tv_check_in=findViewById(R.id.tv_check_in);
tv_check_Out=findViewById(R.id.tv_check_out);

        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvPersons = findViewById(R.id.tvPersons);

tvTicketImg=findViewById(R.id.tvbarcode);
        tvName = findViewById(R.id.tvName);
        tvCnic = findViewById(R.id.tvCnic);

        tvMobile = findViewById(R.id.tvMobile);
        tvAvailableSeats=findViewById(R.id.availableSeats);

        btnPrint.setOnClickListener(v -> {
            printTicket(ticketView);
        });
backmove=findViewById(R.id.imgBack);

        backmove.setOnClickListener(view -> onBackPressed());

        // Get data from intent
        String title = getIntent().getStringExtra("title");
        String location = getIntent().getStringExtra("location");
        String date = getIntent().getStringExtra("date");
        int days = getIntent().getIntExtra("days", 0);
        int price = getIntent().getIntExtra("price", 0);
//        int persons = getIntent().getIntExtra("persons", 1);
//        Double subtotal=getIntent().getDoubleExtra("subtotal",0);
//        String name = getIntent().getStringExtra("name");
        String checkIn = getIntent().getStringExtra("checkIn");
        String checkOut = getIntent().getStringExtra("checkOut");
//        String mobile = getIntent().getStringExtra("mobile");
        String imageUrl = getIntent().getStringExtra("image");
//        int subtotal = price * persons;
        String tourId = getIntent().getStringExtra("tourId");
        String groupId = getIntent().getStringExtra("groupId");

        String bookingId = groupId + "_" + tourId;

        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(
                    bookingId,
                    BarcodeFormat.QR_CODE,  // or QR_CODE
                    600, 600);  // width x height

            tvTicketImg.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("bookings")
                .document(bookingId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        int groupLimit = snapshot.getLong("groupLimit").intValue();
                        int currentCount = snapshot.getLong("currentCount").intValue();
                        List<Map<String, Object>> users = (List<Map<String, Object>>) snapshot.get("users");

                        // Find current user's data
                        for (Map<String, Object> user : users) {
                            if (uid.equals(user.get("userId"))) {
                                String name = (String) user.get("name");
                                String cnic = (String) user.get("cnic");
                                String mobile = (String) user.get("mobile");
                                int persons = 1;
                                int subtotal = 0;

                                Object rawPersons = user.get("persons");
                                Object rawSubtotal = user.get("subtotal");

                                if (rawPersons instanceof Long) {
                                    persons = ((Long) rawPersons).intValue();
                                } else if (rawPersons instanceof Double) {
                                    persons = ((Double) rawPersons).intValue();
                                }

                                if (rawSubtotal instanceof Long) {
                                    subtotal = ((Long) rawSubtotal).intValue();
                                } else if (rawSubtotal instanceof Double) {
                                    subtotal = ((Double) rawSubtotal).intValue();
                                }

                                // Set in views
                                tvName.setText("-" + name);
                                tvCnic.setText("-" + cnic);
                                tvMobile.setText("-" + mobile);
                                tvPersons.setText("-" + persons);
                                tvSubtotal.setText("Total: Rs. " + subtotal);

                            }
                        }

                        int availableSeats = groupLimit - currentCount;
                        tvAvailableSeats.setText("Available Seats: " + availableSeats);
                    }
                });

        // Set text
        tv_check_in.setText(checkIn);
        tv_check_Out.setText(checkOut);

        tvTitle.setText(title);
        tvHotelName.setText(title);
        tvLocation.setText(location);
//        tvDate.setText(date);
////        tvPrice.setText("Rs. " + price + " per person");


    }
    private void printTicket(View view) {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);

        PrintDocumentAdapter printAdapter = new ViewPrintAdapter(this, view);
        String jobName = getString(R.string.app_name) + " Ticket";

        printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());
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
