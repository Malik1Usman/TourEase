package com.example.tourease.adapter;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourease.R;

import java.util.List;

public class PreviewImageAdapter extends RecyclerView.Adapter<PreviewImageAdapter.ViewHolder> {

    Context context;
    List<String> imageUrls;

    public PreviewImageAdapter(Context context, List<String> imageUrls) {
        this.context = context;
        this.imageUrls = imageUrls;
    }

    @NonNull
    @Override
    public PreviewImageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_preview_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PreviewImageAdapter.ViewHolder holder, int position) {
        String imageUrl = imageUrls.get(position);

        Glide.with(context).load(imageUrl).into(holder.imgPreview);

        // 👉 Show full screen image on click
        holder.imgPreview.setOnClickListener(v -> {
            Dialog dialog = new Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            dialog.setContentView(R.layout.dialog_full_image);

            ImageView fullImage = dialog.findViewById(R.id.fullImageView);
            Glide.with(context).load(imageUrl).into(fullImage);

            fullImage.setOnClickListener(img -> dialog.dismiss()); // tap to close
            dialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return imageUrls.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPreview;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPreview = itemView.findViewById(R.id.previewImg); // must match item_preview_image.xml
        }
    }
}
