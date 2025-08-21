package com.example.tourease.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.ReviewAdapter;
import com.example.tourease.model.Review;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ReviewActivity extends AppCompatActivity {

    List<Review> reviewList = new ArrayList<>();
    ReviewAdapter reviewAdapter;
    RecyclerView reviewRecyclerView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        reviewRecyclerView = findViewById(R.id.reviewRecyclerView);
        reviewAdapter = new ReviewAdapter(reviewList);
        reviewRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewRecyclerView.setAdapter(reviewAdapter);
        Button btnGiveReview = findViewById(R.id.btnGiveReview);
        btnGiveReview.setOnClickListener(v -> {
            String currentPackageId = getIntent().getStringExtra("packageId"); // passed via Intent
//            showReviewDialog(currentPackageId);
        });

    }
//    private void showReviewDialog(String packageId) {
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        View view = LayoutInflater.from(this).inflate(R.layout.dialog_review, null);
//        builder.setView(view);
//        AlertDialog dialog = builder.create();
//
//        SeekBar seekBar = view.findViewById(R.id.seekBarRating);
//        TextView tvRatingValue = view.findViewById(R.id.tvRatingValue);
//        EditText etReview = view.findViewById(R.id.etReview);
//        Button btnSubmit = view.findViewById(R.id.btnSubmitReview);
//
//        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                float rating = progress / 10f;
//                tvRatingValue.setText("Rating: " + rating);
//            }
//            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
//            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
//        });

//        btnSubmit.setOnClickListener(v -> {
//            float rating = seekBar.getProgress() / 10f;
//            String reviewText = etReview.getText().toString();
//
//            saveReviewLocally(packageId, rating, reviewText);
//
//            dialog.dismiss();
//        });
//
//        dialog.show();
//    }
//    private void saveReviewLocally(String packageId, float rating, String reviewText) {
//        Review review = new Review(reviewText, rating);
//        reviewList.add(0, review); // add to top
//        reviewAdapter.notifyItemInserted(0);
//        Toast.makeText(this, "Review saved locally!", Toast.LENGTH_SHORT).show();
//    }
}
