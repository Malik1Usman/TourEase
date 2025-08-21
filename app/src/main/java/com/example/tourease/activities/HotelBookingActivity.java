package com.example.tourease.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class HotelBookingActivity extends AppCompatActivity {

    private TextView tvSubTotal, tvTotalPrice, tvRating;
    private Button btnBookNow;
    private ImageView imgPackage, backmove;
    private String title, location, imageUrl;
    private int numOfDays, numOfRooms, persons;
    private FirebaseFirestore db;

    private String checkInDate = "", checkOutDate = "", hotelId = "";
    private double subtotal = 0;
    private double price, rating;
    private double totalPrice = 0;
    private TextView tvCheckIn, tvCheckOut;

    private int availableRooms = 10;

    private ProgressDialog loadingDialog;

    private TextView tvRoomCount, tvPersonCount;
    private ImageButton btnRoomPlus, btnRoomMinus, btnPersonPlus, btnPersonMinus;
    private int roomCount = 1, personCount = 1;

    private TextView etName, etCNIC, etEmail, etMobile;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.headerView)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_hotel_booking);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        backmove = findViewById(R.id.imgBack);
        tvCheckIn = findViewById(R.id.etCheckIn);
        tvCheckOut = findViewById(R.id.etCheckOut);
        btnBookNow = findViewById(R.id.btnBook);

        tvRating = findViewById(R.id.tvRating);
        tvSubTotal = findViewById(R.id.tvSubTotal);
        tvTotalPrice = findViewById(R.id.tvPrice);
        imgPackage = findViewById(R.id.imgPackage);

        etName = findViewById(R.id.etName);
        etCNIC = findViewById(R.id.etCNIC);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);

        tvRoomCount = findViewById(R.id.tvRoomCount);
        tvPersonCount = findViewById(R.id.tvPersonCount);
        btnRoomPlus = findViewById(R.id.btnRoomPlus);
        btnRoomMinus = findViewById(R.id.btnRoomMinus);
        btnPersonPlus = findViewById(R.id.btnPersonPlus);
        btnPersonMinus = findViewById(R.id.btnPersonMinus);
        db = FirebaseFirestore.getInstance();
        rating = getIntent().getDoubleExtra("rating", 0);
        title = getIntent().getStringExtra("title");
        location = getIntent().getStringExtra("location");
        price = getIntent().getDoubleExtra("price", 0.0);
        imageUrl = getIntent().getStringExtra("image");
        hotelId = getIntent().getStringExtra("hotelId");

        Glide.with(this).load(imageUrl).into(imgPackage);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvLocation = findViewById(R.id.tvLocation);
        tvTitle.setText(title.length() > 12 ? title.substring(0, 12) + "..." : title);
        tvLocation.setText(location.length() > 10 ? location.substring(0, 10) + "..." : location);
        tvRating.setText(rating + "⭐");
        tvTotalPrice.setText("Rs" + price + "/Night");
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        etName.setText(documentSnapshot.getString("name"));
                        etEmail.setText(documentSnapshot.getString("email"));
                        etCNIC.setText(documentSnapshot.getString("cnic"));
                        etMobile.setText(documentSnapshot.getString("phone"));
                    }
                });

        loadingDialog = new ProgressDialog(this);
        loadingDialog.setMessage("Processing, please wait...");
        loadingDialog.setCancelable(false);

        tvCheckIn.setOnClickListener(v -> showDatePicker(true));
        tvCheckOut.setOnClickListener(v -> showDatePicker(false));
        backmove.setOnClickListener(view -> onBackPressed());

        btnRoomPlus.setOnClickListener(v -> {
            if (roomCount < availableRooms) {
                roomCount++;
                tvRoomCount.setText(String.valueOf(roomCount));
                if (isReadyForCalculation()) calculateprice();
                updateRoomButtonStates();
                if (roomCount == availableRooms) {
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Maximum Rooms Selected")
                            .setMessage("You have selected the maximum available rooms (" + availableRooms + ").")
                            .setPositiveButton("OK", null)
                            .show();
                }
            } else {
                showLimitAlert();
            }
        });

        btnRoomMinus.setOnClickListener(v -> {
            if (roomCount > 1) {
                roomCount--;
                tvRoomCount.setText(String.valueOf(roomCount));
                if (isReadyForCalculation()) calculateprice();
                updateRoomButtonStates();
            }
        });

        btnPersonPlus.setOnClickListener(v -> {
            if (personCount < 20) {
                personCount++;
                tvPersonCount.setText(String.valueOf(personCount));
            }
        });

        btnPersonMinus.setOnClickListener(v -> {
            if (personCount > 1) {
                personCount--;
                tvPersonCount.setText(String.valueOf(personCount));
            }
        });

        btnBookNow.setOnClickListener(v -> {
            if (checkInDate.isEmpty() || checkOutDate.isEmpty()) {
                Toast.makeText(this, "Please select both check-in and check-out dates", Toast.LENGTH_SHORT).show();
            } else if (validateInputs()) {
                calculateprice();
                checkAvailabilityAndProceed();
            } else {
                Toast.makeText(this, "Please validate all fields.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDatePicker(boolean isCheckIn) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String fullDate = fullFormat.format(calendar.getTime());
            SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());
            String displayDate = displayFormat.format(calendar.getTime());

            if (isCheckIn) {
                checkInDate = fullDate;
                tvCheckIn.setText("\uD83D\uDDD3\uFE0F " + displayDate);
            } else {
                checkOutDate = fullDate;
                tvCheckOut.setText("\uD83D\uDDD3\uFE0F " + displayDate);
                if (isReadyForCalculation()) {
                    calculateprice();
                    fetchAvailableRooms(); // ✅ Fetch rooms immediately
                }
            }

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void fetchAvailableRooms() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date selectedStart = sdf.parse(checkInDate);
            Date selectedEnd = sdf.parse(checkOutDate);

            db.collection("hotels").document(hotelId).get()
                    .addOnSuccessListener(hotelDoc -> {
                        if (hotelDoc.exists()) {
                            Long totalRoomsLong = hotelDoc.getLong("totalRooms");
                            if (totalRoomsLong == null) return;

                            int totalRooms = totalRoomsLong.intValue();

                            db.collection("bookings")
                                    .whereEqualTo("hotelId", hotelId)
                                    .whereEqualTo("status", "ongoing")
                                    .get()
                                    .addOnSuccessListener(querySnapshots -> {
                                        int bookedRooms = 0;
                                        for (DocumentSnapshot doc : querySnapshots) {
                                            try {
                                                String existingStartStr = doc.getString("checkIn");
                                                String existingEndStr = doc.getString("checkOut");
                                                Date existingStart = sdf.parse(existingStartStr);
                                                Date existingEnd = sdf.parse(existingEndStr);

                                                if (!(selectedEnd.before(existingStart) || selectedStart.after(existingEnd))) {
                                                    int booked = doc.getLong("numOfRooms").intValue();
                                                    bookedRooms += booked;
                                                }
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        }

                                        availableRooms = totalRooms - bookedRooms;
                                        updateRoomButtonStates(); // ✅ update UI
                                    });
                        }
                    });

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void showLimitAlert() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Room Limit Reached")
                .setMessage("You cannot select more than the available rooms (" + availableRooms + ").")
                .setPositiveButton("OK", null)
                .show();
    }

    private boolean isReadyForCalculation() {
        return !checkInDate.isEmpty() && !checkOutDate.isEmpty() && roomCount > 0;
    }

    private void calculateprice() {
        numOfDays = calculateDaysDifference(checkInDate, checkOutDate);
        totalPrice = roomCount * price;
        subtotal = totalPrice * numOfDays;
        tvSubTotal.setText("Rs:" + subtotal);
    }

    private void updateRoomButtonStates() {
        btnRoomPlus.setEnabled(roomCount < availableRooms);
        btnRoomMinus.setEnabled(roomCount > 1);
    }

    private void checkAvailabilityAndProceed() {
        if (roomCount <= availableRooms) {
            convertPKRtoUSDAndGoToPayment(subtotal);
        } else {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Maximum Rooms Selected")
                    .setMessage("You have selected the maximum available rooms (" + availableRooms + ").")
                    .setPositiveButton("OK", null)
                    .show();
            Toast.makeText(this, "Only " + availableRooms + " room(s) available.", Toast.LENGTH_SHORT).show();
        }
    }

    private void convertPKRtoUSDAndGoToPayment(double subtotalPKR) {
        new Thread(() -> {
            try {
//                String apiKey = "3a36faa41e3bcfd92b6335d1436416ec";
//                URL url = new URL("http://apilayer.net/api/live?access_key=" + apiKey + "&currencies=PKR&source=USD&format=1");
//                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//                conn.setRequestMethod("GET");
//
//                Scanner scanner = new Scanner(conn.getInputStream());
//                StringBuilder responseBuilder = new StringBuilder();
//                while (scanner.hasNext()) {
//                    responseBuilder.append(scanner.nextLine());
//                }
//                scanner.close();
//
//                JSONObject response = new JSONObject(responseBuilder.toString());
//                if (response.getBoolean("success")) {
//                    double usdToPkr = response.getJSONObject("quotes").getDouble("USDPKR");
//
//                    double usdSubtotal = subtotalPKR / usdToPkr;
//
//
//                    runOnUiThread(() -> {
//                        goToPaymentWithUSD(usdSubtotal);
//                    });
//
//                } else {
//                    runOnUiThread(() -> {
//                        loadingDialog.dismiss();
//                        Toast.makeText(this, "Currency conversion failed.", Toast.LENGTH_SHORT).show();
//                    });
//                }
                double usdToPkr =270;
                double usdSubtotal = subtotalPKR / usdToPkr;
                runOnUiThread(() -> {
                    goToPaymentWithUSD(usdSubtotal);
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    Toast.makeText(this, "Error converting currency: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void goToPaymentWithUSD(double usdSubtotal) {
        btnBookNow.setEnabled(false);
        loadingDialog.show();

        new Handler().postDelayed(() -> {
            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra("checkIn", checkInDate);
            intent.putExtra("checkOut", checkOutDate);
            intent.putExtra("documentId", hotelId);
            intent.putExtra("source", "hotel");
            intent.putExtra("title", title);
            intent.putExtra("numOfRooms", roomCount);
            intent.putExtra("numOfDays", numOfDays);
            intent.putExtra("rating", rating);
            intent.putExtra("persons", personCount);
            intent.putExtra("location", location);
            intent.putExtra("price", price);
            intent.putExtra("subtotal", subtotal);
            intent.putExtra("usdSubtotal", usdSubtotal);
            intent.putExtra("totalPrice", totalPrice);
            intent.putExtra("image", imageUrl);
            intent.putExtra("name", etName.getText().toString().trim());
            intent.putExtra("cnic", etCNIC.getText().toString().trim());
            intent.putExtra("email", etEmail.getText().toString().trim());
            intent.putExtra("mobile", etMobile.getText().toString().trim());
            loadingDialog.dismiss();
            btnBookNow.setEnabled(true);
            startActivity(intent);
        }, 1000);
    }

    private int calculateDaysDifference(String checkInDate, String checkOutDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date date1 = sdf.parse(checkInDate);
            Date date2 = sdf.parse(checkOutDate);
            long diff = date2.getTime() - date1.getTime();
            return (int) (diff / (1000 * 60 * 60 * 24));
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }

    private boolean validateInputs() {
        if (etName.getText().toString().isEmpty() ||
                etCNIC.getText().toString().length() != 13 ||
                !etEmail.getText().toString().contains("@") ||
                etMobile.getText().toString().length() != 11 ||
                roomCount < 1 || personCount < 1 ||
                calculateDaysDifference(checkInDate, checkOutDate) <= 0) {
            Toast.makeText(this, "Please fill valid input details.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}

