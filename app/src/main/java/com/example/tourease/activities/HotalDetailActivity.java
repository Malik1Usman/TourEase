package com.example.tourease.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.example.tourease.adapter.PreviewImageAdapter;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class HotalDetailActivity extends AppCompatActivity {
    TextView tvTitle, tvLocation,tvTotalRooms, tvPrice,
            tvRating, tvDate, pricePerNight, tvDescription, tvFacilities;
    ImageView imgBackground;
    WebView mapWebView;
    RecyclerView rvPreviewImages;
    ArrayList<String> previewImageList = new ArrayList<>();
    PreviewImageAdapter previewAdapter;
    private int totalRooms = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.white)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_hotal_detail);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        // Initialize views
        tvTitle = findViewById(R.id.tvHotelTitle);
        tvLocation = findViewById(R.id.tvHotelLocation);
        tvRating = findViewById(R.id.tvHotelRating);
        tvPrice = findViewById(R.id.tvHotelPrice);

        tvTotalRooms = findViewById(R.id.tvTotalRooms);
pricePerNight=findViewById(R.id.pricePerNight);

  tvDescription = findViewById(R.id.hoteldescription);


        tvFacilities = findViewById(R.id.Hotelfacilities);
        imgBackground = findViewById(R.id.imgHotelBackground);
        mapWebView = findViewById(R.id.HotelwebViewMap);
        rvPreviewImages = findViewById(R.id.rvHotelPreviewImages);
        Button btnBookNow = findViewById(R.id.btnHotelBookNow);

        // Setup RecyclerView
        previewAdapter = new PreviewImageAdapter(this, previewImageList);
        rvPreviewImages.setLayoutManager(new GridLayoutManager(this, 3));
        rvPreviewImages.setAdapter(previewAdapter);

        // Get Intent data
        Intent intent = getIntent();

        String hotelId = intent.getStringExtra("hotelId");
        String title = intent.getStringExtra("title");
        String location = intent.getStringExtra("location");
        String date = intent.getStringExtra("date");


        double rating = intent.getDoubleExtra("rating", 0);
        Double price = intent.getDoubleExtra("price", 0.0);
        String description = intent.getStringExtra("description");
        String imageUrl = intent.getStringExtra("image");
        String MapUrl = intent.getStringExtra("MapUrl");
        if (tvDescription == null) {
            Toast.makeText(this, "tvDescription is NULL", Toast.LENGTH_LONG).show();
            return;  // Prevent crash
        }
        tvDescription.setText("Experience luxury and comfort at Serena Hotel,\n located in the heart of Islamabad. \nThis 5-star hotel offers elegant rooms, \nfine dining, a relaxing spa, and easy\n access to local attractions.\n Ideal for business trips or vacations, \nenjoy top-notch services and serene\n surroundings.");
        // Set basic data
        tvTitle.setText(title);
        tvLocation.setText(location);
//        tvDate.setText(date);
        tvRating.setText(rating +" ⭐");
        tvPrice.setText(price +"Rs");
pricePerNight.setText("Rs:"+price);

//        tvDescription.setText(description);
        tvFacilities.setText("Parking\n24‑Hour Electricity\nRoom ServiceFree Wi-Fi\n" +
                "\n" +
                "24/7 Room Service\n" +
                "\n" +
                "Air Conditioning\n" +
                "\n" +
                "Complimentary Breakfast\n" +
                "\n" +
                "Swimming Pool\n" +
                "\n" +
                "Fitness Center / Gym\n" +
                "\n" +
                "Spa & Wellness Center\n" +
                "\n" +
                "On-site Restaurant\n" +
                "\n" +
                "Free Parking\n" +
                "\n" +
                "Laundry Service\n" +
                "\n" +
                "Airport Shuttle\n" +
                "\n" +
                "Business Center\n" +
                "\n" +
                "Wheelchair Accessible\n" +
                "\n" +
                "Daily Housekeeping\n" +
                "\n" +
                "Security Surveillance (24/7)\n" +
                "\n");

        Glide.with(this).load(imageUrl).into(imgBackground);


        mapWebView.getSettings().setJavaScriptEnabled(true);
        double lat = 33.6844;
        double lng = 73.0479;

        String mapUrl = "https://www.openstreetmap.org/?mlat=" + lat + "&mlon=" + lng + "#map=16/" + lat + "/" + lng;
        mapWebView.loadUrl(mapUrl);


//        mapWebView.loadUrl(cleanMapUrl);



        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("hotels").document(hotelId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Long totalRooms = documentSnapshot.getLong("totalRooms");
                        if (totalRooms != null) {
                            tvTotalRooms.setText(String.valueOf( totalRooms));
                        } else {
                            tvTotalRooms.setText("Total Rooms: N/A");
                        }
                    } else {
                        tvTotalRooms.setText("Hotel not found");
                    }


                })
                .addOnFailureListener(e -> {
                    tvTotalRooms.setText("Error loading rooms");
                });

        btnBookNow.setOnClickListener(v -> {
            Intent bookingIntent = new Intent(this, HotelBookingActivity.class);
            bookingIntent.putExtras(intent.getExtras());
            bookingIntent.putExtra("hotelId",hotelId); // ✅ THIS LINE IS MISSING!

            bookingIntent.putExtra("totalRooms", totalRooms);
            startActivity(bookingIntent);
        });

        loadPreviewImages(hotelId);
    }

    private void loadPreviewImages(String hotelId) {
        if (hotelId == null) {
            Toast.makeText(this, "Hotel ID is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("hotels")
                .document(hotelId)

                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        List<String> urls = (List<String>) doc.get("previewImages");
                        if (urls != null && !urls.isEmpty()) {
                            previewImageList.clear();
                            previewImageList.addAll(urls);
                            previewAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "No preview images found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Hotel not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading images: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


}
