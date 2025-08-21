package com.example.tourease.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.tourease.Fragments.CancelledBookingFragment;
import com.example.tourease.Fragments.CompletedBookingFragment;
import com.example.tourease.Fragments.OngoingBookingFragment;
import com.example.tourease.Fragments.WaitingBookingFragment;

public class BookingPagerAdapter extends FragmentStateAdapter {
    public BookingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) return new WaitingBookingFragment();
        else if (position == 1) return new OngoingBookingFragment();
        else if (position == 2) return new CompletedBookingFragment();
        else return new CancelledBookingFragment();
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
