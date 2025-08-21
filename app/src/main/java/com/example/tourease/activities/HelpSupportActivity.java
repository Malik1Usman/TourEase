package com.example.tourease.activities;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.tourease.Fragments.FAQFragment;
import com.example.tourease.R;
import com.example.tourease.adapter.HelpSupportPagerAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class HelpSupportActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private EditText searchEditText;
    private FloatingActionButton fabChat;
    private HelpSupportPagerAdapter pagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.primary)); // your color
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        setContentView(R.layout.activity_help_support);

        initializeViews();
        setupToolbar();
        setupViewPager();
        setupSearch();
        setupFloatingActionButton();
    }

    private void initializeViews() {
        tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);
        searchEditText = findViewById(R.id.edit_text_search);
//        fabChat = findViewById(R.id.fab_chat);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Help & Support");
        }
    }

    private void setupViewPager() {
        pagerAdapter = new HelpSupportPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("FAQ");
                    tab.setIcon(R.drawable.ic_help);
                    break;
                case 1:
                    tab.setText("Contact");
                    tab.setIcon(R.drawable.ic_call);
                    break;
                case 2:
                    tab.setText("Submit Ticket");
                    tab.setIcon(R.drawable.ic_ticket);
                    break;
            }
        }).attach();
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (pagerAdapter.getCurrentFragment() instanceof FAQFragment) {
                    ((FAQFragment) pagerAdapter.getCurrentFragment()).filterFAQs(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFloatingActionButton() {
        fabChat.setOnClickListener(v -> openLiveChat());
    }

    private void openLiveChat() {
        // Implement live chat functionality
//        Intent chatIntent = new Intent(this, LiveChatActivity.class);
//        startActivity(chatIntent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
