package com.example.motivapp.Activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.example.motivapp.Helpers.LocaleHelper;
import com.example.motivapp.R;

public class LanguageSelectionActivity extends AppCompatActivity {

    private MaterialCardView cardEnglish, cardFrench, cardArabic;
    private MaterialButton btnNext;
    private String selectedLanguage = "";
    private String nativeLanguage;
    private MaterialCardView selectedCard = null;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocaleForce(newBase, "en"));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language_selection);

        nativeLanguage = getIntent().getStringExtra("NATIVE_LANGUAGE");

        cardEnglish = findViewById(R.id.card_english);
        cardFrench = findViewById(R.id.card_french);
        cardArabic = findViewById(R.id.card_arabic);
        btnNext = findViewById(R.id.btn_next);

        View.OnClickListener cardClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset previous selection
                if (selectedCard != null) {
                    selectedCard.setStrokeColor(ContextCompat.getColor(LanguageSelectionActivity.this, android.R.color.darker_gray));
                }

                // Set new selection
                MaterialCardView clickedCard = (MaterialCardView) v;
                clickedCard.setStrokeColor(ContextCompat.getColor(LanguageSelectionActivity.this, R.color.primary));
                selectedCard = clickedCard;

                // Update selected language
                if (v.getId() == R.id.card_english) {
                    selectedLanguage = "English";
                } else if (v.getId() == R.id.card_french) {
                    selectedLanguage = "French";
                } else if (v.getId() == R.id.card_arabic) {
                    selectedLanguage = "Arabic";
                }
            }
        };

        cardEnglish.setOnClickListener(cardClickListener);
        cardFrench.setOnClickListener(cardClickListener);
        cardArabic.setOnClickListener(cardClickListener);

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedLanguage.isEmpty()) {
                    Toast.makeText(LanguageSelectionActivity.this, getString(R.string.please_select_language), Toast.LENGTH_SHORT).show();
                } else {
                    navigateToNextScreen(selectedLanguage);
                }
            }
        });
    }

    private void navigateToNextScreen(String targetLanguage) {
        // Set the app locale to the target language immediately
        String langCode = "en";
        if (targetLanguage.equals("French")) langCode = "fr";
        else if (targetLanguage.equals("Arabic")) langCode = "ar";
        
        LocaleHelper.setLocale(this, langCode);

        Intent intent = new Intent(LanguageSelectionActivity.this, LearningGoalActivity.class);
        intent.putExtra("TARGET_LANGUAGE", targetLanguage);
        startActivity(intent);
        finish(); // Finish so back button doesn't go back to selection with old locale
    }
}

