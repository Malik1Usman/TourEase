package com.example.tourease.Fragments;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.tourease.R;

public class ContactFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contact, container, false);

        setupContactOptions(view);

        return view;
    }

    private void setupContactOptions(View view) {
        CardView callCard = view.findViewById(R.id.card_call);
        CardView emailCard = view.findViewById(R.id.card_email);
//        CardView chatCard = view.findViewById(R.id.card_chat);
        CardView whatsappCard = view.findViewById(R.id.card_whatsapp);

        callCard.setOnClickListener(v -> makePhoneCall());
        emailCard.setOnClickListener(v -> sendEmail());
//        chatCard.setOnClickListener(v -> openLiveChat());
        whatsappCard.setOnClickListener(v -> openWhatsApp());
    }

    private void makePhoneCall() {
        Intent callIntent = new Intent(Intent.ACTION_DIAL);
        callIntent.setData(Uri.parse("tel:+92 3477600230"));
        startActivity(callIntent);
    }

    private void sendEmail() {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("musmanraza2073@gmail.com"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Support Request");
        startActivity(Intent.createChooser(emailIntent, "Send Email"));
    }

    private void openLiveChat() {
//        Intent chatIntent = new Intent(getActivity(), LiveChatActivity.class);
//        startActivity(chatIntent);
    }

    private void openWhatsApp() {
        try {
            Intent whatsappIntent = new Intent(Intent.ACTION_VIEW);
            whatsappIntent.setData(Uri.parse("https://wa.me/03477600230"));
            startActivity(whatsappIntent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "WhatsApp not installed", Toast.LENGTH_SHORT).show();
        }
    }
}