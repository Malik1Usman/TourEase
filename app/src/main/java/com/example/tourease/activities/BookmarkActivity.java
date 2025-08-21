package com.example.tourease.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.HotelAdapter;
import com.example.tourease.adapter.TourAdapter;
import com.example.tourease.model.HotelItem;
import com.example.tourease.model.TourItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class BookmarkActivity extends AppCompatActivity {

    RecyclerView rvTours, rvHotels;
    TourAdapter tourAdapter;
    HotelAdapter hotelAdapter;
    TextView tvNoTours, tvNoHotels;
    TextView hotelCountText, tourCountText;

    ArrayList<TourItem> tourList = new ArrayList<>();
    ArrayList<HotelItem> hotelList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmark);

        ImageView backArrow = findViewById(R.id.backArrow);
        rvTours = findViewById(R.id.rvBookmarkedTours);
        rvHotels = findViewById(R.id.rvBookmarkedHotels);
        tvNoTours = findViewById(R.id.tvNoBookmarkedTours);
        tvNoHotels = findViewById(R.id.tvNoBookmarkedHotels);

        hotelCountText = findViewById(R.id.hotelcount);
        tourCountText = findViewById(R.id.tourcount);

        tourAdapter = new TourAdapter(this, tourList);
        hotelAdapter = new HotelAdapter(this, hotelList);

        rvTours.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvHotels.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        rvTours.setAdapter(tourAdapter);
        rvHotels.setAdapter(hotelAdapter);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users")
                .document(user.getUid())
                .collection("bookmarks")
                .addSnapshotListener((snapshot, error) -> {
                    tourList.clear();
                    hotelList.clear();

                    if (error != null || snapshot == null) {
                        Log.e("BOOKMARK_DEBUG", "Error: " + (error != null ? error.getMessage() : "Snapshot null"));
                        tvNoTours.setVisibility(View.VISIBLE);
                        tvNoHotels.setVisibility(View.VISIBLE);
                        return;
                    }

                    if (snapshot.isEmpty()) {
                        tvNoTours.setVisibility(View.VISIBLE);
                        tvNoHotels.setVisibility(View.VISIBLE);
                        tourAdapter.updateList(tourList);
                        hotelAdapter.updateList(hotelList);
                        hotelCountText.setText("0");
                        tourCountText.setText("0");
                        return;
                    }

                    ArrayList<String> tourIds = new ArrayList<>();
                    ArrayList<String> hotelIds = new ArrayList<>();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        String id = doc.getId();
                        String type = doc.getString("type");
                        Log.d("BOOKMARK_DEBUG", "Bookmark entry -> id: " + id + ", type: " + type);

                        if ("tour".equals(type)) tourIds.add(id);
                        else if ("hotel".equals(type)) hotelIds.add(id);
                    }

                    // Update counts in badge TextViews
                    hotelCountText.setText(String.valueOf(hotelIds.size()));
                    tourCountText.setText(String.valueOf(tourIds.size()));

                    // Load bookmarked tours
                    for (String tourId : tourIds) {
                        db.collection("tours").document(tourId)
                                .get()
                                .addOnSuccessListener(tourSnap -> {
                                    if (tourSnap.exists()) {
                                        TourItem item = tourSnap.toObject(TourItem.class);
                                        item.setKey(tourSnap.getId());
                                        tourList.add(item);
                                        Log.d("BOOKMARK_DEBUG", "Loaded tour: " + item.getTitle());
                                    }
                                    tourAdapter.updateList(tourList);
                                    tvNoTours.setVisibility(tourList.isEmpty() ? View.VISIBLE : View.GONE);
                                });
                    }

                    // Load bookmarked hotels
                    for (String hotelId : hotelIds) {
                        db.collection("hotels").document(hotelId)
                                .get()
                                .addOnSuccessListener(hotelSnap -> {
                                    if (hotelSnap.exists()) {
                                        HotelItem item = hotelSnap.toObject(HotelItem.class);
                                        item.setKey(hotelSnap.getId());
                                        hotelList.add(item);
                                        Log.d("BOOKMARK_DEBUG", "Loaded hotel: " + item.getTitle());
                                    }
                                    hotelAdapter.updateList(hotelList);
                                    tvNoHotels.setVisibility(hotelList.isEmpty() ? View.VISIBLE : View.GONE);
                                });
                    }
                });

        backArrow.setOnClickListener(view -> onBackPressed());
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
