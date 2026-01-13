package com.example.motivapp.Activities;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.motivapp.Helpers.DatabaseHelper;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.R;

public class LearningPathResultActivity extends AppCompatActivity {

    private TextView tvCalculatedLevel, tvRecommendationDetails;
    private Button btnStartLearning;
    private String targetLanguage, nativeLanguage, learningGoal, timeAvailability, skillsFocus, experienceLevel, calculatedLevel;
    private DatabaseHelper dbHelper;
    private PreferenceHelper preferenceHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_learning_path_result);

        dbHelper = new DatabaseHelper(this);
        preferenceHelper = new PreferenceHelper(this);

        targetLanguage = getIntent().getStringExtra("TARGET_LANGUAGE");
        nativeLanguage = getIntent().getStringExtra("NATIVE_LANGUAGE");
        learningGoal = getIntent().getStringExtra("LEARNING_GOAL");
        timeAvailability = getIntent().getStringExtra("TIME_AVAILABILITY");
        skillsFocus = getIntent().getStringExtra("SKILLS_FOCUS");
        experienceLevel = getIntent().getStringExtra("EXPERIENCE_LEVEL");
        calculatedLevel = getIntent().getStringExtra("CALCULATED_LEVEL");

        tvCalculatedLevel = findViewById(R.id.tv_calculated_level);
        tvRecommendationDetails = findViewById(R.id.tv_recommendation_details);
        btnStartLearning = findViewById(R.id.btn_start_learning);

        tvRecommendationDetails.setText(getString(R.string.assessment_result_details, calculatedLevel));
        if (calculatedLevel != null) {
            tvCalculatedLevel.setText(calculatedLevel);
        }

        btnStartLearning.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveLearningPath();
                // Navigate to TimeAvailabilityActivity
                Intent intent = new Intent(LearningPathResultActivity.this, TimeAvailabilityActivity.class);
                intent.putExtra("TARGET_LANGUAGE", targetLanguage);
                intent.putExtra("LEARNING_GOAL", learningGoal);
                intent.putExtra("SKILLS_FOCUS", skillsFocus);
                intent.putExtra("CALCULATED_LEVEL", calculatedLevel);
                startActivity(intent);
                finish();
            }
        });
    }
    private void saveLearningPath() {
        String userEmail = preferenceHelper.getUserEmail();
        if (userEmail == null) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_USER_EMAIL, userEmail);
        values.put(DatabaseHelper.COLUMN_TARGET_LANGUAGE, targetLanguage);
        values.put(DatabaseHelper.COLUMN_NATIVE_LANGUAGE, nativeLanguage);
        values.put(DatabaseHelper.COLUMN_LEARNING_GOAL, learningGoal);
        values.put(DatabaseHelper.COLUMN_TIME_AVAILABILITY, timeAvailability);
        values.put(DatabaseHelper.COLUMN_SKILLS_FOCUS, skillsFocus);
        values.put(DatabaseHelper.COLUMN_EXPERIENCE_LEVEL, calculatedLevel); // Use calculated level as the final level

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
