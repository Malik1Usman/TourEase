package com.example.tourease.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.ScaleAnimation;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.example.tourease.activities.HotalDetailActivity;
import com.example.tourease.model.HotelItem;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {

    Context context;
    List<HotelItem> list;
    private int lastPosition = -1;
    private int lastAnimatedPosition = -1;

    public HotelAdapter(Context context, ArrayList<HotelItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HotelViewHolder(LayoutInflater.from(context).inflate(R.layout.item_vertical_home, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        HotelItem item = list.get(position);

        Glide.with(context).load(item.getImageUrl()).into(holder.img);

        // Trim title if too long
        String fullTitle = item.getTitle();
        String shortTitle = fullTitle.length() > 12 ? fullTitle.substring(0, 12) + "..." : fullTitle;
        holder.title.setText(shortTitle);

        // Trim location if too long
        String fullLocation = item.getLocation();
        String shortLocation = fullLocation.length() > 10 ? fullLocation.substring(0, 10) + "..." : fullLocation;
        holder.location.setText(shortLocation);

        holder.tvPrice.setText("Rs " + item.getPrice());

        String formattedRating = String.format(Locale.getDefault(), "%.1f", item.getRating());
        holder.ratingText.setText(formattedRating + " ⭐");

        // Bookmark Icon
        if (item.isCheckFavorite()) {
            holder.bookmark.setImageResource(R.drawable.ic_bookmark);
            holder.bookmark.setColorFilter(ContextCompat.getColor(context, R.color.primary));
        } else {
            holder.bookmark.setImageResource(R.drawable.ic_bookmark_border);
            holder.bookmark.setColorFilter(ContextCompat.getColor(context, R.color.secondry2));
        }

        // Bookmark Click
        holder.bookmark.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                String uid = user.getUid();
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                DocumentReference tourRef = db.collection("hotels").document(item.getKey());
                DocumentReference userBookmarkRef = db
                        .collection("users")
                        .document(uid)
                        .collection("bookmarks")
                        .document(item.getKey());

                if (item.isCheckFavorite()) {
                    userBookmarkRef.delete();
                    tourRef.update("checkFavorite", false);
                    item.setCheckFavorite(false);
                } else {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", item.getKey());
                    map.put("type", "hotel");
                    map.put("timestamp", FieldValue.serverTimestamp());

                    userBookmarkRef.set(map);
                    tourRef.update("checkFavorite", true);
                    item.setCheckFavorite(true);
                }

                notifyItemChanged(holder.getAdapterPosition());
            }
        });

        // On Click to Detail
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, HotalDetailActivity.class);
            intent.putExtra("hotelId", item.getKey());
            intent.putExtra("packageId", "tour_hunza02");
            intent.putExtra("type", "hotel");
            intent.putExtra("title", item.getTitle());
            intent.putExtra("location", item.getLocation());
            intent.putExtra("date", item.getDate());
            intent.putExtra("rating", item.getRating());
            intent.putExtra("price", item.getPrice());
            intent.putExtra("visitors", item.getVisitors());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("image", item.getImageUrl());
            intent.putExtra("MapUrl", item.getMapUrl());

            context.startActivity(intent);
        });

        // Animate Item Entry
        animateItem(holder.itemView);
    }

    private void animateItem(View view) {
        view.setScaleX(0.6f);
        view.setScaleY(0.6f);
        view.setTranslationZ(0f);

        view.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .translationZ(18f)  // more elevation
                .setDuration(400)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull HotelViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
        // Reset view state
        holder.itemView.animate().cancel();
        holder.itemView.setScaleX(1f);
        holder.itemView.setScaleY(1f);
        holder.itemView.setTranslationZ(0f);
    }




    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class HotelViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView img;
        TextView title, location, ratingText, tvPrice;
        ImageButton bookmark;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgHotel);
            title = itemView.findViewById(R.id.tvHotelTitle);
            location = itemView.findViewById(R.id.tvHotelLocation);
            bookmark = itemView.findViewById(R.id.btnHotalBookmark);
            ratingText = itemView.findViewById(R.id.tvRating);
            tvPrice = itemView.findViewById(R.id.tv_HotelPrice);
        }
    }

    public void updateList(List<HotelItem> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }





}
