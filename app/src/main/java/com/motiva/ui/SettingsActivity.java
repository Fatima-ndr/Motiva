package com.motiva.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.motivapp.Activities.LoginActivity;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.R;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private PreferenceHelper preferenceHelper;
    private SwitchMaterial switchNewLesson, switchDailyReminder;
    private TextView tvCurrentLanguage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        preferenceHelper = new PreferenceHelper(this);

        initViews();
        setupListeners();
        loadPreferences();
    }

    private void initViews() {
        switchNewLesson = findViewById(R.id.switch_new_lesson);
        switchDailyReminder = findViewById(R.id.switch_daily_reminder);
        tvCurrentLanguage = findViewById(R.id.tv_current_language);
    }

    private void loadPreferences() {
        SharedPreferences prefs = getSharedPreferences("app_settings", MODE_PRIVATE);
        switchNewLesson.setChecked(prefs.getBoolean("new_lesson_alert", true));
        switchDailyReminder.setChecked(prefs.getBoolean("daily_reminder", true));
    }

    private void setupListeners() {
        // Back button
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Change Password
        findViewById(R.id.btn_change_password).setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordActivity.class);
            startActivity(intent);
        });

        // Delete Account
        findViewById(R.id.btn_delete_account).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
                        performLogout();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Logout
        findViewById(R.id.btn_logout_settings).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Log Out")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Log Out", (dialog, which) -> performLogout())
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Notification toggles
        switchNewLesson.setOnCheckedChangeListener((v, isChecked) -> {
            getSharedPreferences("app_settings", MODE_PRIVATE).edit()
                    .putBoolean("new_lesson_alert", isChecked).apply();
        });

        switchDailyReminder.setOnCheckedChangeListener((v, isChecked) -> {
            getSharedPreferences("app_settings", MODE_PRIVATE).edit()
                    .putBoolean("daily_reminder", isChecked).apply();
        });

        // Language selection
        findViewById(R.id.btn_language).setOnClickListener(v -> {
            String[] languages = {"English", "Français", "العربية"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Language")
                    .setItems(languages, (dialog, which) -> {
                        tvCurrentLanguage.setText(languages[which]);
                        Toast.makeText(this, "Language set to " + languages[which], Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });

        // Contact Support
        findViewById(R.id.btn_contact_support).setOnClickListener(v -> {
            Toast.makeText(this, "Contact support at: support@motiva.com", Toast.LENGTH_SHORT).show();
        });

        // Privacy Policy
        findViewById(R.id.btn_privacy).setOnClickListener(v -> {
            Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show();
        });
    }

    private void performLogout() {
        preferenceHelper.setLoggedIn(false);
        preferenceHelper.setUserEmail(null);

        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
