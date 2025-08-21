package com.example.tourease.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.BookingWaitingAdapter;
import com.example.tourease.model.BookingItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WaitingBookingFragment extends Fragment {

    private RecyclerView bookingRecycler;
    private BookingWaitingAdapter bookingAdapter;
    private final ArrayList<BookingItem> waitingList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking_list, container, false);

        bookingRecycler = view.findViewById(R.id.bookingRecycler);
        bookingRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        bookingAdapter = new BookingWaitingAdapter(getContext(), waitingList);
        bookingRecycler.setAdapter(bookingAdapter);

        loadWaitingBookings();
        return view;
    }

    private void loadWaitingBookings() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        waitingList.clear();

        db.collection("users")
                .document(user.getUid())
                .collection("bookings")
                .whereEqualTo("status", "waiting")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<DocumentSnapshot> docs = snapshot.getDocuments();
                    if (docs.isEmpty()) {
                        bookingAdapter.notifyDataSetChanged();
                        return;
                    }

                    final int total = docs.size();
                    final int[] done = {0};

                    for (DocumentSnapshot doc : docs) {
                        BookingItem item = doc.toObject(BookingItem.class);
                        if (item == null) {
                            done[0]++;
                            checkDoneAndRefresh(done[0], total);
                            continue;
                        }

                        item.setId(doc.getId());
                        String source = item.getSource();

                        if ("hotel".equals(source)) {
                            waitingList.add(item);
                            done[0]++;
                            checkDoneAndRefresh(done[0], total);
                        } else if ("tour".equals(source)) {
                            db.collection("bookings")
                                    .document(item.getId())
                                    .get()
                                    .addOnSuccessListener(groupDoc -> {
                                        if (groupDoc.exists()) {
                                            item.setTourId(groupDoc.getString("tourId"));
                                            item.setGroupId(groupDoc.getString("groupId"));
                                            item.setCheckIn(groupDoc.getString("checkIn"));
                                            item.setCheckOut(groupDoc.getString("checkOut"));
                                            item.setSource("tour");

                                            if (groupDoc.getTimestamp("timestamp") != null) {
                                                item.setTimestamp(groupDoc.getTimestamp("timestamp").toDate());
                                            }

                                            List<Map<String, Object>> users = (List<Map<String, Object>>) groupDoc.get("users");
                                            if (users != null) {
                                                for (Map<String, Object> userMap : users) {
                                                    if (user.getUid().equals(userMap.get("userId"))) {
                                                        item.setUserId((String) userMap.get("userId"));
                                                        item.setStripeCustomerId((String) userMap.get("stripeCustomerId"));

                                                        if (userMap.get("timestamp") instanceof com.google.firebase.Timestamp) {
                                                            item.setTimestamp(((com.google.firebase.Timestamp) userMap.get("timestamp")).toDate());
                                                        }

                                                        Object priceObj = userMap.get("price");
                                                        if (priceObj instanceof Number) {
                                                            item.setPrice(((Number) priceObj).doubleValue());
                                                        }
                                                        break;
                                                    }
                                                }
                                            }

                                            // Now fetch tour info
                                            String tourId = item.getTourId();
                                            if (tourId != null) {
                                                db.collection("tours")
                                                        .document(tourId)
                                                        .get()
                                                        .addOnSuccessListener(tourDoc -> {
                                                            if (tourDoc.exists()) {
                                                                item.setTitle(tourDoc.getString("title"));
                                                                item.setLocation(tourDoc.getString("location"));
                                                                item.setImage(tourDoc.getString("image"));
                                                            }
                                                            waitingList.add(item);
                                                            done[0]++;
                                                            checkDoneAndRefresh(done[0], total);
                                                        })
                                                        .addOnFailureListener(e -> {
                                                            done[0]++;
                                                            checkDoneAndRefresh(done[0], total);
                                                        });
                                            } else {
                                                waitingList.add(item);
                                                done[0]++;
                                                checkDoneAndRefresh(done[0], total);
                                            }
                                        } else {
                                            done[0]++;
                                            checkDoneAndRefresh(done[0], total);
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        done[0]++;
                                        checkDoneAndRefresh(done[0], total);
                                    });
                        } else {
                            done[0]++;
                            checkDoneAndRefresh(done[0], total);
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to load bookings: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void checkDoneAndRefresh(int done, int total) {
        if (done == total) {
            // Sort by timestamp descending
            waitingList.sort((a, b) -> {
                Date d1 = a.getTimestamp();
                Date d2 = b.getTimestamp();
                if (d1 == null || d2 == null) return 0;
                return d2.compareTo(d1);
            });

            bookingAdapter.notifyDataSetChanged();
        }
    }

}
