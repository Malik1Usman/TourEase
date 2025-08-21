package com.example.tourease.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.example.tourease.activities.HotelTicketActivity;
import com.example.tourease.activities.TourTicketActivity;
import com.example.tourease.model.BookingItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private final Context context;
    private final List<BookingItem> list;
 // "hotel" or "tour"

    public BookingAdapter(Context context, List<BookingItem> list) {
        this.context = context;
        this.list = list;

    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingItem item = list.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvLocation.setText(item.getLocation());
        String dateInfo = "Check-in: " + item.getCheckIn() + " | Check-out: " + item.getCheckOut();
        holder.tvDates.setText(dateInfo);
        holder.tvStatus.setText(item.getStatus());


        Glide.with(context)
                .load(item.getImage())
                .placeholder(R.drawable.bg1)
                .into(holder.imgBooking);

        holder.btnViewTicket.setOnClickListener(v -> {
            Intent intent;
            if ("hotel".equals(item.getSource())) {
                intent = new Intent(context, HotelTicketActivity.class);
            } else {
                intent = new Intent(context, TourTicketActivity.class);
            }
            intent.putExtra("bookingId", item.getBookingId());
            intent.putExtra("title", item.getTitle());
            intent.putExtra("location", item.getLocation());
            intent.putExtra("checkInDate", item.getCheckIn());
            intent.putExtra("checkOutDate", item.getCheckOut());
            intent.putExtra("image", item.getImage());
            intent.putExtra("price", item.getPrice());
            intent.putExtra("source", item.getSource());
            intent.putExtra("getId", item.getId());

            context.startActivity(intent);
        });
        holder.btnCancel.setOnClickListener(v -> cancelBooking(item.getId(), position));
    }

    private void cancelBooking(String bookingId, int position) {
        FirebaseFirestore.getInstance()
                .collection("bookings")
                .document(bookingId)
                .update("status", "cancelled")
                .addOnSuccessListener(unused -> {
                    list.get(position).setStatus("cancelled");
                    notifyItemChanged(position);
                    Toast.makeText(context, "Booking Cancelled", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Failed to cancel booking", Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class BookingViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBooking;
        TextView tvTitle, tvLocation, tvDates, tvPrice,tvStatus;
        Button btnViewTicket, btnCancel;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBooking = itemView.findViewById(R.id.img_booking);
            tvStatus=itemView.findViewById(R.id.tv_status);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvDates = itemView.findViewById(R.id.tv_dates);
            tvPrice = itemView.findViewById(R.id.tv_price);
            btnViewTicket = itemView.findViewById(R.id.btnViewTicket);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }

}
