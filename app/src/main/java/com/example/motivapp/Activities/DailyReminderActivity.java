package com.example.motivapp.Activities;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.example.motivapp.Helpers.DatabaseHelper;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.R;

public class DailyReminderActivity extends AppCompatActivity {

    private TimePicker timePicker;
    private MaterialButton btnSetReminder;
    private String targetLanguage, learningGoal, skillsFocus, calculatedLevel, timeAvailability;
    private DatabaseHelper dbHelper;
    private PreferenceHelper preferenceHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_reminder);

        dbHelper = new DatabaseHelper(this);
        preferenceHelper = new PreferenceHelper(this);

        targetLanguage = getIntent().getStringExtra("TARGET_LANGUAGE");
        learningGoal = getIntent().getStringExtra("LEARNING_GOAL");
        skillsFocus = getIntent().getStringExtra("SKILLS_FOCUS");
        calculatedLevel = getIntent().getStringExtra("CALCULATED_LEVEL");
        timeAvailability = getIntent().getStringExtra("TIME_AVAILABILITY");

        timePicker = findViewById(R.id.timePicker);
        btnSetReminder = findViewById(R.id.btn_set_reminder);
        
        timePicker.setIs24HourView(true);

        btnSetReminder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();
                String reminderTime = String.format("%02d:%02d", hour, minute);
                
                saveLearningPath(reminderTime);
                
                // Navigate to Dashboard
                Intent intent = new Intent(DailyReminderActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void saveLearningPath(String reminderTime) {
        String userEmail = preferenceHelper.getUserEmail();
        if (userEmail == null) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_USER_EMAIL, userEmail);
        values.put(DatabaseHelper.COLUMN_TARGET_LANGUAGE, targetLanguage);
        // Native language is no longer collected, defaulting to target language or empty
        values.put(DatabaseHelper.COLUMN_NATIVE_LANGUAGE, "N/A"); 
        values.put(DatabaseHelper.COLUMN_LEARNING_GOAL, learningGoal);
        values.put(DatabaseHelper.COLUMN_TIME_AVAILABILITY, timeAvailability);
        values.put(DatabaseHelper.COLUMN_SKILLS_FOCUS, skillsFocus);
        values.put(DatabaseHelper.COLUMN_EXPERIENCE_LEVEL, calculatedLevel);
        
        // Note: We might want to save reminderTime to DB or Preferences here if needed later
        // For now, we just save the learning path as requested

        // Save to UserLevels table
        ContentValues levelValues = new ContentValues();
        levelValues.put(DatabaseHelper.COLUMN_LEVEL_USER_EMAIL, userEmail);
        levelValues.put(DatabaseHelper.COLUMN_CALCULATED_LEVEL, calculatedLevel);
        db.insert(DatabaseHelper.TABLE_USER_LEVELS, null, levelValues);

        long result = db.insert(DatabaseHelper.TABLE_LEARNING_PATHS, null, values);
        db.close();

        if (result != -1) {
            Toast.makeText(this, R.string.learning_path_saved, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.error_saving_path, Toast.LENGTH_SHORT).show();
        }
    }
}
