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

public class TimeAvailabilityActivity extends AppCompatActivity {

    private MaterialCardView card10Min, card15Min, card30Min, card1Hour;
    private MaterialButton btnNext;
    private String selectedTime = "";
    private String targetLanguage, learningGoal, skillsFocus, calculatedLevel;
    private MaterialCardView selectedCard = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_time_availability);

        targetLanguage = getIntent().getStringExtra("TARGET_LANGUAGE");
        learningGoal = getIntent().getStringExtra("LEARNING_GOAL");
        skillsFocus = getIntent().getStringExtra("SKILLS_FOCUS");
        calculatedLevel = getIntent().getStringExtra("CALCULATED_LEVEL");

        card10Min = findViewById(R.id.card_10min);
        card15Min = findViewById(R.id.card_15min);
        card30Min = findViewById(R.id.card_30min);
        card1Hour = findViewById(R.id.card_1hour);
        btnNext = findViewById(R.id.btn_next);

        View.OnClickListener cardClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset previous selection
                if (selectedCard != null) {
                    selectedCard.setStrokeColor(ContextCompat.getColor(TimeAvailabilityActivity.this, android.R.color.darker_gray));
                }

                // Set new selection
                MaterialCardView clickedCard = (MaterialCardView) v;
                clickedCard.setStrokeColor(ContextCompat.getColor(TimeAvailabilityActivity.this, R.color.primary));
                selectedCard = clickedCard;

                // Update selected time
                if (v.getId() == R.id.card_10min) {
                    selectedTime = "10 min";
                } else if (v.getId() == R.id.card_15min) {
                    selectedTime = "15 min";
                } else if (v.getId() == R.id.card_30min) {
                    selectedTime = "30 min";
                } else if (v.getId() == R.id.card_1hour) {
                    selectedTime = "1 hour";
                }
            }
        };

        card10Min.setOnClickListener(cardClickListener);
        card15Min.setOnClickListener(cardClickListener);
        card30Min.setOnClickListener(cardClickListener);
        card1Hour.setOnClickListener(cardClickListener);

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedTime.isEmpty()) {
                    Toast.makeText(TimeAvailabilityActivity.this, getString(R.string.please_select_time), Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(TimeAvailabilityActivity.this, DailyReminderActivity.class);
                    intent.putExtra("TARGET_LANGUAGE", targetLanguage);
                    intent.putExtra("LEARNING_GOAL", learningGoal);
                    intent.putExtra("SKILLS_FOCUS", skillsFocus);
                    intent.putExtra("CALCULATED_LEVEL", calculatedLevel);
                    intent.putExtra("TIME_AVAILABILITY", selectedTime);
                    startActivity(intent);
                }
            }
        });
    }
}
