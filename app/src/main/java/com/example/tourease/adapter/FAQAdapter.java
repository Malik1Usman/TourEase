package com.example.tourease.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.model.FAQCategory;

import java.util.List;

public class FAQAdapter extends RecyclerView.Adapter<FAQAdapter.CategoryViewHolder> {

    private List<FAQCategory> categories;

    public FAQAdapter(List<FAQCategory> categories) {
        this.categories = categories;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_faq_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        FAQCategory category = categories.get(position);
        holder.bind(category);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private TextView titleTextView;
        private ImageView iconImageView, expandImageView;
        private RecyclerView faqRecyclerView;
        private FAQItemAdapter faqItemAdapter;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.text_category_title);
            iconImageView = itemView.findViewById(R.id.image_category_icon);
            expandImageView = itemView.findViewById(R.id.image_expand);
            faqRecyclerView = itemView.findViewById(R.id.recycler_faq_items);

            setupRecyclerView();
        }

        private void setupRecyclerView() {
            faqRecyclerView.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
            faqItemAdapter = new FAQItemAdapter();
            faqRecyclerView.setAdapter(faqItemAdapter);
        }

        public void bind(FAQCategory category) {
            titleTextView.setText(category.getTitle());
            iconImageView.setImageResource(category.getIconResId());

            updateExpandIcon(category.isExpanded());
            faqRecyclerView.setVisibility(category.isExpanded() ? View.VISIBLE : View.GONE);

            if (category.isExpanded()) {
                faqItemAdapter.updateFAQs(category.getFaqs());
            }

            itemView.setOnClickListener(v -> {
                category.setExpanded(!category.isExpanded());
                updateExpandIcon(category.isExpanded());

                if (category.isExpanded()) {
                    faqItemAdapter.updateFAQs(category.getFaqs());
                    faqRecyclerView.setVisibility(View.VISIBLE);
                } else {
                    faqRecyclerView.setVisibility(View.GONE);
                }
            });
        }

        private void updateExpandIcon(boolean isExpanded) {
            expandImageView.setRotation(isExpanded ? 90f : 0f);
        }
    }
}