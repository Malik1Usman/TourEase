package com.example.tourease.adapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.example.tourease.activities.HotelTicketActivity;
import com.example.tourease.activities.TourTicketActivity;
import com.example.tourease.model.BookingItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.List;
public class BookingWaitingAdapter extends RecyclerView.Adapter<BookingWaitingAdapter.ViewHolder> {

    private final Context context;
    private final List<BookingItem> waitingList;

    public BookingWaitingAdapter(Context context, List<BookingItem> waitingList) {
        this.context = context;
        this.waitingList = waitingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingItem item = waitingList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvLocation.setText(item.getLocation());

        holder.tvDates.setText(item.getCheckIn() + " to " + item.getCheckOut());
        holder.tvStatus.setText(item.getStatus()+"⏳");
//holder.tvPrice.setText("Total:" +item.getSubtotal()+item.getSource());
        holder.tvSource.setText("hotel".equals(item.getSource()) ? "Hotel" : "Tour");


        Glide.with(context)
                .load(item.getImage())
                .placeholder(R.drawable.bg1)
                .into(holder.imgBooking);
        // Inside onBindViewHolder
        Date bookingTime = item.getTimestamp(); // Booking timestamp
        long currentTime = System.currentTimeMillis();
        long diffInMillis = currentTime - bookingTime.getTime();
        long hoursPassed = diffInMillis / (1000 * 60 * 60);

        if (hoursPassed >= 24) {
            holder.btnCancel.setVisibility(View.GONE);
        } else {
            holder.btnCancel.setVisibility(View.VISIBLE);
        }

// Cancel button logic
        holder.btnCancel.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Cancel Booking")
                    .setMessage("Are you sure you want to cancel this booking and get refund?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        triggerRefund(item.getStripeCustomerId(), item.getPrice(), item.getId(), item.getUserId(), position);
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        holder.btnViewTicket.setOnClickListener(v -> {
            String source = item.getSource(); // "tour" or "hotel"

            if (source == null || source.isEmpty()) {
                Toast.makeText(context, "source missing", Toast.LENGTH_SHORT).show();
                return;
            }
            String itemId = source.equals("tour") ? item.getTourId() : item.getHotelId();

            if (itemId == null || itemId.isEmpty()) {
                Toast.makeText(context, "Item ID missing", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseFirestore.getInstance()
                    .collection(source.equals("tour") ? "tours" : "hotels")
                    .document(itemId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Intent intent  ; // shared activity
                            if ("tour".equals(item.getSource())) {
                                intent = new Intent(context, TourTicketActivity.class);
                                intent.putExtra("tourId", item.getTourId());
                                intent.putExtra("title", item.getTitle());
                                intent.putExtra("location", item.getLocation());
                                intent.putExtra("checkIn", item.getCheckIn());
                                intent.putExtra("checkOut", item.getCheckOut());
                                intent.putExtra("groupId", item.getGroupId());
                                intent.putExtra("source", "tour");


                            } else {
                                intent = new Intent(context, HotelTicketActivity.class);
                                intent.putExtra("bookingId", item.getId());  // pass only bookingId
                                intent.putExtra("source", "hotel");

                            }

//                            intent.putExtra("type", source); // "tour" or "hotel"
//                            intent.putExtra("title", documentSnapshot.getString("title"));
//                            intent.putExtra("location", documentSnapshot.getString("location"));
//                            intent.putExtra("image", documentSnapshot.getString("image"));
////                            intent.putExtra("price", documentSnapshot.getDouble("price"));
//                            intent.putExtra("rating", documentSnapshot.getDouble("rating"));
//                            intent.putExtra("visitors", documentSnapshot.getLong("visitors"));
//                            intent.putExtra("days", documentSnapshot.getLong("days"));
//                            intent.putExtra("description", documentSnapshot.getString("description"));
//                            intent.putExtra("map", documentSnapshot.getString("map"));
//                            intent.putExtra("preview", documentSnapshot.getString("preview"));
//                            intent.putExtra("bookingId", item.getId());
//                            intent.putExtra("title", item.getTitle());
//                            intent.putExtra("location", item.getLocation());
//                            intent.putExtra("checkInDate", item.getCheckIn());
//                            intent.putExtra("checkOutDate", item.getCheckOut());
//                            intent.putExtra("image", item.getImage());
//                            intent.putExtra("rating", item.getRating());
//                            intent.putExtra("price", item.getPrice());
//                            intent.putExtra("source", item.getSource());
//                            intent.putExtra("numOfRooms", item.getNumOfRooms());


                            context.startActivity(intent);
                        } else {
                            Toast.makeText(context, "Item not found!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(context, "Failed to load: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });



    }
    private void triggerRefund(String paymentIntentId, double price, String bookingId, String userId, int position) {
        new Thread(() -> {
            try {
                java.net.URL url = new java.net.URL("https://stripe-backend-production-896c.up.railway.app/refund-booking");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                int amountInPaise = (int) (price * 100);  // Convert rupees to paise

                org.json.JSONObject jsonRequest = new org.json.JSONObject();
                jsonRequest.put("bookingId", bookingId);
                jsonRequest.put("userId", userId);


                java.io.OutputStreamWriter writer = new java.io.OutputStreamWriter(conn.getOutputStream());
                writer.write(jsonRequest.toString());
                writer.flush();
                writer.close();

                java.util.Scanner scanner = new java.util.Scanner(conn.getInputStream());
                StringBuilder response = new StringBuilder();
                while (scanner.hasNext()) {
                    response.append(scanner.nextLine());
                }
                scanner.close();

                org.json.JSONObject result = new org.json.JSONObject(response.toString());
                boolean success = result.optBoolean("success");

                ((android.app.Activity) context).runOnUiThread(() -> {
                    if (success) {
                        cancelBookingAfterRefund(bookingId, userId, position);
                        Toast.makeText(context, "Refund Successful. Booking Cancelled.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Refund failed: " + result.optString("error"), Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                ((android.app.Activity) context).runOnUiThread(() ->
                        Toast.makeText(context, "Refund error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void cancelBookingAfterRefund(String bookingId, String userId, int position) {
        BookingItem item = waitingList.get(position);

        FirebaseFirestore.getInstance()
                .collection("bookings")
                .document(bookingId)
                .update("status", "cancelled")
                .addOnSuccessListener(unused -> {
                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(userId)
                            .collection("bookings")
                            .document(bookingId)
                            .update("status", "cancelled")
                            .addOnSuccessListener(aVoid -> {
                                item.setStatus("cancelled");
                                notifyItemChanged(position);
                            });
                });
    }


    @Override
    public int getItemCount() {
        return waitingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBooking;
        TextView tvTitle, tvLocation, tvDates, tvPrice,tvStatus , tvSource; ;
        Button btnViewTicket, btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBooking = itemView.findViewById(R.id.img_booking);
            tvStatus=itemView.findViewById(R.id.tv_status);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvDates = itemView.findViewById(R.id.tv_dates);
            tvPrice = itemView.findViewById(R.id.tv_price);
            btnViewTicket = itemView.findViewById(R.id.btnViewTicket);

            tvSource = itemView.findViewById(R.id.tv_source);

            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }

}
