package com.example.tourease.model;

import java.util.List;

public class FAQCategory {
    private String title;
    private List<FAQ> faqs;
    private int iconResId;
    private boolean isExpanded;

    public FAQCategory(String title, List<FAQ> faqs, int iconResId) {
        this.title = title;
        this.faqs = faqs;
        this.iconResId = iconResId;
        this.isExpanded = false;
    }

    // Getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<FAQ> getFaqs() { return faqs; }
    public void setFaqs(List<FAQ> faqs) { this.faqs = faqs; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
}