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

public class SkillsFocusActivity extends AppCompatActivity {

    private MaterialCardView cardWriting, cardListening, cardSpeaking, cardReading;
    private MaterialButton btnNext;
    private String selectedSkill = "";
    private String targetLanguage, nativeLanguage, learningGoal, timeAvailability;
    private MaterialCardView selectedCard = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_skills_focus);

        targetLanguage = getIntent().getStringExtra("TARGET_LANGUAGE");
        learningGoal = getIntent().getStringExtra("LEARNING_GOAL");
        // nativeLanguage is no longer needed as we switched locale
        // timeAvailability is now collected later

        cardWriting = findViewById(R.id.card_writing);
        cardListening = findViewById(R.id.card_listening);
        cardSpeaking = findViewById(R.id.card_speaking);
        cardReading = findViewById(R.id.card_reading);
        btnNext = findViewById(R.id.btn_next);

        View.OnClickListener cardClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset previous selection
                if (selectedCard != null) {
                    selectedCard.setStrokeColor(ContextCompat.getColor(SkillsFocusActivity.this, android.R.color.darker_gray));
                }

                // Set new selection
                MaterialCardView clickedCard = (MaterialCardView) v;
                clickedCard.setStrokeColor(ContextCompat.getColor(SkillsFocusActivity.this, R.color.primary));
                selectedCard = clickedCard;

                // Update selected skill
                if (v.getId() == R.id.card_writing) {
                    selectedSkill = "Writing";
                } else if (v.getId() == R.id.card_listening) {
                    selectedSkill = "Listening";
                } else if (v.getId() == R.id.card_speaking) {
                    selectedSkill = "Speaking";
                } else if (v.getId() == R.id.card_reading) {
                    selectedSkill = "Reading";
                }
            }
        };

        cardWriting.setOnClickListener(cardClickListener);
        cardListening.setOnClickListener(cardClickListener);
        cardSpeaking.setOnClickListener(cardClickListener);
        cardReading.setOnClickListener(cardClickListener);

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedSkill.isEmpty()) {
                    Toast.makeText(SkillsFocusActivity.this, getString(R.string.please_select_skill), Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(SkillsFocusActivity.this, ExperienceLevelActivity.class);
                    intent.putExtra("TARGET_LANGUAGE", targetLanguage);
                    intent.putExtra("LEARNING_GOAL", learningGoal);
                    intent.putExtra("SKILLS_FOCUS", selectedSkill);
                    startActivity(intent);
                }
            }
        });
    }
}
