package com.motiva.ui;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motivapp.Helpers.DatabaseHelper;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.Helpers.SQLiteAuthHelper;
import com.example.motivapp.R;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePicture;
    private TextView tvProfileName, tvProfileEmail;
    private Button btnEditProfile;
    private TextView tvTotalXp, tvLevel, tvStreak;
    private TextView tvAchievementStatus, tvAchievementStreak, tvAchievementLessons;
    private RadioGroup rgDailyGoal;
    private RecyclerView rvLanguageStats;

    private SQLiteAuthHelper authHelper;
    private PreferenceHelper preferenceHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        authHelper = new SQLiteAuthHelper(this);
        preferenceHelper = new PreferenceHelper(this);
        userEmail = preferenceHelper.getUserEmail();

        initViews();
        setupListeners();
        loadUserData();
        // setupLanguageStats(); // Removed to prevent overwriting real data with Level 1
    }

    private void initViews() {
        ivProfilePicture = findViewById(R.id.iv_profile_picture);
        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvAchievementStatus = findViewById(R.id.tv_achievement_status);
        tvAchievementStreak = findViewById(R.id.tv_achievement_streak);
        tvAchievementLessons = findViewById(R.id.tv_achievement_lessons);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        tvTotalXp = findViewById(R.id.tv_total_xp);
        tvLevel = findViewById(R.id.tv_level);
        tvStreak = findViewById(R.id.tv_streak);
        rgDailyGoal = findViewById(R.id.rg_daily_goal);
        rvLanguageStats = findViewById(R.id.rv_language_stats);
        rvLanguageStats.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupListeners() {
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });
        
        // Settings Button (Emoji)
        findViewById(R.id.btn_settings_profile).setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        rgDailyGoal.setOnCheckedChangeListener((group, checkedId) -> {
            int goal = 10;
            if (checkedId == R.id.rb_goal_5) goal = 5;
            else if (checkedId == R.id.rb_goal_10) goal = 10;
            else if (checkedId == R.id.rb_goal_30) goal = 30;

            if (authHelper.updateDailyGoal(userEmail, goal)) {
                Toast.makeText(this, "Daily goal updated!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUserData() {
        Cursor cursor = authHelper.getUserProfile(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
            String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL));
            int xp = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_XP));
            int level = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LEVEL));
            int streak = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STREAK));
            int dailyGoal = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DAILY_GOAL));
            
            String profilePicStr = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PROFILE_PICTURE));
            
            if (profilePicStr != null && !profilePicStr.isEmpty()) {
                Uri uri = android.net.Uri.parse(profilePicStr);
                try {
                    // Try to open the stream to check permissions BEFORE setting it to ImageView
                    // This prevents the crash during onMeasure/layout
                    java.io.InputStream is = getContentResolver().openInputStream(uri);
                    if (is != null) {
                        is.close();
                        ivProfilePicture.setImageDrawable(null); // Clear previous
                        ivProfilePicture.setImageURI(uri);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    // If we can't open it, it's likely a permission issue or file missing.
                    // Keep default image.
                    Toast.makeText(this, "Failed to load profile picture", Toast.LENGTH_SHORT).show();
                }
            }

            tvProfileName.setText(name);
            tvProfileEmail.setText(email);
            tvTotalXp.setText(String.valueOf(xp));
            tvLevel.setText(String.valueOf(level));
            tvStreak.setText(String.valueOf(streak));

            if (dailyGoal == 5) rgDailyGoal.check(R.id.rb_goal_5);
            else if (dailyGoal == 30) rgDailyGoal.check(R.id.rb_goal_30);
            else rgDailyGoal.check(R.id.rb_goal_10);

            // Update Achievements
            
            // 1. Status (Beginner/Intermediate/Advanced)
            String status = "Beginner";
            if (level >= 25) status = "Advanced"; // C1, C2
            else if (level >= 15) status = "Intermediate"; // B1, B2
            
            tvAchievementStatus.setText(status);

            // 2. Streak
            tvAchievementStreak.setText(streak + " Day Streak");
            
            // 3. Lessons (Assuming Level = Lessons Completed)
            tvAchievementLessons.setText(level + " Lessons");

            cursor.close();
            
            // Pass level to language stats (Hack for now as we reload it here)
            updateLanguageStats(level);
        }
    }

    private void setupLanguageStats() {
       // Initial empty setup, real data loaded in loadUserData
       // or default call
       updateLanguageStats(1);
    }
    
    private void updateLanguageStats(int level) {
         // Calculate CEFR again for display
        String cefr = "A1";
        if (level >= 30) cefr = "C2";
        else if (level >= 25) cefr = "C1";
        else if (level >= 20) cefr = "B2";
        else if (level >= 15) cefr = "B1";
        else if (level >= 10) cefr = "A2";
        
        List<LanguageStat> stats = new ArrayList<>();
        
        // Progress bar simulation (Level % 5 * 20)
        int progress = (level % 5) * 20; 
        if (progress == 0 && level > 0) progress = 100;
        
        // Pass CEFR and Level Num separately
        stats.add(new LanguageStat("English", cefr, level, progress));

        LanguageAdapter adapter = new LanguageAdapter(stats);
        rvLanguageStats.setAdapter(adapter);
    }

    // Inner classes for RecyclerView
    private static class LanguageStat {
        String name;
        String cefr;
        int levelNum;
        int progress;

        LanguageStat(String name, String cefr, int levelNum, int progress) {
            this.name = name;
            this.cefr = cefr;
            this.levelNum = levelNum;
            this.progress = progress;
        }
    }

    private class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.ViewHolder> {
        private List<LanguageStat> stats;

        LanguageAdapter(List<LanguageStat> stats) {
            this.stats = stats;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_language_stat, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            LanguageStat stat = stats.get(position);
            holder.tvName.setText(stat.name);
            holder.tvCefr.setText(stat.cefr);
            holder.tvLevelNum.setText("Level " + stat.levelNum);
            holder.pbProgress.setProgress(stat.progress);
            
            // Set Emoji Flag based on language name
            switch (stat.name) {
                case "English":
                    holder.tvFlag.setText("🇬🇧");
                    break;
                case "French":
                    holder.tvFlag.setText("🇫🇷");
                    break;
                case "Arabic":
                    holder.tvFlag.setText("🇸🇦");
                    break;
                default:
                    holder.tvFlag.setText("🏳️");
                    break;
            }
        }

        @Override
        public int getItemCount() {
            return stats.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvCefr, tvLevelNum, tvFlag;
            ProgressBar pbProgress;

            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_language_name);
                tvCefr = itemView.findViewById(R.id.tv_language_cefr);
                tvLevelNum = itemView.findViewById(R.id.tv_language_level_num);
                pbProgress = itemView.findViewById(R.id.pb_language_progress);
                tvFlag = itemView.findViewById(R.id.tv_language_flag);
            }
        }
    }
}
