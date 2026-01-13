package com.motiva.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.motivapp.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    // UI Components
    private TextView tvGameTitle, tvInstruction, tvTimer, tvScore;
    private ImageButton btnClose;
    private Button btnReset, btnSwitchGame;
    
    // Containers
    private View containerGameContent;
    private GridLayout gridGame;
    private LinearLayout layoutScramble;
    
    // Scramble UI
    private ImageView ivScrambleImage;
    private TextView tvScrambleWord;
    private ChipGroup groupScrambleLetters;

    // Logic
    private enum GameMode { MATCH, SCRAMBLE }
    private GameMode currentMode = GameMode.MATCH;
    private CountDownTimer timer;
    private int score = 0;
    
    // Match Data
    private Map<String, String> wordPairs;
    private List<String> gridItems;
    private Button firstSelectedButton = null;
    private boolean isProcessingMatch = false;
    private int matchesFound = 0;
    private int totalMatchPairs = 6;
    
    // Scramble Data
    private List<ScrambleItem> scrambleItems;
    private ScrambleItem currentScrambleItem;
    private StringBuilder currentScrambleGuess;
    private int scrambleIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        initViews();
        setupData();
        
        btnClose.setOnClickListener(v -> finish());
        btnReset.setOnClickListener(v -> restartGame());
        btnSwitchGame.setOnClickListener(v -> toggleGameMode());
        
        startGame();
    }

    private void initViews() {
        tvGameTitle = findViewById(R.id.tv_game_title);
        tvInstruction = findViewById(R.id.tv_game_instruction);
        tvTimer = findViewById(R.id.tv_timer);
        tvScore = findViewById(R.id.tv_score);
        btnClose = findViewById(R.id.btn_close);
        btnReset = findViewById(R.id.btn_reset);
        btnSwitchGame = findViewById(R.id.btn_switch_game);
        
        gridGame = findViewById(R.id.grid_game);
        layoutScramble = findViewById(R.id.layout_scramble);
        
        ivScrambleImage = findViewById(R.id.iv_scramble_image);
        tvScrambleWord = findViewById(R.id.tv_scramble_word);
        groupScrambleLetters = findViewById(R.id.group_scramble_letters);
    }
    
    private void setupData() {
        // Match Data
        wordPairs = new HashMap<>();
        wordPairs.put("Cat", "Chat");
        wordPairs.put("Dog", "Chien");
        wordPairs.put("Apple", "Pomme");
        wordPairs.put("Water", "Eau");
        wordPairs.put("Bread", "Pain");
        wordPairs.put("Mother", "Mère");
        
        // Scramble Data (using available images)
        scrambleItems = new ArrayList<>();
        scrambleItems.add(new ScrambleItem("Cat", "img_cat"));
        scrambleItems.add(new ScrambleItem("Dog", "img_dog"));
        scrambleItems.add(new ScrambleItem("Apple", "img_apple"));
        scrambleItems.add(new ScrambleItem("Water", "img_water"));
        scrambleItems.add(new ScrambleItem("Bread", "img_bread"));
        scrambleItems.add(new ScrambleItem("Bird", "img_bird"));
    }

    private void toggleGameMode() {
        if (currentMode == GameMode.MATCH) {
            currentMode = GameMode.SCRAMBLE;
        } else {
            currentMode = GameMode.MATCH;
        }
        startGame();
    }
    
    private void restartGame() {
        startGame();
    }

    private void startGame() {
        if (timer != null) timer.cancel();
        score = 0;
        tvScore.setText("Score: 0");
        btnReset.setVisibility(View.GONE);
        startTimer();

        if (currentMode == GameMode.MATCH) {
            setupMatchMode();
        } else {
            setupScrambleMode();
        }
    }
    
    // =============================================================================================
    // MATCH MODE
    // =============================================================================================
    
    private void setupMatchMode() {
        tvGameTitle.setText("Memory Match");
        tvInstruction.setText("Find the matching pairs");
        gridGame.setVisibility(View.VISIBLE);
        layoutScramble.setVisibility(View.GONE);
        
        gridGame.removeAllViews();
        firstSelectedButton = null;
        matchesFound = 0;
        isProcessingMatch = false;

        gridItems = new ArrayList<>();
        for (Map.Entry<String, String> entry : wordPairs.entrySet()) {
            gridItems.add(entry.getKey());
            gridItems.add(entry.getValue());
        }
        Collections.shuffle(gridItems);
        
        int margin = 8;
        for (String text : gridItems) {
            Button button = new Button(this);
            button.setText(text);
            button.setAllCaps(false);
            button.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
            button.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(margin, margin, margin, margin);
            button.setLayoutParams(params);
            
            button.setOnClickListener(v -> handleMatchCardClick((Button) v));
            gridGame.addView(button);
        }
    }
    
    private void handleMatchCardClick(Button clicked) {
        if (isProcessingMatch || clicked == firstSelectedButton || clicked.getVisibility() == View.INVISIBLE) return;
        
        clicked.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary));
        clicked.setTextColor(Color.WHITE);
        
        if (firstSelectedButton == null) {
            firstSelectedButton = clicked;
        } else {
            isProcessingMatch = true;
            checkMatch(firstSelectedButton, clicked);
        }
    }
    
    private void checkMatch(Button btn1, Button btn2) {
        String txt1 = btn1.getText().toString();
        String txt2 = btn2.getText().toString();
        
        boolean isMatch = false;
        if (wordPairs.containsKey(txt1) && wordPairs.get(txt1).equals(txt2)) isMatch = true;
        else if (wordPairs.containsKey(txt2) && wordPairs.get(txt2).equals(txt1)) isMatch = true;
        
        if (isMatch) {
            matchesFound++;
            score += 10;
            tvScore.setText("Score: " + score);
            
            new Handler().postDelayed(() -> {
                btn1.setVisibility(View.INVISIBLE);
                btn2.setVisibility(View.INVISIBLE);
                firstSelectedButton = null;
                isProcessingMatch = false;
                if (matchesFound == totalMatchPairs) endGame(true);
            }, 500);
        } else {
            new Handler().postDelayed(() -> {
                btn1.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
                btn1.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                btn2.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
                btn2.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                firstSelectedButton = null;
                isProcessingMatch = false;
            }, 1000);
        }
    }

    // =============================================================================================
    // SCRAMBLE MODE
    // =============================================================================================
    
    private void setupScrambleMode() {
        tvGameTitle.setText("Word Scramble");
        tvInstruction.setText("Unscramble the word");
        gridGame.setVisibility(View.GONE);
        layoutScramble.setVisibility(View.VISIBLE);
        
        Collections.shuffle(scrambleItems);
        scrambleIndex = 0;
        loadNextScramble();
    }
    
    private void loadNextScramble() {
        if (scrambleIndex >= scrambleItems.size()) {
            endGame(true);
            return;
        }
        
        currentScrambleItem = scrambleItems.get(scrambleIndex);
        currentScrambleGuess = new StringBuilder();
        
        int resId = getResources().getIdentifier(currentScrambleItem.imageName, "drawable", getPackageName());
        if (resId != 0) ivScrambleImage.setImageResource(resId);
        
        updateScrambleText();
        
        // Setup letter chips
        groupScrambleLetters.removeAllViews();
        List<Character> chars = new ArrayList<>();
        for (char c : currentScrambleItem.word.toUpperCase().toCharArray()) chars.add(c);
        Collections.shuffle(chars);
        
        for (Character c : chars) {
            Chip chip = new Chip(this);
            chip.setText(String.valueOf(c));
            chip.setCheckable(false);
            chip.setClickable(true);
            chip.setChipBackgroundColorResource(R.color.white);
            chip.setTextAppearance(this, android.R.style.TextAppearance_Large);
            
            chip.setOnClickListener(v -> {
                currentScrambleGuess.append(c);
                groupScrambleLetters.removeView(chip);
                updateScrambleText();
                checkScrambleWin();
            });
            
            groupScrambleLetters.addView(chip);
        }
    }
    
    private void updateScrambleText() {
        StringBuilder display = new StringBuilder();
        for (int i = 0; i < currentScrambleGuess.length(); i++) {
            display.append(currentScrambleGuess.charAt(i)).append(" ");
        }
        for (int i = 0; i < currentScrambleItem.word.length() - currentScrambleGuess.length(); i++) {
             display.append("_ ");
        }
        tvScrambleWord.setText(display.toString().trim());
    }
    
    private void checkScrambleWin() {
        if (currentScrambleGuess.length() == currentScrambleItem.word.length()) {
            if (currentScrambleGuess.toString().equalsIgnoreCase(currentScrambleItem.word)) {
                // Correct
                Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
                score += 20;
                tvScore.setText("Score: " + score);
                new Handler().postDelayed(() -> {
                    scrambleIndex++;
                    loadNextScramble();
                }, 1000);
            } else {
                // Incorrect - Reset
                Toast.makeText(this, "Wrong! Try again", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(this::loadNextScramble, 1000); // Reload current
            }
        }
    }

    // =============================================================================================
    // COMMON
    // =============================================================================================
    
    private void startTimer() {
        timer = new CountDownTimer(60000, 1000) {
            public void onTick(long millis) {
                tvTimer.setText(String.format("00:%02d", millis / 1000));
            }
            public void onFinish() {
                tvTimer.setText("00:00");
                endGame(false);
            }
        }.start();
    }
    
    private void endGame(boolean win) {
        if (timer != null) timer.cancel();
        String msg = win ? "You Win! Final Score: " + score : "Time's Up! Final Score: " + score;
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        btnReset.setVisibility(View.VISIBLE);
        gridGame.setEnabled(false); // simple way, ideally disable childs
        groupScrambleLetters.removeAllViews();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }

    private static class ScrambleItem {
        String word;
        String imageName;
        ScrambleItem(String w, String i) { word=w; imageName=i; }
    }
}
