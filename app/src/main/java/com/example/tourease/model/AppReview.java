package com.example.tourease.model;
import com.google.firebase.Timestamp;
public class AppReview {
    private String userId;
    private float rating;
    private String comment;
    private Timestamp timestamp;

    // Loaded separately
    private String userName;
    private String userImageUrl;

    public AppReview() {}

    public String getUserId() { return userId; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }
    public Timestamp getTimestamp() { return timestamp; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserImageUrl() { return userImageUrl; }
    public void setUserImageUrl(String userImageUrl) { this.userImageUrl = userImageUrl; }
}
