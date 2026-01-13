package com.motiva.ui;

import android.content.res.AssetFileDescriptor;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.motivapp.R;
import com.example.motivapp.Helpers.DatabaseHelper;
import com.example.motivapp.Helpers.PreferenceHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LessonActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView tvInstruction;
    private FrameLayout containerContent;
    private Button btnAction;
    private ImageButton btnClose;

    private JSONArray exercises;
    private int currentIndex = 0;
    private boolean isChecking = true;
    private MediaPlayer mediaPlayer;

    private DatabaseHelper dbHelper;
    private PreferenceHelper prefHelper;
    private TextView tvXp;
    private int sessionXpGained = 0;

    // State tracking
    private int selectedOptionIndex = -1;
    private List<Integer> selectedOrder = new ArrayList<>();
    private List<Integer> matchedPairs = new ArrayList<>();
    private View selectedPairView = null;
    private int selectedPairIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        initViews();
        
        dbHelper = new DatabaseHelper(this);
        prefHelper = new PreferenceHelper(this);
        loadLessonData();
        showExercise();
    }

    private void initViews() {
        progressBar = findViewById(R.id.progress_bar_lesson);
        tvInstruction = findViewById(R.id.tv_instruction);
        tvXp = findViewById(R.id.tv_xp);
        containerContent = findViewById(R.id.container_exercise_content);
        btnAction = findViewById(R.id.btn_action);
        btnClose = findViewById(R.id.btn_close);

        btnClose.setOnClickListener(v -> finish());
        btnAction.setOnClickListener(v -> onActionClicked());
    }

    private void loadLessonData() {
        String lessonData = getIntent().getStringExtra("LESSON_DATA");
        if (lessonData == null) {
            finish();
            return;
        }
        try {
            JSONObject jsonObject = new JSONObject(lessonData);
            exercises = jsonObject.optJSONArray("exercises");
            if (exercises != null) {
                progressBar.setMax(exercises.length());
            }
        } catch (JSONException e) {
            e.printStackTrace();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void showExercise() {
        if (currentIndex >= exercises.length()) {
            // Lesson Complete!
            String email = prefHelper.getUserEmail();
            if (email != null) {
                dbHelper.incrementUserLevel(email);
            }
            Toast.makeText(this, "Lesson Completed! Level Up!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        containerContent.removeAllViews();
        isChecking = true;
        btnAction.setText("CHECK");
        btnAction.setBackgroundTintList(getColorStateList(R.color.background)); // Reset (gray-ish default)
        btnAction.setEnabled(false); // Disable until selection
        progressBar.setProgress(currentIndex);
        
        // Reset state
        selectedOptionIndex = -1;
        selectedOrder.clear();
        matchedPairs.clear();
        selectedPairView = null;
        selectedPairIndex = -1;

        try {
            JSONObject exercise = exercises.getJSONObject(currentIndex);
            String type = exercise.optString("type");
            String instruction = exercise.optString("instruction");

            if (type.equals("learn")) {
                instruction = "New word"; 
                isChecking = false; 
                btnAction.setText("CONTINUE");
                btnAction.setEnabled(true);
                btnAction.setBackgroundTintList(getColorStateList(R.color.primary));
            }
            
            tvInstruction.setText(instruction != null && !instruction.isEmpty() ? instruction : "Complete the exercise");

            LayoutInflater inflater = LayoutInflater.from(this);
            View exerciseView = null;
            
            switch (type) {
                case "learn":
                    exerciseView = setupLearnView(inflater, exercise);
                    break;
                case "match_image":
                    exerciseView = setupMatchImageView(inflater, exercise);
                    break;
                case "listen_select":
                    exerciseView = setupListenSelectView(inflater, exercise);
                    break;
                case "fill_blank":
                    exerciseView = setupFillBlankView(inflater, exercise);
                    break;
                case "order_words":
                    exerciseView = setupOrderWordsView(inflater, exercise);
                    break;
                case "tap_pairs":
                    exerciseView = setupTapPairsView(inflater, exercise);
                    isChecking = false; // Tap pairs auto-checks, button just continues when done
                    btnAction.setText("CONTINUE"); // Initially disabled
                    btnAction.setEnabled(false);
                    break;
                case "speak":
                    exerciseView = setupSpeakView(inflater, exercise);
                    break;
                default:
                    TextView tv = new TextView(this);
                    tv.setText("Unknown type: " + type);
                    exerciseView = tv;
                    btnAction.setEnabled(true);
            }

            if (exerciseView != null) {
                containerContent.addView(exerciseView);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // ---------------------------------------------------------------------------------------------
    // SETUP VIEWS
    // ---------------------------------------------------------------------------------------------

    private View setupLearnView(LayoutInflater inflater, JSONObject data) {
        View view = inflater.inflate(R.layout.layout_exercise_learn, containerContent, false);
        
        ImageView ivImage = view.findViewById(R.id.iv_image);
        TextView tvWord = view.findViewById(R.id.tv_word);
        ImageButton btnAudio = view.findViewById(R.id.btn_audio);
        TextView tvSentence = view.findViewById(R.id.tv_sentence);

        int imageResId = getResources().getIdentifier(data.optString("image"), "drawable", getPackageName());
        if (imageResId != 0) {
            ivImage.setImageResource(imageResId);
        } else {
            ivImage.setVisibility(View.GONE);
        }

        tvWord.setText(data.optString("word"));
        tvSentence.setText(data.optString("sentence"));

        String audioName = data.optString("audio");
        if (audioName != null && !audioName.isEmpty()) {
            btnAudio.setOnClickListener(v -> playAudio(audioName));
        } else {
            btnAudio.setVisibility(View.GONE);
        }

        return view;
    }

    private View setupMatchImageView(LayoutInflater inflater, JSONObject data) {
        View view = inflater.inflate(R.layout.layout_exercise_match_image, containerContent, false);

        TextView tvWord = view.findViewById(R.id.tv_word);
        ImageButton btnAudio = view.findViewById(R.id.btn_audio);
        GridLayout grid = view.findViewById(R.id.grid_options);

        tvWord.setText(data.optString("word"));
        String audio = data.optString("audio");
        if (!audio.isEmpty()) {
            btnAudio.setOnClickListener(v -> playAudio(audio));
        } else {
            btnAudio.setVisibility(View.GONE);
        }

        JSONArray options = data.optJSONArray("options");
        if (options != null) {
            for (int i = 0; i < options.length(); i++) {
                String imgName = options.optString(i);
                int finalI = i;

                View optionView = inflater.inflate(R.layout.item_exercise_match_option, grid, false);
                ImageView ivOption = optionView.findViewById(R.id.iv_option_image);
                
                int resId = getResources().getIdentifier(imgName, "drawable", getPackageName());
                if (resId != 0) ivOption.setImageResource(resId);
                
                optionView.setOnClickListener(v -> {
                    // Reset all
                    for (int k = 0; k < grid.getChildCount(); k++) {
                        View child = grid.getChildAt(k);
                        child.setBackgroundResource(R.drawable.bg_option_default);
                    }
                    // Highlight selected
                    optionView.setBackgroundResource(R.drawable.bg_option_selected);
                    selectedOptionIndex = finalI;
                    btnAction.setEnabled(true);
                    btnAction.setBackgroundTintList(getColorStateList(R.color.primary));
                });
                
                grid.addView(optionView);
            }
        }
        return view;
    }

    private View setupListenSelectView(LayoutInflater inflater, JSONObject data) {
        View view = inflater.inflate(R.layout.layout_exercise_listen_select, containerContent, false);
        
        ImageButton btnAudioBig = view.findViewById(R.id.btn_audio_big);
        LinearLayout optionsContainer = view.findViewById(R.id.container_options);
        
        String audio = data.optString("audio");
        btnAudioBig.setOnClickListener(v -> playAudio(audio));

        JSONArray options = data.optJSONArray("options");
        if (options != null) {
            for (int i = 0; i < options.length(); i++) {
                String optionText = options.optString(i);
                int finalI = i;

                TextView optionView = (TextView) inflater.inflate(R.layout.item_exercise_text_option, optionsContainer, false);
                optionView.setText(optionText);

                optionView.setOnClickListener(v -> {
                    for (int k = 0; k < optionsContainer.getChildCount(); k++) {
                        optionsContainer.getChildAt(k).setBackgroundResource(R.drawable.bg_option_default);
                    }
                    optionView.setBackgroundResource(R.drawable.bg_option_selected);
                    selectedOptionIndex = finalI;
                    btnAction.setEnabled(true);
                    btnAction.setBackgroundTintList(getColorStateList(R.color.primary));
                });

                optionsContainer.addView(optionView);
            }
        }
        return view;
    }

    private View setupFillBlankView(LayoutInflater inflater, JSONObject data) {
        View view = inflater.inflate(R.layout.layout_exercise_fill_blank, containerContent, false);
        
        TextView tvSentence = view.findViewById(R.id.tv_sentence);
        LinearLayout optionsContainer = view.findViewById(R.id.container_options);
        
        tvSentence.setText(data.optString("sentence"));
        
        JSONArray options = data.optJSONArray("options");
        if (options != null) {
            for (int i = 0; i < options.length(); i++) {
                String optionText = options.optString(i);
                int finalI = i;

                TextView optionView = (TextView) inflater.inflate(R.layout.item_exercise_text_option, optionsContainer, false);
                optionView.setText(optionText);

                optionView.setOnClickListener(v -> {
                    for (int k = 0; k < optionsContainer.getChildCount(); k++) {
                        optionsContainer.getChildAt(k).setBackgroundResource(R.drawable.bg_option_default);
                    }
                    optionView.setBackgroundResource(R.drawable.bg_option_selected);
                    selectedOptionIndex = finalI;
                    btnAction.setEnabled(true);
                    btnAction.setBackgroundTintList(getColorStateList(R.color.primary));
                });
                optionsContainer.addView(optionView);
            }
        }
        return view;
    }
    
    private View setupOrderWordsView(LayoutInflater inflater, JSONObject data) {
        View view = inflater.inflate(R.layout.layout_exercise_order_words, containerContent, false);
        
        ViewGroup resultContainer = view.findViewById(R.id.container_result);
        GridLayout sourceGrid = view.findViewById(R.id.grid_source);
        
        JSONArray words = data.optJSONArray("words");
        if (words != null) {
             for (int i = 0; i < words.length(); i++) {
                 String w = words.optString(i);
                 int finalI = i; // Original index
                 
                 TextView wordView = (TextView) inflater.inflate(R.layout.item_exercise_word_chip, sourceGrid, false);
                 wordView.setText(w);
                 
                 wordView.setOnClickListener(v -> {
                     if (selectedOrder.contains(finalI)) {
                         // Remove from result, add back to source
                         selectedOrder.remove((Integer) finalI);
                         resultContainer.removeView(wordView);
                         sourceGrid.addView(wordView);
                         wordView.setBackgroundResource(R.drawable.bg_option_default);
                     } else {
                         // Add to result, remove from source
                         selectedOrder.add(finalI);
                         sourceGrid.removeView(wordView);
                         resultContainer.addView(wordView);
                         wordView.setBackgroundResource(R.drawable.bg_option_selected);
                     }
                     
                     btnAction.setEnabled(!selectedOrder.isEmpty());
                     if (!selectedOrder.isEmpty()) 
                         btnAction.setBackgroundTintList(getColorStateList(R.color.primary));
                     else 
                         btnAction.setBackgroundTintList(getColorStateList(R.color.background));
                 });
                 
                 sourceGrid.addView(wordView);
             }
        }
        return view;
    }
    
    private View setupTapPairsView(LayoutInflater inflater, JSONObject data) {
        View view = inflater.inflate(R.layout.layout_exercise_tap_pairs, containerContent, false);
        GridLayout grid = view.findViewById(R.id.grid_pairs);
        
        JSONArray pairs = data.optJSONArray("pairs");
        List<PairItem> items = new ArrayList<>();
        
        if (pairs != null) {
            for (int i = 0; i < pairs.length(); i++) {
                JSONObject p = pairs.optJSONObject(i);
                items.add(new PairItem(p.optString("word"), i, true));
                items.add(new PairItem(p.optString("image"), i, false));
            }
        }
        Collections.shuffle(items);

        for (PairItem item : items) {
             LinearLayout card = (LinearLayout) inflater.inflate(R.layout.item_exercise_pair_card, grid, false);
             TextView tv = card.findViewById(R.id.tv_pair_text);
             ImageView iv = card.findViewById(R.id.iv_pair_image);
             
             if (item.isText) {
                 tv.setText(item.textOrImage);
                 tv.setVisibility(View.VISIBLE);
                 iv.setVisibility(View.GONE);
             } else {
                 int resId = getResources().getIdentifier(item.textOrImage, "drawable", getPackageName());
                 if (resId != 0) iv.setImageResource(resId);
                 iv.setVisibility(View.VISIBLE);
                 tv.setVisibility(View.GONE);
             }
             
             card.setOnClickListener(v -> {
                 if (matchedPairs.contains(item.pairId)) return;
                 
                 if (selectedPairView == null) {
                     // First selection
                     selectedPairView = card;
                     selectedPairIndex = item.pairId;
                     card.setBackgroundResource(R.drawable.bg_option_selected);
                 } else {
                     // Second selection
                     if (selectedPairView == card) {
                         // Deselect
                         selectedPairView = null;
                         selectedPairIndex = -1;
                         card.setBackgroundResource(R.drawable.bg_option_default);
                         return;
                     }
                     
                     if (item.pairId == selectedPairIndex) {
                         // Match!
                         card.setVisibility(View.INVISIBLE);
                         selectedPairView.setVisibility(View.INVISIBLE);
                         matchedPairs.add(item.pairId);
                         selectedPairView = null;
                         selectedPairIndex = -1;
                         
                         if (matchedPairs.size() == pairs.length()) {
                             btnAction.setText("CONTINUE");
                             btnAction.setEnabled(true);
                             btnAction.setBackgroundTintList(getColorStateList(R.color.primary));
                         }
                     } else {
                         // Mismatch
                         Toast.makeText(this, "Try again", Toast.LENGTH_SHORT).show();
                         View prev = selectedPairView;
                         // Ideally delay this reset so user sees the red
                         prev.setBackgroundResource(R.drawable.bg_option_incorrect);
                         card.setBackgroundResource(R.drawable.bg_option_incorrect);
                         
                         final View finalPrev = prev;
                         final View finalCard = card;
                         v.postDelayed(() -> {
                             finalPrev.setBackgroundResource(R.drawable.bg_option_default);
                             finalCard.setBackgroundResource(R.drawable.bg_option_default);
                         }, 500);

                         selectedPairView = null;
                         selectedPairIndex = -1;
                     }
                 }
             });
             
             grid.addView(card);
        }
        return view;
    }

    private View setupSpeakView(LayoutInflater inflater, JSONObject data) {
         View view = inflater.inflate(R.layout.layout_exercise_speak, containerContent, false);
         
         TextView tvSentence = view.findViewById(R.id.tv_sentence);
         ImageButton btnMic = view.findViewById(R.id.btn_mic);
         TextView tvMicStatus = view.findViewById(R.id.tv_mic_status);
         Button btnListen = view.findViewById(R.id.btn_listen_example);
         
         tvSentence.setText(data.optString("sentence"));
         
         final boolean[] isRecording = {false};
         btnMic.setOnClickListener(v -> {
             if (!isRecording[0]) {
                 isRecording[0] = true;
                 btnMic.setBackgroundTintList(ColorStateList.valueOf(Color.RED));
                 tvMicStatus.setText("Listening...");
                 
                 // Simulate success after delay
                 v.postDelayed(() -> {
                     isRecording[0] = false;
                     btnMic.setBackgroundTintList(getColorStateList(R.color.primary));
                     tvMicStatus.setText("Tap to speak");
                     
                     // Auto-select 'correct' for simulation
                     btnAction.setEnabled(true);
                     btnAction.setBackgroundTintList(getColorStateList(R.color.primary));
                     onActionClicked(); // Auto checking for effect
                 }, 2000);
             }
         });
         
         String audio = data.optString("audio");
         if (audio != null && !audio.isEmpty()) {
              btnListen.setVisibility(View.VISIBLE);
              btnListen.setOnClickListener(v -> playAudio(audio));
         } else {
              btnListen.setVisibility(View.GONE);
         }

         return view;
    }

    private static class PairItem {
        String textOrImage;
        int pairId;
        boolean isText;
        PairItem(String s, int id, boolean t) { textOrImage=s; pairId=id; isText=t; }
    }

    // ---------------------------------------------------------------------------------------------
    // LOGIC
    // ---------------------------------------------------------------------------------------------

    private void onActionClicked() {
        if (isChecking) {
             checkAnswer();
        } else {
            // Next
            currentIndex++;
            showExercise();
        }
    }
    
    private void checkAnswer() {
        boolean correct = false;
        try {
            JSONObject ex = exercises.getJSONObject(currentIndex);
            String type = ex.optString("type");

            if (type.equals("match_image") || type.equals("listen_select") || type.equals("fill_blank")) {
                int answerIndex = ex.optInt("answer");
                if (selectedOptionIndex == answerIndex) correct = true;
            } else if (type.equals("order_words")) {
                JSONArray ansArray = ex.optJSONArray("answer");
                if (ansArray != null && ansArray.length() == selectedOrder.size()) {
                    correct = true;
                    for (int i=0; i<ansArray.length(); i++) {
                        if (ansArray.getInt(i) != selectedOrder.get(i)) {
                            correct = false; break;
                        }
                    }
                }
            } else if (type.equals("tap_pairs")) {
                correct = true; // Auto-checked
            } else if (type.equals("speak")) {
                correct = true; // Always correct for MVP simulation
            }

        } catch (JSONException e) { e.printStackTrace(); }

        if (correct) {
            Toast.makeText(this, "Correct! 🎉", Toast.LENGTH_SHORT).show();
            btnAction.setText("CONTINUE");
            btnAction.setBackgroundTintList(ColorStateList.valueOf(0xFF58CC02)); // Green
            isChecking = false;
            
            // Gain XP
            String email = prefHelper.getUserEmail();
            if (email != null) {
                dbHelper.addXToUser(email, 10); // +10 XP per correct answer
                sessionXpGained += 10;
                tvXp.setText("💎 " + sessionXpGained);
                
                // Track Daily XP
                prefHelper.addDailyXp(10);
                
                // Check Daily Goal
                checkDailyGoal(email);
            }
        } else {
             Toast.makeText(this, "Incorrect, try again.", Toast.LENGTH_SHORT).show();
             // In a real app we might show the correct answer or disable 'Check'
        }
    }
    
    private void checkDailyGoal(String email) {
        // We need to fetch the daily goal from DB. 
        // Ideally this should be cached or passed in intent, but querying for now is safe for MVP.
        android.database.Cursor cursor = dbHelper.getUserStats(email);
        int goal = 10; // Default
        if (cursor != null && cursor.moveToFirst()) {
             // We need to query the 'daily_goal' column, but getUserStats only returns 3 columns.
             // We'll trust the plan and just fetch profile for full object or add method.
             // For safety/speed, let's use a quick query or fetch full profile.
             // Actually, the user can set the goal in ProfileActivity. Let's assume default 10 if we can't get it easily
             // Or better, let's look at what we have. 
             // We should query full profile or specific column.
        }
        if (cursor != null) cursor.close();
        
        // Better approach: Query just the goal
        // But since we can't easily modify helpers safely blindly, let's stick to reading 'daily_goal' if available or default 10
        // Wait, I can use SQLiteAuthHelper.getUserProfile if I had it here, or query myself.
        // Let's instantiate AuthHelper as well.
        com.example.motivapp.Helpers.SQLiteAuthHelper authHelper = new com.example.motivapp.Helpers.SQLiteAuthHelper(this);
        android.database.Cursor profileCursor = authHelper.getUserProfile(email);
        
        if (profileCursor != null && profileCursor.moveToFirst()) {
            goal = profileCursor.getInt(profileCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DAILY_GOAL));
            profileCursor.close();
        }
        
        int currentDailyXp = prefHelper.getDailyXp();
        
        // Check if just reached (or exceeded slightly on this turn). 
        // To avoid spamming, we could check if (current - 10) < goal && current >= goal
        if (currentDailyXp >= goal && (currentDailyXp - 10) < goal) {
             Toast.makeText(this, "🎯 Goal Reached! " + goal + " XP! Keep it up! 🔥🚀", Toast.LENGTH_LONG).show();
             
             // Optional: Show a dialog/animation
        }
    }
    
    private void playAudio(String audioResName) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            mediaPlayer = new MediaPlayer();
            
            String[] commonExtensions = {".mp3", ".wav", ".mp3.mp3"}; 
            String foundFileName = null;
            
            if (isFileExists("audio/" + audioResName)) {
                foundFileName = "audio/" + audioResName;
            } else {
                for (String ext : commonExtensions) {
                     String tempName = "audio/" + audioResName + ext;
                     if (isFileExists(tempName)) {
                         foundFileName = tempName;
                         break;
                     }
                }
            }
            
            if (foundFileName != null) {
                AssetFileDescriptor afd = getAssets().openFd(foundFileName);
                mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                afd.close();
                mediaPlayer.prepare();
                mediaPlayer.start();
            } else {
               // Fallback raw
               int resId = getResources().getIdentifier(audioResName, "raw", getPackageName());
               if (resId!=0) {
                   mediaPlayer = MediaPlayer.create(this, resId);
                   mediaPlayer.start();
               } else {
                   Toast.makeText(this, "Audio not found: " + audioResName, Toast.LENGTH_SHORT).show();
               }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private boolean isFileExists(String fileName) {
        try {
            AssetFileDescriptor afd = getAssets().openFd(fileName);
            afd.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
