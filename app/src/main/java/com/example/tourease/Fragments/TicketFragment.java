package com.example.tourease.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.tourease.R;
import com.example.tourease.model.SupportTicket;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

public class TicketFragment extends Fragment {

    private MaterialAutoCompleteTextView categoryDropdown, priorityDropdown;
    private TextInputEditText subjectEditText, descriptionEditText;
    private MaterialButton submitButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ticket, container, false);

        initializeViews(view);
        setupDropdowns();
        setupSubmitButton();

        return view;
    }

    private void initializeViews(View view) {
        categoryDropdown = view.findViewById(R.id.spinner_category);
        priorityDropdown = view.findViewById(R.id.spinner_priority);
        subjectEditText = view.findViewById(R.id.edit_text_subject);
        descriptionEditText = view.findViewById(R.id.edit_text_description);
        submitButton = view.findViewById(R.id.button_submit);
    }

    private void setupDropdowns() {
        // Category dropdown
        String[] categories = {"Booking Issues", "Payment Problems", "Account Issues", "Technical Support", "Tour Information", "Other"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, categories);
        categoryDropdown.setAdapter(categoryAdapter);
        categoryDropdown.setText(categories[0], false); // Default selection

        // Priority dropdown
        String[] priorities = {"Low", "Medium", "High", "Urgent"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, priorities);
        priorityDropdown.setAdapter(priorityAdapter);
        priorityDropdown.setText(priorities[1], false); // Default to Medium
    }

    private void setupSubmitButton() {
        submitButton.setOnClickListener(v -> submitTicket());
    }

    private void submitTicket() {
        String category = categoryDropdown.getText().toString().trim();
        String priority = priorityDropdown.getText().toString().trim();
        String subject = subjectEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();

        if (subject.isEmpty() || description.isEmpty()) {
            Toast.makeText(getContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create support ticket object
        SupportTicket ticket = new SupportTicket(category, priority, subject, description);

        // Submit ticket (implement your API call here)
        submitTicketToServer(ticket);
    }

    private void submitTicketToServer(SupportTicket ticket) {
        // Simulate API call or local saving
        Toast.makeText(getContext(), "Support ticket submitted successfully!", Toast.LENGTH_LONG).show();

        // Clear form
        subjectEditText.setText("");
        descriptionEditText.setText("");

        // Reset dropdowns to default
        categoryDropdown.setText("Booking Issues", false);
        priorityDropdown.setText("Medium", false);
    }
}
