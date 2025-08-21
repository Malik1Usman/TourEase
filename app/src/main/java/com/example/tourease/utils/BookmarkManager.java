package com.example.tourease.utils;

import com.example.tourease.model.HotelItem;
import com.example.tourease.model.TourItem;

import java.util.ArrayList;
import java.util.List;

public class BookmarkManager {

    private static final List<TourItem> bookmarkedTours = new ArrayList<>();
    private static final List<HotelItem> bookmarkedHotels = new ArrayList<>();

    // TOUR Bookmark functions
    public static void addTourBookmark(TourItem item) {
        if (!bookmarkedTours.contains(item)) {
            bookmarkedTours.add(item);
        }
    }

    public static void removeTourBookmark(TourItem item) {
        bookmarkedTours.remove(item);
    }

    public static boolean isTourBookmarked(TourItem item) {
        return bookmarkedTours.contains(item);
    }

    public static List<TourItem> getBookmarkedTours() {
        return bookmarkedTours;
    }

    // HOTEL Bookmark functions
    public static void addHotelBookmark(HotelItem item) {
        if (!bookmarkedHotels.contains(item)) {
            bookmarkedHotels.add(item);
        }
    }

    public static void removeHotelBookmark(HotelItem item) {
        bookmarkedHotels.remove(item);
    }

    public static boolean isHotelBookmarked(HotelItem item) {
        return bookmarkedHotels.contains(item);
    }

    public static List<HotelItem> getBookmarkedHotels() {
        return bookmarkedHotels;
    }
}
