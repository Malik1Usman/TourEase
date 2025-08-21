package com.example.tourease.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tourease.R;
import com.example.tourease.model.HotelItem;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class UploadActivity extends AppCompatActivity {

    private static final String TAG = "UploadActivity";


        private FirebaseFirestore db;
        private Button btnAddTours;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_upload_tours);

            db = FirebaseFirestore.getInstance();
            btnAddTours = findViewById(R.id.btnAddTours);

            btnAddTours.setOnClickListener(view -> addTenTours());
        }

    private void addTenTours() {
        for (int i = 1; i <= 10; i++) {
            String tourId = "tour_" + i;
            Map<String, Object> tour = new HashMap<>();
            tour.put("title", "Tour Package " + i);
            tour.put("location", "Location " + i);
            tour.put("pricePerPerson", 4000 + i * 200);
            tour.put("days", 3 + i % 3);
            tour.put("visitors", 10 + i); // Initial visitor count
            tour.put("rating", 3.5 + (i % 3));
            tour.put("checkFavorite", true);  // or false based on preference
            tour.put("imageUrl", "https://i.postimg.cc/L5PYZLzj/Ratti-Gali-Lake.jpg");

            // Preview images
            List<String> previewImages = new ArrayList<>();
            previewImages.add("https://i.postimg.cc/63LFGkPw/5dayshunzanewattabad220824.png");
            previewImages.add("https://i.postimg.cc/63LFGkPw/5dayshunzanewattabad220824.png");
            tour.put("previewImages", previewImages);

            // scheduledDates array
            List<Map<String, Object>> scheduledDates = new ArrayList<>();
            for (int j = 0; j < 2; j++) {
                Map<String, Object> group = new HashMap<>();
                int baseDay = 12 + i + j;
                int outDay = baseDay + 3;

                String checkInDate = "2025-08-" + String.format(Locale.getDefault(), "%02d", baseDay);
                String checkOutDate = "2025-08-" + String.format(Locale.getDefault(), "%02d", outDay);

                group.put("checkInDate", checkInDate);
                group.put("checkOutDate", checkOutDate);
                group.put("groupId", tourId + "_" + checkInDate);
                group.put("groupStatus", "waiting");
                group.put("currentVisitors", 0);
                scheduledDates.add(group);
            }

            tour.put("scheduledDates", scheduledDates);

            db.collection("tours").document(tourId)
                    .set(tour)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Tour " + tourId + " added", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

}
