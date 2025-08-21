package com.example.tourease.model;

import android.net.Uri;

public class TourItem {
    private String id;
    private String key;
    private boolean checkFavorite;
    private String title;
    private String location;
    private String imageUrl;
    private String date;
    private double rating;
    private double price;
    private long visitors;
    private int days;
    private String description;
    private String mapUrl;
    private double priceperperson;

    // 🔴 REQUIRED by Firebase: No-argument constructor
    public TourItem() {
    }

    // ✅ Custom constructor for creating objects manually
    public TourItem(String id,String title, String location, String imageUrl,
                    String date, double rating, double price,double priceperperson, long visitors, int days, String description, String mapUrl) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.imageUrl = imageUrl;
        this.date = date;
        this.rating = rating;
        this.price = price;
       this.priceperperson=priceperperson;
        this.visitors = visitors;
        this.days = days;
        this.description = description;
        this.mapUrl = mapUrl;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
    public boolean isCheckFavorite() { return checkFavorite; }
    public void setCheckFavorite(boolean checkFavorite) { this.checkFavorite = checkFavorite; }
    // ✅ Add getters and setters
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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

    public void setPrice(double price) {
        this.price = price;
    }
 public double getPricePerPerson() {
        return priceperperson;
    }

    public void setPricePerPerson(double priceperperson) {
        this.priceperperson =priceperperson ;
    }

    public long getVisitors() {
        return visitors;
    }

    public void setVisitors(long visitors) {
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

    public String getMapUrl() {
        return mapUrl;
    }

    public void setMapUrl(String mapUrl) {
        this.mapUrl = mapUrl;
    }
}
