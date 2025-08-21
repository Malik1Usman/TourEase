package com.example.tourease.Fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.TourAdapter;
import com.example.tourease.model.TourItem;
import com.example.tourease.utils.BookmarkManager;

import java.util.ArrayList;

public class BookmarkedTourFragment extends Fragment {

    private RecyclerView recyclerView;
    private TourAdapter adapter;
    private ArrayList<TourItem> bookmarkedTours;

    public BookmarkedTourFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_bookmarked_list, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        if (adapter != null) {
            bookmarkedTours.clear();
            bookmarkedTours.addAll(BookmarkManager.getBookmarkedTours());
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        recyclerView = view.findViewById(R.id.bookmarkedRecyclerView);
        bookmarkedTours = new ArrayList<>(BookmarkManager.getBookmarkedTours());
        adapter = new TourAdapter(getContext(), bookmarkedTours);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }
}
