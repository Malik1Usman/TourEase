package com.example.tourease.activities;

import static java.lang.Integer.parseInt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class TourBookingActivity extends AppCompatActivity {

    ImageView imgBack, imgPackage;
    TextView tvTitle, tvLocation, tvDate, tvPrice, tvGuideFee, tvSubtotal, tvRating, tvDays;
    EditText etName, etCNIC, etEmail, etMobile, etPersons, etRoom;
    Spinner spinnerDates;
    List<Map<String, Object>> scheduledDates = new ArrayList<>();
    String selectedGroupId = null;
    String selectedCheckIn = null;
    String selectedCheckOut = null;
    int selectedGroupLimit = 0;
    int currentCount = 0;

    Button btnConfirm;

    Double priceperperson;
    Double price;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.headerView)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_booking);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Initialize views
        imgBack = findViewById(R.id.imgBack);
        imgPackage = findViewById(R.id.imgPackage);
        tvTitle = findViewById(R.id.tvTitle);
        tvLocation = findViewById(R.id.tvLocation);
        tvDays = findViewById(R.id.btvDays);
        tvRating = findViewById(R.id.btourRating);
        tvPrice = findViewById(R.id.tvPrice);
        tvGuideFee = findViewById(R.id.tvGuideFee);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        etName = findViewById(R.id.etName);
        etCNIC = findViewById(R.id.etCNIC);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etRoom = findViewById(R.id.etRooms);
        etPersons = findViewById(R.id.etPersons);
        btnConfirm = findViewById(R.id.btnConfirm);
        spinnerDates = findViewById(R.id.spinnerSchedule);
        ImageButton btnPlusPersons = findViewById(R.id.btnPlusPersons);
        ImageButton btnMinusPersons = findViewById(R.id.btnMinusPersons);
        ImageButton btnPlusRooms = findViewById(R.id.btnRoomPlus);
        ImageButton btnMinusRooms = findViewById(R.id.btnMinusRooms);


        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            db.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            if (documentSnapshot.contains("name"))
                                etName.setText(documentSnapshot.getString("name"));
                            if (documentSnapshot.contains("email"))
                                etEmail.setText(documentSnapshot.getString("email"));
                            if (documentSnapshot.contains("phone"))
                                etMobile.setText(documentSnapshot.getString("phone"));
                            if (documentSnapshot.contains("cnic"))
                                etCNIC.setText(documentSnapshot.getString("cnic"));
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to load user info", Toast.LENGTH_SHORT).show());
        }

        Intent getintent = getIntent();
        String title = getintent.getStringExtra("title");
        String location = getintent.getStringExtra("location");
        String date = getintent.getStringExtra("date");
        double rating = getintent.getDoubleExtra("rating", 0);
        priceperperson = getintent.getDoubleExtra("priceperperson", 0);
        long visitors = getintent.getLongExtra("visitors", 0);
        int days = getintent.getIntExtra("days", 0);
        String tourId = getIntent().getStringExtra("tourId");
        String imageUrl = getintent.getStringExtra("image");

        Glide.with(this).load(imageUrl).into(imgPackage);
        tvTitle.setText(title);
        tvLocation.setText(location);
        tvDays.setText(days+"days");
        tvRating.setText(rating + "⭐");
        tvPrice.setText("Rs. " + priceperperson + " /person");
        tvGuideFee.setText("Guide Fee: Rs. 1000");

        imgBack.setOnClickListener(v -> finish());
        btnPlusPersons.setOnClickListener(v -> {
            int current = Integer.parseInt(etPersons.getText().toString());
            int availableSeats = selectedGroupLimit - currentCount;  // already in your activity
            int newCount = current + 1;

            if (newCount > availableSeats) {
                checkPersonLimit(newCount, availableSeats);
            } else {
                etPersons.setText(String.valueOf(newCount));
            }
        });


// Person −
        btnMinusPersons.setOnClickListener(v -> {
            int current = Integer.parseInt(etPersons.getText().toString());
            if (current > 1) etPersons.setText(String.valueOf(current - 1));
        });

// Room +
        btnPlusRooms.setOnClickListener(v -> {
            int current = Integer.parseInt(etRoom.getText().toString());
            etRoom.setText(String.valueOf(current + 1));
        });

// Room −
        btnMinusRooms.setOnClickListener(v -> {
            int current = Integer.parseInt(etRoom.getText().toString());
            if (current > 1) etRoom.setText(String.valueOf(current - 1));
        });

        FirebaseFirestore.getInstance().collection("tours")
                .document(tourId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        scheduledDates = (List<Map<String, Object>>) documentSnapshot.get("scheduledDates");
                        List<String> dateOptions = new ArrayList<>();
                        for (Map<String, Object> group : scheduledDates) {
                            String start = (String) group.get("checkInDate");
                            String end = (String) group.get("checkOutDate");
                            dateOptions.add(start + " - " + end);
                        }
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, dateOptions);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerDates.setAdapter(adapter);
                    }
                });

        spinnerDates.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Map<String, Object> selectedGroup = scheduledDates.get(position);
                selectedGroupId = (String) selectedGroup.get("groupId");
                selectedCheckIn = (String) selectedGroup.get("checkInDate");
                selectedCheckOut = (String) selectedGroup.get("checkOutDate");
                selectedGroupLimit = (int) getIntent().getLongExtra("visitors", 0L);
                Object currentVisitorsObj = selectedGroup.get("currentVisitors");
                currentCount = (currentVisitorsObj != null) ? ((Long) currentVisitorsObj).intValue() : 0;
                Toast.makeText(TourBookingActivity.this, "Date Selected", Toast.LENGTH_SHORT).show();
            }


            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnConfirm.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String cnic = etCNIC.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String personStr = etPersons.getText().toString().trim();
            String roomStr = etRoom.getText().toString().trim();

            if (name.isEmpty() || cnic.isEmpty() || roomStr.isEmpty() || email.isEmpty() || mobile.isEmpty() || personStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!email.matches("[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+")) {
                Toast.makeText(this, "Invalid email", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedGroupId == null) {
                Toast.makeText(this, "Please select a tour date", Toast.LENGTH_SHORT).show();
                return;
            }

            int persons = Integer.parseInt(personStr);
            int rooms = Integer.parseInt(roomStr);
            int totalVisitors = (int) getIntent().getLongExtra("visitors", 0L);
            int availableSeats = totalVisitors - currentCount;

            if (persons > availableSeats) {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("⚠\uFE0F Not Enough Seats")
                        .setMessage("Only " + availableSeats + " seats are available. Please reduce the number of persons.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            int guideFee = 1000;
            double totalPrice = persons * priceperperson;
            double subtotal = (totalPrice + guideFee) * rooms;
            tvSubtotal.setText("Subtotal: Rs. " + subtotal);

            convertPKRtoUSDAndGoToPayment(subtotal, title, location, tourId, date, persons, rooms, totalPrice, imageUrl, days, rating, name, cnic, email, mobile, guideFee);
        });
    }
    private void checkPersonLimit(int persons, int availableSeats) {
        if (persons > availableSeats) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("⚠ Not Enough Seats")
                    .setMessage("Only " + availableSeats + " seats are available. Please reduce the number of persons.")
                    .setPositiveButton("OK", null)
                    .show();
            etPersons.setText(String.valueOf(availableSeats)); // auto-correct to max allowed
        }
    }

    private void convertPKRtoUSDAndGoToPayment(double subtotal, String title, String location, String tourId, String date, int persons, int rooms, double totalPrice, String imageUrl, int days, double rating, String name, String cnic, String email, String mobile, int guideFee) {
        new Thread(() -> {
            try {
                String apiKey = "3a36faa41e3bcfd92b6335d1436416ec";
                URL url = new URL("http://apilayer.net/api/live?access_key=" + apiKey + "&currencies=PKR&source=USD&format=1");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                final int[] numOfDays = {1}; // array used to allow reassignment

                try {
                    Date checkInDate = sdf.parse(selectedCheckIn);
                    Date checkOutDate = sdf.parse(selectedCheckOut);
                    long diffInMillies = Math.abs(checkOutDate.getTime() - checkInDate.getTime());
                    numOfDays[0] = (int) (diffInMillies / (1000 * 60 * 60 * 24));
                    if (numOfDays[0] == 0) numOfDays[0] = 1;
                } catch (Exception e) {
                    e.printStackTrace();
                }

                Scanner scanner = new Scanner(conn.getInputStream());
                StringBuilder responseBuilder = new StringBuilder();
                while (scanner.hasNext()) {
                    responseBuilder.append(scanner.nextLine());
                }
                scanner.close();

                JSONObject response = new JSONObject(responseBuilder.toString());
                if (response.getBoolean("success")) {
                    double usdToPkr = response.getJSONObject("quotes").getDouble("USDPKR");
                    double usdSubtotal = subtotal / usdToPkr;
                    runOnUiThread(() -> {
                        Intent intent = new Intent(TourBookingActivity.this, PaymentActivity.class);
                        intent.putExtra("source", "tour");
                        intent.putExtra("title", title);
                        intent.putExtra("location", location);
                        intent.putExtra("documentId", tourId);
                        intent.putExtra("date", date);
                        intent.putExtra("price", priceperperson);
                        intent.putExtra("subtotal", subtotal);
                        intent.putExtra("usdSubtotal", usdSubtotal);
                        intent.putExtra("numOfRooms", rooms);
                        intent.putExtra("groupId", selectedGroupId);
                        intent.putExtra("checkIn", selectedCheckIn);
                        intent.putExtra("numOfDays",numOfDays[0]);
                        intent.putExtra("checkOut", selectedCheckOut);
                        intent.putExtra("groupLimit", selectedGroupLimit);
                        intent.putExtra("currentCount", currentCount);
                        intent.putExtra("totalPrice", totalPrice);
                        intent.putExtra("image", imageUrl);
                        intent.putExtra("days", days);
                        intent.putExtra("rating", rating);
                        intent.putExtra("persons", persons);
                        intent.putExtra("visitors", getIntent().getLongExtra("visitors", 0));
                        intent.putExtra("name", name);
                        intent.putExtra("cnic", cnic);
                        intent.putExtra("email", email);
                        intent.putExtra("mobile", mobile);
                        intent.putExtra("guideFee", guideFee);
                        startActivity(intent);
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(TourBookingActivity.this, "Currency conversion failed", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(TourBookingActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
