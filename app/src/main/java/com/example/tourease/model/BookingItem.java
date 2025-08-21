package com.example.tourease.model;

import java.util.Date;

public class BookingItem {
    private String id;
    private String bookingId;
    private String tourId;
    private String hotelId;
    private String title;
    private String groupId;
    private String location;
    private String image;
    private String checkIn;

    private String checkOut;
    private String status;
    private String source;
    private double price  , rating;;
    private double totalPrice;
    private double subtotal;
    private int numOfRooms;
    private int numOfDays;
    private String userId;
    String documentId;


    private String stripeCustomerId;

    private Date timestamp;

    public BookingItem() {
        // Firestore needs public no-arg constructor
    }
    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }
    // Getters and setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

   public String getGroupId() {

       return groupId; }
    public void getGroupId(String groupId) {
        this.groupId = groupId;
    }

   public String getCheckIn() { return checkIn; }
    public String getCheckOut() { return checkOut; }

    public void setCheckIn(String checkIn) {
        this.checkIn = checkIn;
    }



    public void setCheckOut(String checkOut) {
        this.checkOut = checkOut;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public double getPrice() { return price; }


    public void setPrice(double price) {
        this.price = price;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public int getNumOfRooms() {
        return numOfRooms;
    }

    public void setNumOfRooms(int numOfRooms) {
        this.numOfRooms = numOfRooms;
    }

    public int getNumOfDays() {
        return numOfDays;
    }

    public void setNumOfDays(int numOfDays) {
        this.numOfDays = numOfDays;
    }


    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTourId() { return tourId; }
    public void setTourId(String tourId) { this.tourId = tourId; }

    public String getHotelId() { return hotelId; }
    public void setHotelId(String hotelId) { this.hotelId = hotelId; }

    public String getdocumentId() {
        return documentId;
    }

    public double getRating() {

        return rating;
    }
    public void setRating(double rating) { this.rating = rating; }

    public Date getTimestamp() {
        return timestamp;
    }

    public String getStripeCustomerId() {
        return stripeCustomerId;
    }
    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public void setStripeCustomerId(String stripeCustomerId) {
        this.stripeCustomerId = stripeCustomerId;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

}
