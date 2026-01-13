package com.motiva.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.motivapp.R;

public class SkillsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_skills);

        setupSkillCards();
    }

    private void setupSkillCards() {
        // Removed Vocabulary and Translation
        findViewById(R.id.card_listening).setOnClickListener(v -> openSkillExercise("skills_listening.json"));
        findViewById(R.id.card_writing).setOnClickListener(v -> openSkillExercise("skills_writing.json"));
        findViewById(R.id.card_reading).setOnClickListener(v -> openSkillExercise("skills_reading.json"));
        findViewById(R.id.card_speaking).setOnClickListener(v -> openSkillExercise("skills_speaking.json"));
    }

    private void openSkillExercise(String jsonFileName) {
        String json = loadJSONFromAsset("lessons/" + jsonFileName);
        if (json != null) {
            Intent intent = new Intent(this, LessonActivity.class);
            intent.putExtra("LESSON_DATA", json);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Error loading exercise data", Toast.LENGTH_SHORT).show();
        }
    }

    private String loadJSONFromAsset(String fileName) {
        String json = null;
        try {
            java.io.InputStream is = getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (java.io.IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }
}
