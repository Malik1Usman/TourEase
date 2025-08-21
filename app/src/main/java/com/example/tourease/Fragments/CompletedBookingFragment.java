package com.example.tourease.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.BookingCancelledAdapter;
import com.example.tourease.adapter.BookingCompletedAdapter;
import com.example.tourease.model.BookingItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;

public class CompletedBookingFragment extends Fragment {

    private TextView tvBookingStatus;
    private RecyclerView bookingRecycler;
    private BookingCompletedAdapter bookingAdapter;
    private final ArrayList<BookingItem> completedList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking_list, container, false);



        bookingRecycler = view.findViewById(R.id.bookingRecycler);
        bookingRecycler.setLayoutManager(new LinearLayoutManager(getContext()));

        bookingAdapter = new BookingCompletedAdapter(getContext(), completedList);
        bookingRecycler.setAdapter(bookingAdapter);

        loadCompletedBookings();

        return view;
    }

    private void loadCompletedBookings() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .collection("bookings")
                .whereEqualTo("status", "completed")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    completedList.clear();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        BookingItem item = doc.toObject(BookingItem.class);
                        if (item != null) {
                            item.setId(doc.getId());
                            item.setSource(doc.getString("source")); // Ensure source is set
                            completedList.add(item);
                        }
                    }

                    bookingAdapter.notifyDataSetChanged();
                });
    }
}
