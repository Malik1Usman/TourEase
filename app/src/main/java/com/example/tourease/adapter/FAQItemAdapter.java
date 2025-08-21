package com.example.tourease.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.model.FAQ;

import java.util.ArrayList;
import java.util.List;

public class FAQItemAdapter extends RecyclerView.Adapter<FAQItemAdapter.FAQViewHolder> {

    private List<FAQ> faqs = new ArrayList<>();

    public void updateFAQs(List<FAQ> newFAQs) {
        this.faqs.clear();
        this.faqs.addAll(newFAQs);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FAQViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_faq, parent, false);
        return new FAQViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FAQViewHolder holder, int position) {
        FAQ faq = faqs.get(position);
        holder.bind(faq);
    }

    @Override
    public int getItemCount() {
        return faqs.size();
    }

    class FAQViewHolder extends RecyclerView.ViewHolder {
        private TextView questionTextView, answerTextView;
        private ImageView expandImageView;

        public FAQViewHolder(@NonNull View itemView) {
            super(itemView);
            questionTextView = itemView.findViewById(R.id.text_question);
            answerTextView = itemView.findViewById(R.id.text_answer);
            expandImageView = itemView.findViewById(R.id.image_expand_faq);
        }

        public void bind(FAQ faq) {
            questionTextView.setText(faq.getQuestion());
            answerTextView.setText(faq.getAnswer());

            updateExpandIcon(faq.isExpanded());
            answerTextView.setVisibility(faq.isExpanded() ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                faq.setExpanded(!faq.isExpanded());
                updateExpandIcon(faq.isExpanded());
                answerTextView.setVisibility(faq.isExpanded() ? View.VISIBLE : View.GONE);
            });
        }

        private void updateExpandIcon(boolean isExpanded) {
            expandImageView.setRotation(isExpanded ? 180f : 0f);
        }
    }
}