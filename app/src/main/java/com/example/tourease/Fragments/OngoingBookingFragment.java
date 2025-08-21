package com.example.tourease.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.OngoingBookingAdapter;
import com.example.tourease.model.BookingItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
public class OngoingBookingFragment extends Fragment {

    private TextView tvBookingStatus;
    private RecyclerView bookingRecycler;
    private OngoingBookingAdapter bookingAdapter;
    private final ArrayList<BookingItem> allBookings = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking_list, container, false);

        // UI

        bookingRecycler = view.findViewById(R.id.bookingRecycler);
        bookingRecycler.setLayoutManager(new LinearLayoutManager(getContext()));

        bookingAdapter = new OngoingBookingAdapter(getContext(), allBookings);
        bookingRecycler.setAdapter(bookingAdapter);

        loadUserBookings();

        return view;
    }

    private void loadUserBookings() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("bookings")
                .whereEqualTo("status", "ongoing")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    allBookings.clear();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        BookingItem item = doc.toObject(BookingItem.class);
                        if (item != null) {
                            item.setId(doc.getId());

                            // Auto-complete if expired
                            try {
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                Date checkOutDate = sdf.parse(item.getCheckOut());
                                Date today = new Date();

                                if (checkOutDate != null && checkOutDate.before(today)) {
                                    FirebaseFirestore.getInstance()
                                            .collection("users")
                                            .document(user.getUid())
                                            .collection("bookings")
                                            .document(item.getId())
                                            .update("status", "completed");

                                    FirebaseFirestore.getInstance()
                                            .collection("bookings")
                                            .document(item.getId())
                                            .update("status", "completed");

                                    continue;
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            allBookings.add(item);
                        }
                    }

                    bookingAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to load bookings: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
