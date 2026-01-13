package com.example.motivapp.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.example.motivapp.R;

public class ExperienceLevelActivity extends AppCompatActivity {

    private MaterialCardView cardBeginner, cardIntermediate, cardAdvanced;
    private MaterialButton btnStartAssessment;
    private String selectedLevel = "";
    private String targetLanguage, nativeLanguage, learningGoal, timeAvailability, skillsFocus;
    private MaterialCardView selectedCard = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_experience_level);

        targetLanguage = getIntent().getStringExtra("TARGET_LANGUAGE");
        nativeLanguage = getIntent().getStringExtra("NATIVE_LANGUAGE");
        learningGoal = getIntent().getStringExtra("LEARNING_GOAL");
        timeAvailability = getIntent().getStringExtra("TIME_AVAILABILITY");
        skillsFocus = getIntent().getStringExtra("SKILLS_FOCUS");

        cardBeginner = findViewById(R.id.card_beginner);
        cardIntermediate = findViewById(R.id.card_intermediate);
        cardAdvanced = findViewById(R.id.card_advanced);
        btnStartAssessment = findViewById(R.id.btn_start_assessment);

        View.OnClickListener cardClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset previous selection
                if (selectedCard != null) {
                    selectedCard.setStrokeColor(ContextCompat.getColor(ExperienceLevelActivity.this, android.R.color.darker_gray));
                }

                // Set new selection
                MaterialCardView clickedCard = (MaterialCardView) v;
                clickedCard.setStrokeColor(ContextCompat.getColor(ExperienceLevelActivity.this, R.color.primary));
                selectedCard = clickedCard;

                // Update selected level
                if (v.getId() == R.id.card_beginner) {
                    selectedLevel = "Beginner";
                } else if (v.getId() == R.id.card_intermediate) {
                    selectedLevel = "Intermediate";
                } else if (v.getId() == R.id.card_advanced) {
                    selectedLevel = "Advanced";
                }
            }
        };

        cardBeginner.setOnClickListener(cardClickListener);
        cardIntermediate.setOnClickListener(cardClickListener);
        cardAdvanced.setOnClickListener(cardClickListener);

        btnStartAssessment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedLevel.isEmpty()) {
                    Toast.makeText(ExperienceLevelActivity.this, getString(R.string.please_select_level), Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(ExperienceLevelActivity.this, LanguageAssessmentActivity.class);
                    intent.putExtra("TARGET_LANGUAGE", targetLanguage);
                    intent.putExtra("NATIVE_LANGUAGE", nativeLanguage);
                    intent.putExtra("LEARNING_GOAL", learningGoal);
                    intent.putExtra("TIME_AVAILABILITY", timeAvailability);
                    intent.putExtra("SKILLS_FOCUS", skillsFocus);
                    intent.putExtra("EXPERIENCE_LEVEL", selectedLevel);
                    startActivity(intent);
                }
            }
        });
    }
}
