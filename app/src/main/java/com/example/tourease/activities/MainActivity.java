package com.example.tourease.activities;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.tourease.Fragments.BookingFragment;
import com.example.tourease.Fragments.HomeFragment;
import com.example.tourease.Fragments.ProfileFragment;
import com.example.tourease.Fragments.ReviewFragment;

import com.example.tourease.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.stripe.android.PaymentConfiguration;

import kotlin.Suppress;

public class MainActivity extends AppCompatActivity {
BottomNavigationView bnView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build();

        FirebaseFirestore.getInstance().setFirestoreSettings(settings);
        // Change the status bar color programmatically

bnView=findViewById(R.id.bnView);
        loadFrag(new HomeFragment(),1);
bnView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id=item.getItemId();
        if(id==R.id.nav_home){
            loadFrag(new HomeFragment(),0);

        }else if(id==R.id.nav_review){
loadFrag(new ReviewFragment(),1);

        }else if(id==R.id.nav_booking){
loadFrag(new BookingFragment(),1);
        }else{
            loadFrag(new ProfileFragment(),1);
        }
        return true;
    }
});
    }
    public void loadFrag(Fragment fragment,int flag){
        FragmentManager  homeFManager=getSupportFragmentManager();
        FragmentTransaction homeFTransaction=homeFManager.beginTransaction();
        if(flag==0){
            homeFTransaction.add(R.id.container,fragment);

        }else {
            homeFTransaction.replace(R.id.container,fragment);
        }
        homeFTransaction.commit();
    }
}