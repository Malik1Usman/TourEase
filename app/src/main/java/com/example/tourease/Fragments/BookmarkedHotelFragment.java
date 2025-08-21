package com.example.tourease.Fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.HotelAdapter;
import com.example.tourease.model.HotelItem;
import com.example.tourease.utils.BookmarkManager;

import java.util.ArrayList;

public class BookmarkedHotelFragment extends Fragment {

    private RecyclerView recyclerView;
    private HotelAdapter adapter;
    private ArrayList<HotelItem> bookmarkedHotels;

    public BookmarkedHotelFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bookmarked_list, container, false); // using same layout as tours
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        if (adapter != null) {
            bookmarkedHotels.clear();
            bookmarkedHotels.addAll(BookmarkManager.getBookmarkedHotels());
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        recyclerView = view.findViewById(R.id.bookmarkedRecyclerView);
        bookmarkedHotels = new ArrayList<>(BookmarkManager.getBookmarkedHotels());
        adapter = new HotelAdapter(getContext(), bookmarkedHotels);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }
}
