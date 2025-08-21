package com.example.tourease.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.example.tourease.model.AppReview;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import java.util.List;

public class AppReviewAdapter extends RecyclerView.Adapter<AppReviewAdapter.ViewHolder> {

    private List<AppReview> reviewList;

    public AppReviewAdapter(List<AppReview> reviewList) {
        this.reviewList = reviewList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgUser;
        TextView tvUserName, tvRating, tvComment,tvReviewDate;

        public ViewHolder(View itemView) {
            super(itemView);
            imgUser = itemView.findViewById(R.id.imgUser);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvComment = itemView.findViewById(R.id.tvComment);
            tvReviewDate = itemView.findViewById(R.id.tvReviewDate);
        }
    }

    @NonNull
    @Override
    public AppReviewAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(AppReviewAdapter.ViewHolder holder, int position) {
        AppReview review = reviewList.get(position);
        holder.tvUserName.setText(review.getUserName());
        holder.tvRating.setText("⭐ " + review.getRating());
        holder.tvComment.setText(review.getComment());
        if (review.getTimestamp() != null) {
            String formattedDate = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(review.getTimestamp().toDate());
            holder.tvReviewDate.setText(formattedDate);
        } else {
            holder.tvReviewDate.setText(" "); // or "Unknown"
        }
        Glide.with(holder.itemView.getContext())
                .load(review.getUserImageUrl())
                .placeholder(R.drawable.ic_profile)
                .into(holder.imgUser);
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }
}
