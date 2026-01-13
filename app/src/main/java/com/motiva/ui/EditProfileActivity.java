package com.motiva.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;


import com.example.motivapp.Helpers.DatabaseHelper;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.Helpers.SQLiteAuthHelper;
import com.example.motivapp.R;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePicture;
    private TextInputEditText etName;
    private Button btnSave, btnCancel;

    private SQLiteAuthHelper authHelper;
    private PreferenceHelper preferenceHelper;
    private String userEmail;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> pickImage = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    // Use Glide or just setImageURI for simplicity
                    ivProfilePicture.setImageURI(uri);
                    // In a real app, we might want to copy this to internal storage
                    // or use Glide to load it efficiently.
                    // For now, we'll try to persist the URI permission if possible, 
                    // or just use it as is (might fail after restart if permission not persisted).
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        authHelper = new SQLiteAuthHelper(this);
        preferenceHelper = new PreferenceHelper(this);
        userEmail = preferenceHelper.getUserEmail();

        initViews();
        loadUserData();
        setupListeners();
    }

    private void initViews() {
        ivProfilePicture = findViewById(R.id.iv_edit_profile_picture);
        etName = findViewById(R.id.et_edit_name);
        btnSave = findViewById(R.id.btn_save_profile);
        btnCancel = findViewById(R.id.btn_cancel_edit);
    }

    private void loadUserData() {
        Cursor cursor = authHelper.getUserProfile(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
            String profilePicStr = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PROFILE_PICTURE));
            
            etName.setText(name);
            
            if (profilePicStr != null && !profilePicStr.isEmpty()) {
                selectedImageUri = Uri.parse(profilePicStr);
                try {
                    java.io.InputStream is = getContentResolver().openInputStream(selectedImageUri);
                    if (is != null) {
                        is.close();
                        ivProfilePicture.setImageURI(selectedImageUri);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    // Fallback to default if permission denied or file missing
                    selectedImageUri = null;
                }
            }
            
            cursor.close();
        }
    }

    private void setupListeners() {
        // Back button
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Photo change buttons
        findViewById(R.id.fl_profile_picture).setOnClickListener(v -> {
            pickImage.launch("image/*");
        });

        findViewById(R.id.btn_change_photo).setOnClickListener(v -> {
            pickImage.launch("image/*");
        });

        btnSave.setOnClickListener(v -> {
            saveProfile();
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveProfile() {
        String newName = etName.getText().toString().trim();
        if (newName.isEmpty()) {
            etName.setError("Name cannot be empty");
            return;
        }

        String profilePicPath = null;
        if (selectedImageUri != null) {
            // Check if it's already a file path (from DB) or a new URI
            if ("content".equals(selectedImageUri.getScheme())) {
                profilePicPath = copyUriToInternalStorage(selectedImageUri);
                if (profilePicPath == null) {
                    Toast.makeText(this, "Failed to save image locally", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                profilePicPath = selectedImageUri.toString();
            }
        }

        boolean success = authHelper.updateProfile(userEmail, newName, profilePicPath);
        if (success) {
            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }

    private String copyUriToInternalStorage(Uri uri) {
        try {
            java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;

            String fileName = "profile_" + System.currentTimeMillis() + ".jpg";
            java.io.File file = new java.io.File(getFilesDir(), fileName);
            java.io.FileOutputStream outputStream = new java.io.FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();
            return Uri.fromFile(file).toString();
        } catch (java.io.IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
