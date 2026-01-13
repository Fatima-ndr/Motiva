package com.motiva.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.motivapp.R;
import com.example.motivapp.Helpers.DatabaseHelper;
import com.example.motivapp.Helpers.PreferenceHelper;
import android.widget.TextView;

public class DashboardActivity extends AppCompatActivity {
    
    private DatabaseHelper dbHelper;
    private PreferenceHelper prefs;
    private TextView tvStreak, tvXp, tvLevel, tvLevelNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        
        dbHelper = new DatabaseHelper(this);
        prefs = new PreferenceHelper(this);
        
        tvStreak = findViewById(R.id.tv_streak_value);
        tvXp = findViewById(R.id.tv_xp_value);
        tvLevel = findViewById(R.id.tv_user_level);
        tvLevelNumber = findViewById(R.id.tv_level_number);

        View.OnClickListener profileClickListener = v -> {
            Toast.makeText(DashboardActivity.this, "Opening Profile...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        };

        View cardProfile = findViewById(R.id.card_profile);
        if (cardProfile != null) {
            cardProfile.setOnClickListener(profileClickListener);
        }

        // ivUserAvatar seems to be missing in the XML layout, so we comment it out to prevent crashes/errors.
        // ImageView ivUserAvatar = findViewById(R.id.iv_user_avatar);
        // if (ivUserAvatar != null) {
        //     ivUserAvatar.setOnClickListener(profileClickListener);
        // }

        // Notification Click Listener (Emoji)
        findViewById(R.id.btn_notifications).setOnClickListener(v -> {
             Intent intent = new Intent(DashboardActivity.this, NotificationActivity.class);
             startActivity(intent);
        });

        // Lessons Click Listener
        findViewById(R.id.card_lessons).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, LessonsListActivity.class);
            startActivity(intent);
        });

        // Skills Click Listener
        findViewById(R.id.card_skills).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SkillsActivity.class);
            startActivity(intent);
        });

        // Quiz Click Listener
        findViewById(R.id.card_quiz).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, QuizActivity.class);
            startActivity(intent);
        });

        // Game Click Listener
        findViewById(R.id.card_game).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, GameActivity.class);
            startActivity(intent);
        });



        // Leaderboard Click Listener
        findViewById(R.id.nav_leaderboard).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, LeaderboardActivity.class);
            startActivity(intent);
        });
        
        // AI Chat Click Listener
        findViewById(R.id.nav_ai_chat).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ChatActivity.class);
            startActivity(intent);
        });
        
        // Profile Click Listener
        findViewById(R.id.card_profile).setOnClickListener(v -> {
            // Navigate to ProfileActivity if it exists, or show a toast
            // For now, assuming ProfileActivity exists based on previous context or just placeholder
             Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
             startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUserStats();
    }

    private void updateUserStats() {
        String email = prefs.getUserEmail();
        if (email != null) {
            android.database.Cursor cursor = dbHelper.getUserStats(email);
            if (cursor != null && cursor.moveToFirst()) {
                int xp = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_XP));
                int streak = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STREAK));
                int level = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LEVEL));
                
                tvXp.setText(String.valueOf(xp));
                tvStreak.setText(String.valueOf(streak));
                
                // Calculate CEFR based on numeric level (Example logic)
                String cefr = "A1";
                if (level >= 30) cefr = "C2";
                else if (level >= 25) cefr = "C1";
                else if (level >= 20) cefr = "B2";
                else if (level >= 15) cefr = "B1";
                else if (level >= 10) cefr = "A2";
                // Default A1 for < 10

                tvLevel.setText(cefr);
                tvLevelNumber.setText("Level " + level);
                cursor.close();
            }
        }
    }
}
