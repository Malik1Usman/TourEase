package com.example.tourease.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.example.tourease.activities.HotelTicketActivity;
import com.example.tourease.activities.TourDetailActivity;
import com.example.tourease.activities.TourTicketActivity;
import com.example.tourease.model.BookingItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class OngoingBookingAdapter extends RecyclerView.Adapter<OngoingBookingAdapter.ViewHolder> {

    private final Context context;
    private final List<BookingItem> ongoingList;

    public OngoingBookingAdapter(Context context, List<BookingItem> ongoingList) {
        this.context = context;
        this.ongoingList = ongoingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingItem item = ongoingList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvLocation.setText(item.getLocation());

        holder.tvDates.setText(item.getCheckIn() + " to " + item.getCheckOut());
        holder.tvStatus.setText(item.getStatus()+"⏳");
//holder.tvPrice.setText("Total:" +item.getSubtotal()+item.getSource());
        holder.tvSource.setText(item.getSource().equals("hotel") ? "Hotel" : "Tour");

        Glide.with(context)
                .load(item.getImage())
                .placeholder(R.drawable.bg1)
                .into(holder.imgBooking);

        // Handle Cancel button
       holder.btnCancel.setVisibility(View.GONE);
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




    @Override
    public int getItemCount() {
        return ongoingList.size();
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
