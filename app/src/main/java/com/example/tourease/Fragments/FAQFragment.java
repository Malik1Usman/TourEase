package com.example.tourease.Fragments;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourease.R;
import com.example.tourease.adapter.FAQAdapter;
import com.example.tourease.model.FAQ;
import com.example.tourease.model.FAQCategory;

import java.util.ArrayList;
import java.util.List;

public class FAQFragment extends Fragment {

    private RecyclerView recyclerView;
    private FAQAdapter faqAdapter;
    private List<FAQCategory> faqCategories;
    private List<FAQCategory> filteredCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_faq, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_faq);
        setupRecyclerView();
        loadFAQData();

        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        faqCategories = new ArrayList<>();
        filteredCategories = new ArrayList<>();
        faqAdapter = new FAQAdapter(filteredCategories);
        recyclerView.setAdapter(faqAdapter);
    }

    private void loadFAQData() {
        // Booking & Reservations
        List<FAQ> bookingFAQs = new ArrayList<>();
        bookingFAQs.add(new FAQ("How do I cancel my booking?",
                "You can cancel your booking by going to 'My Bookings' in your profile, selecting the booking you want to cancel, and clicking 'Cancel Booking'. Cancellation policies vary by hotel and tour operator."));
        bookingFAQs.add(new FAQ("Can I modify my booking dates?",
                "Yes, you can modify your booking dates subject to availability and the property's modification policy. Go to 'My Bookings' and select 'Modify Booking' to check available options."));
        bookingFAQs.add(new FAQ("What happens if my booking is not confirmed?",
                "If your booking is not confirmed within 24 hours, we will notify you and provide alternative options or a full refund to your original payment method."));

        faqCategories.add(new FAQCategory("Booking & Reservations", bookingFAQs, R.drawable.nav_booking));

        // Payment & Billing
        List<FAQ> paymentFAQs = new ArrayList<>();
        paymentFAQs.add(new FAQ("What payment methods do you accept?",
                "We accept major credit cards (Visa, MasterCard, American Express), debit cards, PayPal, and mobile payment solutions like Apple Pay and Google Pay."));
        paymentFAQs.add(new FAQ("When will I be charged for my booking?",
                "For hotels, you'll be charged immediately upon booking confirmation. For tours, payment is typically required 48 hours before the tour date unless otherwise specified."));
        paymentFAQs.add(new FAQ("How do I get a refund?",
                "Refunds are processed according to the cancellation policy of your booking. Eligible refunds are typically processed within 5-10 business days to your original payment method."));

        faqCategories.add(new FAQCategory("Payment & Billing", paymentFAQs, R.drawable.ic_payment));

        // Account & Profile
        List<FAQ> accountFAQs = new ArrayList<>();
        accountFAQs.add(new FAQ("How do I reset my password?",
                "Click on 'Forgot Password' on the login screen, enter your email address, and follow the instructions sent to your email to reset your password."));
        accountFAQs.add(new FAQ("How do I update my profile information?",
                "Go to your profile settings by tapping your profile picture, then select 'Edit Profile' to update your personal information, contact details, and preferences."));
        accountFAQs.add(new FAQ("Can I delete my account?",
                "Yes, you can delete your account by going to Settings > Account > Delete Account. Please note that this action is irreversible and will remove all your booking history."));

        faqCategories.add(new FAQCategory("Account & Profile", accountFAQs, R.drawable.ic_account_circle));

        // Travel & Tours
        List<FAQ> travelFAQs = new ArrayList<>();
        travelFAQs.add(new FAQ("What should I bring on my tour?",
                "Each tour listing includes a detailed 'What to Bring' section. Generally, bring comfortable walking shoes, weather-appropriate clothing, a camera, and any personal items mentioned in the tour description."));
        travelFAQs.add(new FAQ("Are tours available in different languages?",
                "Many tours offer multiple language options. Check the tour details for available languages and select your preference during booking."));
        travelFAQs.add(new FAQ("What happens if weather affects my tour?",
                "Tours may be cancelled or modified due to severe weather conditions. You'll be notified in advance and offered alternative dates or a full refund."));

        faqCategories.add(new FAQCategory("Travel & Tours", travelFAQs, R.drawable.ic_location));

        filteredCategories.addAll(faqCategories);
        faqAdapter.notifyDataSetChanged();
    }

    public void filterFAQs(String query) {
        filteredCategories.clear();

        if (query.isEmpty()) {
            filteredCategories.addAll(faqCategories);
        } else {
            for (FAQCategory category : faqCategories) {
                List<FAQ> filteredFAQs = new ArrayList<>();
                for (FAQ faq : category.getFaqs()) {
                    if (faq.getQuestion().toLowerCase().contains(query.toLowerCase()) ||
                            faq.getAnswer().toLowerCase().contains(query.toLowerCase())) {
                        filteredFAQs.add(faq);
                    }
                }
                if (!filteredFAQs.isEmpty()) {
                    filteredCategories.add(new FAQCategory(category.getTitle(), filteredFAQs, category.getIconResId()));
                }
            }
        }

        faqAdapter.notifyDataSetChanged();
    }
}