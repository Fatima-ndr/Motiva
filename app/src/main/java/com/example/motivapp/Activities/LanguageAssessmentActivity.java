package com.example.motivapp.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.motivapp.Adapters.WordAdapter;
import com.example.motivapp.Models.Word;
import com.example.motivapp.R;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class LanguageAssessmentActivity extends AppCompatActivity {

    private RecyclerView rvWords;
    private MaterialButton btnNext;
    private TextView tvAssessmentTitle;
    private WordAdapter wordAdapter;
    private List<Word> currentWords;
    
    private String targetLanguage, nativeLanguage, learningGoal, timeAvailability, skillsFocus, experienceLevel;
    
    private int currentStage = 0; // 0: A1-A2, 1: B1-B2, 2: C1-C2
    private int scoreA = 0;
    private int scoreB = 0;
    private int scoreC = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language_assessment);

        // Retrieve intent data
        targetLanguage = getIntent().getStringExtra("TARGET_LANGUAGE");
        nativeLanguage = getIntent().getStringExtra("NATIVE_LANGUAGE");
        learningGoal = getIntent().getStringExtra("LEARNING_GOAL");
        timeAvailability = getIntent().getStringExtra("TIME_AVAILABILITY");
        skillsFocus = getIntent().getStringExtra("SKILLS_FOCUS");
        experienceLevel = getIntent().getStringExtra("EXPERIENCE_LEVEL");

        // Initialize Views
        rvWords = findViewById(R.id.rv_words);
        btnNext = findViewById(R.id.btn_finish_assessment); // Reusing ID, but logic changes
        tvAssessmentTitle = findViewById(R.id.tv_assessment_title);

        // Setup RecyclerView with Linear Layout
        rvWords.setLayoutManager(new LinearLayoutManager(this));
        
        currentWords = new ArrayList<>();
        wordAdapter = new WordAdapter(currentWords);
        rvWords.setAdapter(wordAdapter);

        loadStage(currentStage);

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleStageCompletion();
            }
        });
    }

    private void loadStage(int stage) {
        currentWords.clear();
        String[] wordsArray;
        String stageTitle;

        if (stage == 0) {
            wordsArray = getResources().getStringArray(R.array.words_a1_a2);
            stageTitle = getString(R.string.assessment_stage_1);
        } else if (stage == 1) {
            wordsArray = getResources().getStringArray(R.array.words_b1_b2);
            stageTitle = getString(R.string.assessment_stage_2);
        } else {
            wordsArray = getResources().getStringArray(R.array.words_c1_c2);
            stageTitle = getString(R.string.assessment_stage_3);
        }

        tvAssessmentTitle.setText(stageTitle);

        // Populate words
        for (String wordText : wordsArray) {
            // For now, we use the word as both target and native representation or just display one
            // The Adapter expects Word objects. We'll use the wordText for both fields or handle it in adapter.
            // Assuming WordAdapter displays 'targetWord'.
            currentWords.add(new Word(wordText, "", "Stage " + stage, targetLanguage));
        }
        
        wordAdapter.notifyDataSetChanged();
        
        // Update button text
        if (stage == 2) {
            btnNext.setText(getString(R.string.finish));
        } else {
            btnNext.setText(getString(R.string.next));
        }
    }

    private void handleStageCompletion() {
        int checkedCount = 0;
        for (Word word : currentWords) {
            if (word.isChecked()) {
                checkedCount++;
            }
        }

        if (currentStage == 0) {
            scoreA = checkedCount;
            currentStage++;
            loadStage(currentStage);
        } else if (currentStage == 1) {
            scoreB = checkedCount;
            currentStage++;
            loadStage(currentStage);
        } else {
            scoreC = checkedCount;
            finishAssessment();
        }
    }

    private void finishAssessment() {
        String calculatedLevel = calculateFinalLevel();
        
        Intent intent = new Intent(LanguageAssessmentActivity.this, LearningPathResultActivity.class);
        intent.putExtra("TARGET_LANGUAGE", targetLanguage);
        intent.putExtra("NATIVE_LANGUAGE", nativeLanguage);
        intent.putExtra("LEARNING_GOAL", learningGoal);
        intent.putExtra("TIME_AVAILABILITY", timeAvailability);
        intent.putExtra("SKILLS_FOCUS", skillsFocus);
        intent.putExtra("EXPERIENCE_LEVEL", experienceLevel);
        intent.putExtra("CALCULATED_LEVEL", calculatedLevel);
        startActivity(intent);
        finish();
    }

    private String calculateFinalLevel() {
        // Logic provided:
        // < 8 words A1–A2 → A1
        // ≥ 10 words A1–A2 + < 8 words B1–B2 → A2
        // ≥ 8 words B1–B2 → B1
        // ≥ 12 words B1–B2 → B2
        // ≥ 8 words C1–C2 → C1
        // ≥ 14 words C1–C2 → C2

        // We check from highest to lowest to ensure the highest qualified level is returned.
        
        if (scoreC >= 14) return "C2";
        if (scoreC >= 8) return "C1";
        
        if (scoreB >= 12) return "B2";
        if (scoreB >= 8) return "B1";
        
        if (scoreA >= 10 && scoreB < 8) return "A2";
        
        // Default fallback (covers < 8 A1-A2, and other gaps like 8-9 A1-A2)
        return "A1";
    }
}
