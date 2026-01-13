package com.motiva.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.motivapp.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LessonsListActivity extends AppCompatActivity {

    private TextView btnLanguageSelector;
    private ImageButton btnBack;

    // Map to hold lesson data relative to their ID string, e.g. "a1_1" -> Lesson
    private Map<String, Lesson> lessonMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lessons_list);

        initViews();
        setupLanguageSelector();
        
        // Load content for all levels
        loadLevelContent("A1");
        loadLevelContent("A2");
        loadLevelContent("B1");
        loadLevelContent("B2");
        loadLevelContent("C1");
        loadLevelContent("C2");
    }

    private void initViews() {
        btnLanguageSelector = findViewById(R.id.btn_language_selector);
        btnBack = findViewById(R.id.btn_back);
        
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupLanguageSelector() {
        btnLanguageSelector.setOnClickListener(v -> {
            String[] languages = {"🇬🇧 English", "🇫🇷 Français", "🇸🇦 العربية"};
            new AlertDialog.Builder(this)
                    .setTitle("Select Language")
                    .setItems(languages, (dialog, which) -> {
                        String selected = languages[which];
                        btnLanguageSelector.setText(selected.substring(0, 2)); // Just flag
                        Toast.makeText(this, "Language switched to " + selected, Toast.LENGTH_SHORT).show();
                        // Reload logic could go here
                    })
                    .show();
        });
    }

    private void loadLevelContent(String level) {
        // Construct filename, e.g., "en_A1.json"
        String fileName = "lessons/en_" + level + ".json";
        String jsonString = loadJSONFromAsset(fileName);

        if (jsonString != null) {
            try {
                JSONObject jsonObject = new JSONObject(jsonString);
                
                if (jsonObject.has("lessons")) {
                    JSONArray lessonsArray = jsonObject.getJSONArray("lessons");
                    
                    for (int i = 0; i < lessonsArray.length(); i++) {
                        JSONObject lessonObj = lessonsArray.getJSONObject(i);
                        
                        String id = lessonObj.optString("id"); // e.g. "a1_1"
                        String title = lessonObj.optString("title");
                        String icon = lessonObj.optString("icon");
                        
                        // Pass the whole lesson object content if needed for the next activity
                        setupNode(id, title, icon, lessonObj);
                    }
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void setupNode(String lessonId, String title, String icon, JSONObject lessonData) {
        // The view ID in XML is "lesson_" + lessonId (e.g., "lesson_a1_1")
        // But the JSON id is "a1_1", checking XML again:
        // XML ids are: lesson_a1_1
        
        String resName = "lesson_" + lessonId;
        int resId = getResources().getIdentifier(resName, "id", getPackageName());
        
        if (resId != 0) {
            View nodeView = findViewById(resId);
            if (nodeView != null) {
                TextView tvTitle = nodeView.findViewById(R.id.tv_lesson_title);
                TextView tvIcon = nodeView.findViewById(R.id.tv_lesson_icon);
                
                if (tvTitle != null) tvTitle.setText(title);
                if (tvIcon != null) tvIcon.setText(icon);
                
                // In a real app, check DB for progress using lessonId
                
                nodeView.setOnClickListener(v -> {
                    // Toast.makeText(LessonsListActivity.this, "Starting: " + title, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LessonsListActivity.this, LessonActivity.class);
                    intent.putExtra("LESSON_DATA", lessonData.toString());
                    startActivity(intent);
                });
            }
        }
    }

    private String loadJSONFromAsset(String fileName) {
        String json = null;
        try {
            InputStream is = getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            return null;
        }
        return json;
    }

    // Data class
    private static class Lesson {
        String title;
        String type;
        
        Lesson(String title, String type) {
            this.title = title;
            this.type = type;
        }
    }
}
