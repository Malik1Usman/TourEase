package com.example.tourease.model;

import java.util.Date;
public class NotificationModel {
    private String id;
    private String title;
    private String message;
    private Date timestamp;
    private boolean read;
    private String bookingId;
    private String source;
    private String type;
    private String itemId;
    private String image;
    public NotificationModel() {
        // Default constructor for Firestore
    }

    public NotificationModel(String id, String title, String message, Date timestamp, boolean read) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.read = read;

    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}
