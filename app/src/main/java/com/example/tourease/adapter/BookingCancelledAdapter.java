package com.example.tourease.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.activities.HotalDetailActivity;
import com.example.tourease.activities.HotelTicketActivity;
import com.example.tourease.activities.TourDetailActivity;
import com.example.tourease.activities.TourTicketActivity;
import com.example.tourease.model.BookingItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class BookingCancelledAdapter extends RecyclerView.Adapter<BookingCancelledAdapter.ViewHolder> {
    private final Context context;

    private final List<BookingItem> cancelledList;

    public BookingCancelledAdapter(Context context, List<BookingItem> cancelledList) {
        this.context = context;
        this.cancelledList = cancelledList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingItem item = cancelledList.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvLocation.setText(item.getLocation());
        holder.tvStatus.setText(item.getStatus()+"❌");
        holder.tvDates.setText(item.getCheckIn() + " -> " + item.getCheckOut());
        holder.tvSource.setText(item.getSource().equals("tour") ? "Tour" : "Hotel");
holder.buttonContainer.setVisibility(View.GONE);
holder.tvStatusDetail.setVisibility(View.VISIBLE);
        holder.tvStatusDetail.setBackgroundColor(ContextCompat.getColor(context, R.color.red));

        Drawable drawable = ContextCompat.getDrawable(context, R.drawable.ic_info);
        if (drawable != null) {
            drawable.setTint(ContextCompat.getColor(context, R.color.secondry2));
            holder.tvStatusDetail.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);

        }
        holder.tvStatusDetail.setText(" You Cancaled this booking ");



    }

    @Override
    public int getItemCount() {
        return cancelledList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvLocation, tvDates,  tvStatus,tvSource,tvStatusDetail;
        LinearLayout buttonContainer;
        Button viewTicketBtn,btnCancel;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvDates = itemView.findViewById(R.id.tv_dates);
            viewTicketBtn = itemView.findViewById(R.id.btnViewTicket);
            btnCancel = itemView.findViewById(R.id.btnCancel);
tvStatusDetail= itemView.findViewById(R.id.status_detail);
            tvSource = itemView.findViewById(R.id.tv_source);

//
            buttonContainer = itemView.findViewById(R.id.buttonContainer);
        }
    }
}
