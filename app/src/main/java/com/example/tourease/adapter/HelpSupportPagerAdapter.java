package com.example.tourease.adapter;


import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.tourease.Fragments.ContactFragment;
import com.example.tourease.Fragments.FAQFragment;
import com.example.tourease.Fragments.TicketFragment;

public class HelpSupportPagerAdapter extends FragmentStateAdapter {
    private Fragment currentFragment;

    public HelpSupportPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        Fragment fragment;
        switch (position) {
            case 0:
                fragment = new FAQFragment();
                break;
            case 1:
                fragment = new ContactFragment();
                break;
            case 2:
                fragment = new TicketFragment();
                break;
            default:
                fragment = new FAQFragment();
        }
        currentFragment = fragment;
        return fragment;
    }

    @Override
    public int getItemCount() {
        return 3;
    }

    public Fragment getCurrentFragment() {
        return currentFragment;
    }
}