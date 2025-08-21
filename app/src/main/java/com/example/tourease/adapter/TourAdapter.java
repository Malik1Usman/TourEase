package com.example.tourease.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.tourease.R;
import com.example.tourease.activities.TourDetailActivity;
import com.example.tourease.model.TourItem;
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

public class TourAdapter extends RecyclerView.Adapter<TourAdapter.TourViewHolder> {

    Context context;
    List<TourItem> list;

    public TourAdapter(Context context, ArrayList<TourItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public TourViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new TourViewHolder(LayoutInflater.from(context).inflate(R.layout.hori_recy_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull TourViewHolder holder, int position) {
        TourItem item = list.get(position);

        // ✅ Load image from URL using Glide
        Glide.with(context).load(item.getImageUrl()).diskCacheStrategy(DiskCacheStrategy.ALL).into(holder.img);

        // ✅ Show only title, location, and rating
holder.tvTourPrice.setText("Rs"+item.getPricePerPerson());
        holder.title.setText(item.getTitle());
        holder.location.setText(item.getLocation());
        double rating = item.getRating(); // e.g., 4.3
        String formattedRating = String.format(Locale.getDefault(), "%.1f", rating);
        holder.ratingText.setText(formattedRating+" ⭐");

        if (item.isCheckFavorite()) {
            holder.bookmark.setImageResource(R.drawable.ic_bookmark);
            holder.bookmark.setColorFilter(ContextCompat.getColor(context, R.color.primary));
        } else {
            holder.bookmark.setImageResource(R.drawable.ic_bookmark_border);
            holder.bookmark.setColorFilter(ContextCompat.getColor(context, R.color.secondry2));
        }
        holder.bookmark.setOnClickListener(v -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                String uid = user.getUid();
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                DocumentReference tourRef = db.collection("tours").document(item.getKey());

                DocumentReference userBookmarkRef = db
                        .collection("users")

                        .document(uid)
                        .collection("bookmarks")
                        .document(item.getKey());


                if (item.isCheckFavorite()) {
                    // Remove
                    userBookmarkRef.delete();
                    tourRef.update("checkFavorite", false);
                    item.setCheckFavorite(false);
                } else {
                    // Add
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", item.getKey());
                    map.put("type", "tour");  // or "hotel"
                    map.put("timestamp", FieldValue.serverTimestamp());
                    map.put("location", item.getLocation());
                    map.put("imageUrl", item.getImageUrl());

                    map.put("price", item.getPrice());
                    map.put("priceperprice", item.getPricePerPerson());
                    map.put("rating", item.getRating());

                    map.put("visitors", item.getVisitors());
                    map.put("days", item.getDays());
                    map.put("description", item.getDescription());
                    map.put("mapUrl", item.getMapUrl());

                    userBookmarkRef.set(map);
                    tourRef.update("checkFavorite", true);
                    item.setCheckFavorite(true);
                }

                notifyItemChanged(holder.getAdapterPosition());
            }

        });

        // ✅ On click → send full data to TourDetailActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TourDetailActivity.class);
            intent.putExtra("type", "tour");
            intent.putExtra("tourId", item.getKey()); // `item.getKey()` should return Firestore document ID

            intent.putExtra("title", item.getTitle());
            intent.putExtra("location", item.getLocation());
            intent.putExtra("date", item.getDate());
            intent.putExtra("rating", item.getRating());
            intent.putExtra("price", item.getPrice());
            intent.putExtra("priceperperson", item.getPricePerPerson());
            intent.putExtra("visitors", item.getVisitors());
            intent.putExtra("days", item.getDays());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("image", item.getImageUrl());  // ✅ Now it's URL not resource
            context.startActivity(intent);
        });
        animateItem(holder.itemView);

    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class TourViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView title, location, ratingText,tvTourPrice;
        ImageButton bookmark;

        public TourViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgBackground);
            title = itemView.findViewById(R.id.tvTourTitle);
            location = itemView.findViewById(R.id.tvTourLocation);
            ratingText = itemView.findViewById(R.id.tvRating);
            tvTourPrice=itemView.findViewById(R.id.tv_TourPrice);
            bookmark = itemView.findViewById(R.id.btnTourBookmark);

        }
    }
    public void updateList(List<TourItem> newList) {
        this.list = newList;
        notifyDataSetChanged(); // VERY IMPORTANT
    }

    private void animateItem(View view) {
        // Scale animation
        ScaleAnimation anim = new ScaleAnimation(
                0.9f, 1.0f,
                0.9f, 1.0f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        anim.setDuration(300);
        anim.setFillAfter(true);
        view.startAnimation(anim);

        // Elevation after delay
        view.setElevation(0f);
        view.postDelayed(() -> ViewCompat.setElevation(view, 12f), 150);
    }

}
