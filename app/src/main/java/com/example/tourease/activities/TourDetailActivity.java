package com.example.tourease.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
//import com.example.tourease.adapter.ImageAdapter;
import com.example.tourease.adapter.PreviewImageAdapter;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class TourDetailActivity extends AppCompatActivity {



    double priceperperson;
    ImageView imgBackground;
    TextView tvTitle, tvLocation, tvDate, tvRating, tvPricePerPerson, tvVisitors,tvFacilities, tvDays, tvDescription;

    RecyclerView rvPreviewImages;
    ArrayList<String> previewImageList = new ArrayList<>();
    PreviewImageAdapter previewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.white)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_tour_detail);


        Button btnBookNow = findViewById(R.id.btnBookNow);
        WebView mapWebView = findViewById(R.id.webViewMap);
        imgBackground = findViewById(R.id.imgBackground);
        tvTitle = findViewById(R.id.tvTitle);
        tvLocation = findViewById(R.id.tvLocation);
        tvRating = findViewById(R.id.tvtourRating);
//        tvPrice = findViewById(R.id.tvPrice);
        tvVisitors = findViewById(R.id.tvVisitors);
        tvFacilities=findViewById(R.id.facilities);
        tvDays = findViewById(R.id.tvDays);
        tvPricePerPerson=findViewById(R.id.tvPricePerPerson);
tvDescription=findViewById(R.id.description);
        rvPreviewImages = findViewById(R.id.rvPreviewImages);
        // your list
        previewAdapter = new PreviewImageAdapter(this, previewImageList);
        rvPreviewImages.setLayoutManager(new GridLayoutManager(this, 3));
        rvPreviewImages.setAdapter(previewAdapter);

        Intent intent = getIntent();
        String tourId = intent.getStringExtra("tourId");
        String title = intent.getStringExtra("title");
        String location = intent.getStringExtra("location");
        String date = intent.getStringExtra("date");
        double rating = intent.getDoubleExtra("rating", 0);
        double price = intent.getDoubleExtra("price",0);
       priceperperson = intent.getDoubleExtra("priceperperson",0);
        long visitors = intent.getLongExtra("visitors", 0);
        int days = intent.getIntExtra("days", 0);
        String description= intent.getStringExtra("description");
        String imageUrl = intent.getStringExtra("image");

        String mapUrl = "https://www.google.com/maps?q=" + Uri.encode(location);


        mapWebView.getSettings().setJavaScriptEnabled(true);
        mapWebView.getSettings().setDomStorageEnabled(true);
        mapWebView.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        mapWebView.loadUrl(mapUrl);
        tvTitle.setText(title);
        tvLocation.setText(location);
        tvRating.setText(rating+" ⭐");
        tvFacilities.setText("Transportation (AC Van/Bus/Car)\n" +
                "\n" +
                "Hotel Accommodation\n" +
                "\n" +
                "Tour Guide\n" +
                "\n" +
                "Daily Breakfast & Dinner\n" +
                "\n" +
                "Sightseeing Activities\n" +
                "\n" +
                "Entry Tickets (to forts, museums, etc.)\n" +
                "\n" +
                "Camping & Bonfire (if applicable)\n" +
                "\n" +
                "Photography Stopovers\n" +
                "\n" +
                "Hiking/Trekking (optional)\n" +
                "\n" +
                "First Aid & Safety Kit\n" +
                "\n" +
                "Travel Insurance (if applicable)\n" +
                "\n");
//        tvPrice.setText("Price: Rs " + price);
//        tvDescription.setText(description);
        tvVisitors.setText(String.valueOf(visitors));
        tvDays.setText(days + " days");
tvPricePerPerson.setText("Rs."+priceperperson);

        // Load image from URL using Glide
        Glide.with(this).load(imageUrl).into(imgBackground);

        btnBookNow.setOnClickListener(v -> {
            Intent moveintent = new Intent(TourDetailActivity.this, TourBookingActivity.class);

            // Pass tour/hotel details
            moveintent.putExtra("title", getIntent().getStringExtra("title"));
            moveintent.putExtra("location", getIntent().getStringExtra("location"));
            moveintent.putExtra("date", getIntent().getStringExtra("date"));
            moveintent.putExtra("price", getIntent().getDoubleExtra("price",0));
            moveintent.putExtra("image", getIntent().getStringExtra("image")); // fallback image
            moveintent.putExtra("priceperperson", getIntent().getDoubleExtra("priceperperson",0.0)); // fallback image
            moveintent.putExtra("tourId", getIntent().getStringExtra("tourId")); // fallback image

            // You can also pass other optional fields if needed
            moveintent.putExtra("rating", getIntent().getDoubleExtra("rating", 0));
            moveintent.putExtra("visitors", getIntent().getLongExtra("visitors", 0));
            moveintent.putExtra("days", getIntent().getIntExtra("days", 0));


            startActivity(moveintent);
        });
        loadPreviewImages(tourId);



//        ImageAdapter adapter = new ImageAdapter(this, previewImages);
//        gridView.setAdapter(adapter);
//        setupPreviewImages();
    }

    private void loadPreviewImages(String tourId) {
        if (tourId == null) {

                Toast.makeText(this, "Tour ID is missing", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseFirestore.getInstance()
                    .collection("tours")
                    .document(tourId)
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
                            Toast.makeText(this, "Tour not found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error loading images: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

    }
//    private void setupPreviewImages() {
//        // ✅ Add dummy image URLs or from Firebase/Intent
//        previewImageList.add("https://picsum.photos/id/1011/300/200");
//        previewImageList.add("https://picsum.photos/id/1012/300/200");
//        previewImageList.add("https://picsum.photos/id/1013/300/200");
//        previewImageList.add("https://picsum.photos/id/1015/300/200");
//        previewImageList.add("https://picsum.photos/id/1016/300/200");
//        previewImageList.add("https://picsum.photos/id/1018/300/200");
//        previewImageList.add("https://picsum.photos/id/1021/300/200");
//        previewImageList.add("https://picsum.photos/id/1022/300/200");
//        previewImageList.add("https://picsum.photos/id/1023/300/200");
//        previewImageList.add("https://picsum.photos/id/1024/300/200");
//
//        previewAdapter = new PreviewImageAdapter(this, previewImageList);
//        rvPreviewImages.setLayoutManager(new GridLayoutManager(this, 3)); // 3 columns
//        rvPreviewImages.setAdapter(previewAdapter);
//    }
}
