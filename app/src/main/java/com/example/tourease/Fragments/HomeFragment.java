package com.example.tourease.Fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.activities.BookmarkActivity;
import com.example.tourease.activities.NotificationActivity;
import com.example.tourease.adapter.HotelAdapter;
import com.example.tourease.adapter.TourAdapter;
import com.example.tourease.model.HotelItem;
import com.example.tourease.model.TourItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    private RecyclerView tourRecyclerView, hotelRecyclerView;
    private EditText searchInput;
    private TextView tvNoResultshotel, tvNoResultstour;

    private final ArrayList<TourItem> tourList = new ArrayList<>();
    private final ArrayList<HotelItem> hotelList = new ArrayList<>();
    private final ArrayList<TourItem> allTours = new ArrayList<>();
    private final ArrayList<HotelItem> allHotels = new ArrayList<>();

    private TourAdapter tourAdapter;
    private HotelAdapter hotelAdapter;
    ImageButton btnToggleSearch;
    RelativeLayout searchContainer;
    LinearLayout searchParent;
    boolean isSearchVisible = false;
    Button btnClearSearch;
    private SharedPreferences prefs;
    private boolean isFirstLoad = true;


    public HomeFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requireActivity().getWindow().setStatusBarColor(ContextCompat.getColor(requireContext(), R.color.white));
            requireActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }


        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize SharedPreferences
        prefs = requireActivity().getSharedPreferences("SearchPrefs", Context.MODE_PRIVATE);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getUid();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        db.collection("bookings")
                .whereEqualTo("userId", userId)
                .whereEqualTo("checkout_date", today)
                .whereEqualTo("reviewed", false)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        String packageId = doc.getString("packageId");
                        String type = doc.getString("type");

                        showReviewDialog(packageId, type, doc.getId());  // <-- Show review input
                    }
                });

        // Initialize views
        searchContainer = view.findViewById(R.id.searchContainer);
        ImageButton notificationBtn = view.findViewById(R.id.notificationbtn);
        TextView usernameText = view.findViewById(R.id.username);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        ImageButton bookmark =view.findViewById(R.id.bookmark);
        btnToggleSearch = view.findViewById(R.id.btnToggleSearch);
        searchParent = view.findViewById(R.id.searchParent);
        ProgressBar progressBar = view.findViewById(R.id.progressBar);

        searchInput = view.findViewById(R.id.etSearch);
        tvNoResultshotel = view.findViewById(R.id.tvNoResultshotel);
        tvNoResultstour = view.findViewById(R.id.tvNoResultstour);
        tourRecyclerView = view.findViewById(R.id.tourRecyclerView);
        hotelRecyclerView = view.findViewById(R.id.hotelRecyclerView);
        ImageButton moveRv = view.findViewById(R.id.moveRv);
        tvNoResultshotel.setVisibility(View.GONE);
        tvNoResultstour.setVisibility(View.GONE);

        // Set up adapters
        tourAdapter = new TourAdapter(getContext(), tourList);
        hotelAdapter = new HotelAdapter(getContext(), hotelList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        hotelRecyclerView.setLayoutManager(layoutManager);
        tourRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));

        tourRecyclerView.setAdapter(tourAdapter);
        hotelRecyclerView.setAdapter(hotelAdapter);


        // Start bounce after layout is complete
        moveRv.setVisibility(View.VISIBLE);

//        moveRv.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
//            @Override
//            public void onGlobalLayout() {
//                moveRv.getViewTreeObserver().removeOnGlobalLayoutListener(this);
//                Log.d("BounceDebug", "Starting bounce animation...");
//                moveRv.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.bounce_loop));
//            }
//        });
//        Animation slideIn = AnimationUtils.loadAnimation(getContext(), R.anim.bounce_right_to_left);
//        moveRv.startAnimation(slideIn);


        hotelRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            private boolean isVisible = false;

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                int firstVisible = layoutManager.findFirstVisibleItemPosition();

                if (firstVisible == 0 && !isVisible) {
                    moveRv.setVisibility(View.VISIBLE);
//                    Animation slideIn = AnimationUtils.loadAnimation(getContext(), R.anim.bounce_right_to_left);
//                    moveRv.startAnimation(slideIn);
                    isVisible = true;
                } else if (firstVisible != 0 && isVisible) {
//                    moveRv.clearAnimation();
                    moveRv.setVisibility(View.GONE);
                    isVisible = false;
                }
            }
        });


        moveRv.setOnClickListener(v -> {
            int current = layoutManager.findFirstVisibleItemPosition();
            hotelRecyclerView.smoothScrollToPosition(current + 1);
        });

        if (user != null) {
            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            String name = snapshot.getString("name");
                            usernameText.setText("Hello, " + name +"\uD83D\uDC4B");
                        }
                    });
        }
        bookmark.setOnClickListener(v -> {
            Intent bookmarkintent = new Intent(getContext(), BookmarkActivity.class);
            startActivity(bookmarkintent);
        });
        notificationBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), NotificationActivity.class); // Replace with correct Activity
            startActivity(intent);
        });

        btnToggleSearch.setOnClickListener(v -> {

            if (searchContainer.getVisibility() == View.GONE) {
                // Show and animate search container
                searchContainer.setVisibility(View.VISIBLE);

                Animation seslideIn = AnimationUtils.loadAnimation(getContext(), R.anim.bounce_fade_in);
                searchContainer.startAnimation(seslideIn);

            } else {
                Animation fadeOut = AnimationUtils.loadAnimation(getContext(), R.anim.bounce_fade_out);

                searchContainer.startAnimation(fadeOut);
                new Handler().postDelayed(() -> searchContainer.setVisibility(View.GONE), 400);

            }
        });

        btnClearSearch = view.findViewById(R.id.btnClearSearch);
//        btnClearSearch.setVisibility(searchInput.getText().toString().isEmpty() ? View.GONE : View.VISIBLE);
        if (searchInput.getText().toString().isEmpty()) {
            Animation seslideIncancal = AnimationUtils.loadAnimation(getContext(), R.anim.bounce_fade_in);
            btnClearSearch.startAnimation(seslideIncancal);
            btnClearSearch.setVisibility(View.GONE);
        } else {
            btnClearSearch.setVisibility(View.VISIBLE);
        }

        btnClearSearch.setOnClickListener(v -> {
            searchInput.setText("");  // Clear text
            searchInput.clearFocus(); // Optional: hide keyboard
        });

        // Restore last search text
        String lastQuery = prefs.getString("last_search", "");
        if (!lastQuery.isEmpty()) {
            searchInput.setText(lastQuery);
        }

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterLists(s.toString());
                saveSearchQuery(s.toString());
                toggleClearButton(s.length() > 0);

            }
        });

        return view;
    }

    private void fetchDataFromFirestore() {
        ProgressBar progressBar = requireView().findViewById(R.id.progressBar);

        if (isFirstLoad) {
            progressBar.setVisibility(View.VISIBLE);
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("tours").get().addOnSuccessListener(snapshot -> {
            allTours.clear();
            for (DocumentSnapshot doc : snapshot) {
                TourItem item = doc.toObject(TourItem.class);
                if (item != null){
                    item.setKey(doc.getId());
                    allTours.add(item);}
            }
            tourList.clear();
            tourList.addAll(allTours);
            filterLists(searchInput.getText().toString());

            db.collection("hotels").get().addOnSuccessListener(snapshot2 -> {
                allHotels.clear();
                for (DocumentSnapshot doc : snapshot2) {
                    HotelItem item = doc.toObject(HotelItem.class);
                    if (item != null) {
                        item.setKey(doc.getId());
                        allHotels.add(item);
                    }}
                hotelList.clear();
                hotelList.addAll(allHotels);
                filterLists(searchInput.getText().toString());

                if (isFirstLoad) {
                    progressBar.setVisibility(View.GONE);
                    isFirstLoad = false; // 🔁 Next time don't show loader
                }

            }).addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
            });

        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
        });
    }

    private void filterLists(String query) {
        String lowerQuery = query.toLowerCase().trim();

        ArrayList<TourItem> filteredTours = new ArrayList<>();
        ArrayList<HotelItem> filteredHotels = new ArrayList<>();

        // Filter Tours
        for (TourItem t : allTours) {
            String title = t.getTitle() != null ? t.getTitle().toLowerCase() : "";
            String location = t.getLocation() != null ? t.getLocation().toLowerCase() : "";

            if (title.contains(lowerQuery) || location.contains(lowerQuery) || lowerQuery.contains("tour")) {
                filteredTours.add(t);
            }
        }

        // Filter Hotels
        for (HotelItem h : allHotels) {
            String title = h.getTitle() != null ? h.getTitle().toLowerCase() : "";
            String location = h.getLocation() != null ? h.getLocation().toLowerCase() : "";

            if (title.contains(lowerQuery) || location.contains(lowerQuery) || lowerQuery.contains("hotel")) {
                filteredHotels.add(h);
            }
        }

        // Update UI
        tourAdapter.updateList(filteredTours);
        hotelAdapter.updateList(filteredHotels);

        tvNoResultstour.setVisibility(filteredTours.isEmpty() ? View.VISIBLE : View.GONE);
        tvNoResultshotel.setVisibility(filteredHotels.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void saveSearchQuery(String query) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("last_search", query);
        editor.apply();
    }
    private void toggleClearButton(boolean show) {
        if (show && btnClearSearch.getVisibility() == View.GONE) {
            btnClearSearch.setAlpha(0f);
            btnClearSearch.setVisibility(View.VISIBLE);
            btnClearSearch.animate().alpha(1f).setDuration(200).start();
        } else if (!show && btnClearSearch.getVisibility() == View.VISIBLE) {
            btnClearSearch.animate().alpha(0f).setDuration(200).withEndAction(() ->
                    btnClearSearch.setVisibility(View.GONE)).start();
        }
    }

    private void showReviewDialog(String packageId, String type, String bookingDocId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection(type.equals("tour") ? "tours" : "hotels")
                .document(packageId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String packageTitle = documentSnapshot.getString("title"); // title field

                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_review, null);

                        TextView tvPackageTitle = view.findViewById(R.id.tvPackageTitle);
                        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
                        EditText edtComment = view.findViewById(R.id.edtComment);
                        Button btnSubmit = view.findViewById(R.id.btnSubmit);

                        tvPackageTitle.setText("Rate your "+packageTitle+"experience");

                        builder.setView(view);
                        AlertDialog dialog = builder.create();
                        dialog.show();

                        btnSubmit.setOnClickListener(v -> {
                            float rating = ratingBar.getRating();
                            String comment = edtComment.getText().toString();
                            String userId = FirebaseAuth.getInstance().getUid();
                            String userName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
                            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                            Map<String, Object> reviewData = new HashMap<>();
                            reviewData.put("userId", userId);
                            reviewData.put("userName", userName);
                            reviewData.put("rating", rating);
                            reviewData.put("comment", comment);
                            reviewData.put("date", today);

                            db.collection(type.equals("tour") ? "tours" : "hotels")
                                    .document(packageId)
                                    .collection("reviews")
                                    .add(reviewData)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(getContext(), "Thanks for your review!", Toast.LENGTH_SHORT).show();

                                        db.collection("bookings")
                                                .document(bookingDocId)
                                                .update("reviewed", true);

                                        dialog.dismiss();
                                    });
                        });
                    }
                });
    }


    @Override
    public void onResume() {
        super.onResume();
        fetchDataFromFirestore(); // ⏎ Load fresh data every time fragment resumes
    }
}
