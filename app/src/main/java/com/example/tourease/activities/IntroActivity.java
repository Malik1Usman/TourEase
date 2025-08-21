package com.example.tourease.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.tourease.R;
import com.example.tourease.adapter.IntroAdapter;
import com.example.tourease.utils.IntroItem;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class IntroActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private TextView titleIntro, descIntro;
    private Button btnNext, btnSkip;
    private List<IntroItem> introItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Check if intro was already shown
        SharedPreferences prefs = getSharedPreferences("introPrefs", MODE_PRIVATE);
        boolean isIntroShown = prefs.getBoolean("isIntroShown", false);
        if (isIntroShown) {
            startActivity(new Intent(IntroActivity.this, SignInActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_intro);

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        titleIntro = findViewById(R.id.titleIntro);
        descIntro = findViewById(R.id.descIntro);
        btnNext = findViewById(R.id.btnNext);
        btnSkip = findViewById(R.id.btnSkip);

        setupIntroItems();

        IntroAdapter adapter = new IntroAdapter(introItems);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {}).attach();

        updateIntroText(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateIntroText(position);
                btnNext.setText(position == adapter.getItemCount() - 1 ? "Get Started" : "Next");
            }
        });

        btnSkip.setOnClickListener(v -> {
            //  Save preference
            SharedPreferences.Editor editor = getSharedPreferences("introPrefs", MODE_PRIVATE).edit();
            editor.putBoolean("isIntroShown", true);
            editor.apply();

            startActivity(new Intent(IntroActivity.this, SignInActivity.class));
            finish();
        });

        btnNext.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem + 1 < introItems.size()) {
                viewPager.setCurrentItem(currentItem + 1);
            } else {
                //  Save preference
                SharedPreferences.Editor editor = getSharedPreferences("introPrefs", MODE_PRIVATE).edit();
                editor.putBoolean("isIntroShown", true);
                editor.apply();

                startActivity(new Intent(IntroActivity.this, SignInActivity.class));
                finish();
            }
        });
    }

    private void setupIntroItems() {
        introItems = new ArrayList<>();
        introItems.add(new IntroItem("Welcome to TourEase", "Plan your perfect trip in Pakistan", R.drawable.slide1));
        introItems.add(new IntroItem("Discover Places", "Explore beautiful local destinations", R.drawable.slide2));
        introItems.add(new IntroItem("Easy Booking", "Book tours and hotels in one click", R.drawable.slide3));
    }

    private void updateIntroText(int position) {
        titleIntro.setText(introItems.get(position).getTitle());
        descIntro.setText(introItems.get(position).getDescription());
    }
}
