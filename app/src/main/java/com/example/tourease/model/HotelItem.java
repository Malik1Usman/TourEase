package com.example.tourease.model;

import java.util.List;

public class HotelItem {
    private String id;
    private String key;

    private boolean checkFavorite;
    private String title;
    private String location;
    private String date;
    private double rating;
    private double price;
    private int visitors;
    private int days;

    private String description;
    private String imageUrl;
    private String MapUrl;
    private List<String> previewImages;

    public HotelItem() {
        // Required for Firebase
    }

    public HotelItem(String id, String title, String location, String date, double rating, double price, int visitors,
                     int days, String description, String imageUrl,String MapUrl, List<String> previewImages) {
        this.id = id;

        this.title = title;
        this.location = location;
        this.date = date;
        this.rating = rating;
        this.price = price;
        this.visitors = visitors;
        this.days = days;
        this.description = description;
        this.imageUrl = imageUrl;
        this.MapUrl=MapUrl;
        this.previewImages = previewImages;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public boolean isCheckFavorite() { return checkFavorite; }
    public void setCheckFavorite(boolean checkFavorite) { this.checkFavorite = checkFavorite; }
    // Getters and Setters

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getVisitors() {
        return visitors;
    }

    public void setVisitors(int visitors) {
        this.visitors = visitors;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
public String getMapUrl() {
        return MapUrl;
    }

    public void setMapUrl(String MapUrl) {
        this.MapUrl = MapUrl;
    }

    public List<String> getPreviewImages() {
        return previewImages;
    }

    public void setPreviewImages(List<String> previewImages) {
        this.previewImages = previewImages;
    }


}
