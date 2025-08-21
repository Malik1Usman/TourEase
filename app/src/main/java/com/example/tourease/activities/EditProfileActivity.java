package com.example.tourease.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.tourease.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class EditProfileActivity extends AppCompatActivity {

    private EditText editUsername, editEmail, editDob, editPhone, editCNIC;
    private AutoCompleteTextView editGender;
    private ImageView profileImage, cameraIcon;
    private MaterialButton btnUpdate;

    private Uri imageUri;
    private FirebaseFirestore db;
    private FirebaseUser user;

    private final int GALLERY_REQUEST = 101;

    private final String IMGBB_API_KEY = "52fc7003a47f55d662d08089dfe91f34";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize views
        editUsername = findViewById(R.id.editUsername);
        editEmail = findViewById(R.id.editEmail);
        editDob = findViewById(R.id.editDob);
        editPhone = findViewById(R.id.editPhone);
        editCNIC = findViewById(R.id.editCNIC);
        editGender = findViewById(R.id.editGender);
        profileImage = findViewById(R.id.profileImage);
        cameraIcon = findViewById(R.id.cameraIcon);
        btnUpdate = findViewById(R.id.btnUpdate);

        user = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();

        if (user != null) {
            editEmail.setText(user.getEmail());
            editEmail.setEnabled(false);
        }
        editGender.setOnClickListener(v -> editGender.showDropDown());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{"Male", "Female", "Other"});
        editGender.setAdapter(adapter);

        fetchUserProfile();

        cameraIcon.setOnClickListener(v -> openGallery());

        editDob.setOnClickListener(v -> showDatePicker());

        btnUpdate.setOnClickListener(v -> {
            if (imageUri != null) uploadToImgbb(imageUri);
            else saveProfile(null);
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, GALLERY_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GALLERY_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            profileImage.setImageURI(imageUri);
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int y = c.get(Calendar.YEAR);
        int m = c.get(Calendar.MONTH);
        int d = c.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, year, month, day) -> {
            String date = day + "/" + (month + 1) + "/" + year;
            editDob.setText(date);
        }, y, m, d).show();
    }

    private void uploadToImgbb(Uri imageUri) {
        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setMessage("Uploading image...");
        dialog.setCancelable(false);
        dialog.show();

        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

            // Compress image to reduce size
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos); // 60% quality
            byte[] imageBytes = baos.toByteArray();

            if (imageBytes.length == 0) {
                dialog.dismiss();
                Toast.makeText(this, "Image is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            String base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP);

            // ✅ Add timeouts here
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .build();

            RequestBody formBody = new FormBody.Builder()
                    .add("key", IMGBB_API_KEY)
                    .add("image", base64Image)
                    .build();

            Request request = new Request.Builder()
                    .url("https://api.imgbb.com/1/upload")
                    .post(formBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    dialog.dismiss();
                    runOnUiThread(() -> Toast.makeText(EditProfileActivity.this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    dialog.dismiss();
                    if (response.isSuccessful()) {
                        String responseData = response.body().string();
                        try {
                            JSONObject json = new JSONObject(responseData);
                            String imageUrl = json.getJSONObject("data").getString("url");

                            runOnUiThread(() -> saveProfile(imageUrl));
                        } catch (JSONException e) {
                            Log.e("IMGBB_ERROR", "JSON parsing failed: " + e.getMessage());
                            runOnUiThread(() -> Toast.makeText(EditProfileActivity.this, "Failed to parse image", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        Log.e("IMGBB_RESPONSE", response.body().string());
                        runOnUiThread(() -> Toast.makeText(EditProfileActivity.this, "Upload failed. Try again.", Toast.LENGTH_LONG).show());
                    }
                }
            });

        } catch (IOException e) {
            dialog.dismiss();
            e.printStackTrace();
            Toast.makeText(this, "Image load error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }



    private void saveProfile(String imageUrl) {
        String name = editUsername.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String dob = editDob.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String gender = editGender.getText().toString().trim();
        String cnic = editCNIC.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || gender.isEmpty() || cnic.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("dob", dob);
        userMap.put("phone", phone);
        userMap.put("gender", gender);
        userMap.put("cnic", cnic);
        if (imageUrl != null) {
            userMap.put("profileImage", imageUrl);
        }
        userMap.put("profileCompleted", true);

        db.collection("users").document(user.getUid()).set(userMap, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchUserProfile() {
        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        editUsername.setText(snapshot.getString("name"));
                        editDob.setText(snapshot.getString("dob"));
                        editPhone.setText(snapshot.getString("phone"));
                        editGender.setText(snapshot.getString("gender"));
                        editCNIC.setText(snapshot.getString("cnic"));

                        String imageUrl = snapshot.getString("profileImage");
                        if (imageUrl != null && !imageUrl.isEmpty() && !isFinishing()) {
                            Glide.with(this).load(imageUrl).into(profileImage);
                        }
                    }
                });
    }
}
