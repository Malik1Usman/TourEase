package com.example.tourease.Fragments;

import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.tourease.adapter.BookingPagerAdapter;
import com.google.android.material.tabs.TabLayout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;

import com.example.tourease.R;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Arrays;
import java.util.List;

public class BookingFragment extends Fragment {

    private Button btnWaiting, btnOngoing, btnCompleted, btnCancelled;
    private List<Button> allButtons;
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requireActivity().getWindow().getDecorView()
                    .setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR); // dark icons
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = requireActivity().getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(requireContext(), R.color.white)); // white status bar
        }
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking, container, false);

        btnWaiting = view.findViewById(R.id.btnWaiting);
        btnOngoing = view.findViewById(R.id.btnOngoing);
        btnCompleted = view.findViewById(R.id.btnCompleted);
        btnCancelled = view.findViewById(R.id.btnCancelled);

        allButtons = Arrays.asList(btnWaiting, btnOngoing, btnCompleted, btnCancelled);

        // Default
        selectButton(btnWaiting);
        loadFragment(new WaitingBookingFragment());

        btnWaiting.setOnClickListener(v -> {
            selectButton(btnWaiting);
            loadFragment(new WaitingBookingFragment());
        });

        btnOngoing.setOnClickListener(v -> {
            selectButton(btnOngoing);
            loadFragment(new OngoingBookingFragment());
        });

        btnCompleted.setOnClickListener(v -> {
            selectButton(btnCompleted);
            loadFragment(new CompletedBookingFragment());
        });

        btnCancelled.setOnClickListener(v -> {
            selectButton(btnCancelled);
            loadFragment(new CancelledBookingFragment());
        });

        return view;
    }

    private void selectButton(Button selected) {
        for (Button b : allButtons) {
            b.setSelected(false);
        }
        selected.setSelected(true);
    }

    private void loadFragment(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.bookingFragmentContainer, fragment)
                .commit();
    }
}
