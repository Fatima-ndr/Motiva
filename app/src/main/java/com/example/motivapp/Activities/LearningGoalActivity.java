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

public class LearningGoalActivity extends AppCompatActivity {

    private MaterialCardView cardTravel, cardWork, cardStudies, cardCulture;
    private MaterialButton btnNext;
    private String selectedGoal = "";
    private String targetLanguage;
    private String nativeLanguage;
    private MaterialCardView selectedCard = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_learning_goal);

        targetLanguage = getIntent().getStringExtra("TARGET_LANGUAGE");
        nativeLanguage = getIntent().getStringExtra("NATIVE_LANGUAGE");

        cardTravel = findViewById(R.id.card_travel);
        cardWork = findViewById(R.id.card_work);
        cardStudies = findViewById(R.id.card_studies);
        cardCulture = findViewById(R.id.card_culture);
        btnNext = findViewById(R.id.btn_next);

        View.OnClickListener cardClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset previous selection
                if (selectedCard != null) {
                    selectedCard.setStrokeColor(ContextCompat.getColor(LearningGoalActivity.this, android.R.color.darker_gray));
                }

                // Set new selection
                MaterialCardView clickedCard = (MaterialCardView) v;
                clickedCard.setStrokeColor(ContextCompat.getColor(LearningGoalActivity.this, R.color.primary));
                selectedCard = clickedCard;

                // Update selected goal
                if (v.getId() == R.id.card_travel) {
                    selectedGoal = "Travel";
                } else if (v.getId() == R.id.card_work) {
                    selectedGoal = "Work";
                } else if (v.getId() == R.id.card_studies) {
                    selectedGoal = "Studies";
                } else if (v.getId() == R.id.card_culture) {
                    selectedGoal = "Culture";
                }
            }
        };

        cardTravel.setOnClickListener(cardClickListener);
        cardWork.setOnClickListener(cardClickListener);
        cardStudies.setOnClickListener(cardClickListener);
        cardCulture.setOnClickListener(cardClickListener);

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedGoal.isEmpty()) {
                    Toast.makeText(LearningGoalActivity.this, getString(R.string.please_select_goal), Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(LearningGoalActivity.this, SkillsFocusActivity.class);
                    intent.putExtra("TARGET_LANGUAGE", targetLanguage);
                    intent.putExtra("LEARNING_GOAL", selectedGoal);
                    startActivity(intent);
                }
            }
        });
    }
}
