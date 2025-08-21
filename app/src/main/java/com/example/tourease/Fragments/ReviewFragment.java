package com.example.tourease.Fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tourease.R;
import com.example.tourease.adapter.AppReviewAdapter;
import com.example.tourease.model.AppReview;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReviewFragment extends Fragment {

    private RecyclerView recyclerView;
    private Button btnGiveAppReview;
    private List<AppReview> appReviewList = new ArrayList<>();
    private AppReviewAdapter adapter;
    public ReviewFragment() {
        // Required empty public constructor
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_review, container, false);

        recyclerView = view.findViewById(R.id.reviewRecyclerView);
        btnGiveAppReview = view.findViewById(R.id.btnGiveAppReview);
        btnGiveAppReview.setVisibility(View.GONE); // Default invisible


        adapter = new AppReviewAdapter(appReviewList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        loadAllAppReviews();

        String userId = FirebaseAuth.getInstance().getUid();
        FirebaseFirestore.getInstance().collection("app_reviews")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        btnGiveAppReview.setVisibility(View.VISIBLE);
                    } else {
                        btnGiveAppReview.setVisibility(View.GONE);
                    }
                });
        btnGiveAppReview.setOnClickListener(v -> {
            showAppReviewDialog();
        });

        return view;
    }

    private void loadAllAppReviews() {
        FirebaseFirestore.getInstance().collection("app_reviews")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    appReviewList.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        AppReview review = doc.toObject(AppReview.class);
                        if (review != null) {
                            fetchUserDetails(review);
                        }
                    }
                });
    }


    private void fetchUserDetails(AppReview review) {
        FirebaseFirestore.getInstance().collection("users")
                .document(review.getUserId())
                .get()
                .addOnSuccessListener(userDoc -> {
                    if (userDoc.exists()) {
                        review.setUserName(userDoc.getString("name"));
                        review.setUserImageUrl(userDoc.getString("profileImage"));
                    } else {
                        review.setUserName("Anonymous");
                    }
                    appReviewList.add(review);
                    adapter.notifyDataSetChanged();
                });
    }
    private void showAppReviewDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_app_review, null);

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        EditText etComment = view.findViewById(R.id.etComment);
        Button btnSubmit = view.findViewById(R.id.btnSubmit);
        TextView tvCharCount = view.findViewById(R.id.tvCharCount);
        CheckBox cbDontAskAgain = view.findViewById(R.id.cbDontAskAgain);
        TextView btnCancel = view.findViewById(R.id.btnCancel);

        etComment.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText(s.length() + "/150");
            }
            public void afterTextChanged(Editable s) {}
        });

        builder.setView(view);
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.show();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comment = etComment.getText().toString().trim();

            if (rating == 0 || comment.length() < 10) {
                Toast.makeText(getContext(), "Please provide at least 10 characters and a rating", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = FirebaseAuth.getInstance().getUid();
            Map<String, Object> reviewMap = new HashMap<>();
            reviewMap.put("userId", userId);
            reviewMap.put("rating", rating);
            reviewMap.put("comment", comment);
            reviewMap.put("timestamp", new Date());

            FirebaseFirestore.getInstance().collection("app_reviews")
                    .add(reviewMap)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(getContext(), "Thanks for your review!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        btnGiveAppReview.setVisibility(View.GONE);  // Hide button after review
                        loadAllAppReviews(); // Refresh list
                    });
        });
    }

}
