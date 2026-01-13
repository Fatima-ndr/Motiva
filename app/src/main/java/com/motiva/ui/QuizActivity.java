package com.motiva.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.example.motivapp.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView tvQuestion, tvQuestionNumber;
    private Button btnOption1, btnOption2, btnOption3, btnOption4;
    private ProgressBar progressBar;
    private ImageButton btnClose;
    private CardView cardQuestionImage;
    private ImageView ivQuestionImage;

    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private int score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        initializeViews();
        loadQuestions();
        showQuestion();

        btnClose.setOnClickListener(v -> finish());
    }

    private void initializeViews() {
        tvQuestion = findViewById(R.id.tv_question);
        tvQuestionNumber = findViewById(R.id.tv_question_number);
        btnOption1 = findViewById(R.id.btn_option_1);
        btnOption2 = findViewById(R.id.btn_option_2);
        btnOption3 = findViewById(R.id.btn_option_3);
        btnOption4 = findViewById(R.id.btn_option_4);
        progressBar = findViewById(R.id.quiz_progress);
        btnClose = findViewById(R.id.btn_close);
        cardQuestionImage = findViewById(R.id.card_question_image);
        ivQuestionImage = findViewById(R.id.iv_question_image);
    }

    private void loadQuestions() {
        questionList = new ArrayList<>();
        
        // Image-based Immersive Questions (No direct 'Translate this')
        questionList.add(new Question("What is this animal?", "img_cat", "Cat", "Dog", "Bird", "Fish"));
        questionList.add(new Question("Identify this fruit", "img_apple", "Apple", "Banana", "Pear", "Orange"));
        questionList.add(new Question("What color is this?", "img_blue", "Blue", "Red", "Green", "Yellow"));
        questionList.add(new Question("How many fingers?", "img_five", "Five", "Four", "Three", "Two"));
        
        // Context/Logic Questions
        questionList.add(new Question("Which one is a drink?", null, "Water", "Bread", "Apple", "Book"));
        questionList.add(new Question("Which animal can fly?", null, "Bird", "Cat", "Dog", "Fish"));
        questionList.add(new Question("Opposite of 'Hello'?", null, "Goodbye", "Thanks", "Please", "Yes"));

        Collections.shuffle(questionList); 
        // Limit to 5 questions for quick quiz
        if (questionList.size() > 5) {
            questionList = questionList.subList(0, 5);
        }
    }

    private void showQuestion() {
        if (currentQuestionIndex < questionList.size()) {
            Question q = questionList.get(currentQuestionIndex);
            
            tvQuestionNumber.setText("Question " + (currentQuestionIndex + 1) + "/" + questionList.size());
            tvQuestion.setText(q.getQuestion());
            
            progressBar.setProgress((int) (((float) (currentQuestionIndex) / questionList.size()) * 100));

            // Image handling
            if (q.getImageResourceName() != null) {
                cardQuestionImage.setVisibility(View.VISIBLE);
                int resId = getResources().getIdentifier(q.getImageResourceName(), "drawable", getPackageName());
                if (resId != 0) ivQuestionImage.setImageResource(resId);
            } else {
                cardQuestionImage.setVisibility(View.GONE);
            }

            // Options
            List<String> options = new ArrayList<>();
            options.add(q.getCorrectAnswer());
            options.add(q.getOption2());
            options.add(q.getOption3());
            options.add(q.getOption4());
            Collections.shuffle(options);

            btnOption1.setText(options.get(0));
            btnOption2.setText(options.get(1));
            btnOption3.setText(options.get(2));
            btnOption4.setText(options.get(3));

            resetButtonStyles();
            enableButtons(true);

            View.OnClickListener optionClickListener = v -> handleAnswer((Button) v, q.getCorrectAnswer());
            
            btnOption1.setOnClickListener(optionClickListener);
            btnOption2.setOnClickListener(optionClickListener);
            btnOption3.setOnClickListener(optionClickListener);
            btnOption4.setOnClickListener(optionClickListener);

        } else {
            finishQuiz();
        }
    }

    private void handleAnswer(Button selectedButton, String correctAnswer) {
        enableButtons(false);

        if (selectedButton.getText().toString().equals(correctAnswer)) {
            score++;
            selectedButton.setBackgroundColor(Color.parseColor("#E8F5E9")); // Light Green
            selectedButton.setTextColor(Color.parseColor("#2E7D32")); // Dark Green
        } else {
             selectedButton.setBackgroundColor(Color.parseColor("#FFEBEE")); // Light Red
             selectedButton.setTextColor(Color.parseColor("#C62828")); // Dark Red
             
             // Highlight correct
             highlightCorrectAnswer(correctAnswer);
        }

        // Delay
        new Handler().postDelayed(() -> {
            currentQuestionIndex++;
            showQuestion();
        }, 1500);
    }

    private void highlightCorrectAnswer(String correctAnswer) {
        if (btnOption1.getText().toString().equals(correctAnswer)) setBtnCorrect(btnOption1);
        if (btnOption2.getText().toString().equals(correctAnswer)) setBtnCorrect(btnOption2);
        if (btnOption3.getText().toString().equals(correctAnswer)) setBtnCorrect(btnOption3);
        if (btnOption4.getText().toString().equals(correctAnswer)) setBtnCorrect(btnOption4);
    }
    
    private void setBtnCorrect(Button btn) {
        btn.setBackgroundColor(Color.parseColor("#E8F5E9"));
        btn.setTextColor(Color.parseColor("#2E7D32"));
    }

    private void resetButtonStyles() {
        int strokeColor = Color.parseColor("#E0E0E0");
        int textColor = ContextCompat.getColor(this, R.color.text_primary);
        
        resetBtn(btnOption1, strokeColor, textColor);
        resetBtn(btnOption2, strokeColor, textColor);
        resetBtn(btnOption3, strokeColor, textColor);
        resetBtn(btnOption4, strokeColor, textColor);
    }
    
    private void resetBtn(Button btn, int strokeColor, int textColor) {
        btn.setBackgroundColor(Color.TRANSPARENT);
        btn.setTextColor(textColor);
        // Note: material button stroke is handled by style/attr, clearing background color might affect it. 
        // For simpler programmatic reset with MaterialButton, we just ensure background tint is cleared if set.
        // Or re-apply outline style. Here we just assume transparency works with outline.
    }
    
    private void enableButtons(boolean enable) {
        btnOption1.setEnabled(enable);
        btnOption2.setEnabled(enable);
        btnOption3.setEnabled(enable);
        btnOption4.setEnabled(enable);
    }

    private void finishQuiz() {
        Toast.makeText(this, "Quiz Finished! Score: " + score + "/" + questionList.size(), Toast.LENGTH_LONG).show();
        finish();
    }

    private static class Question {
        private String question;
        private String imageResourceName; // Nullable
        private String correctAnswer;
        private String option2;
        private String option3;
        private String option4;

        public Question(String question, String imageResourceName, String correctAnswer, String option2, String option3, String option4) {
            this.question = question;
            this.imageResourceName = imageResourceName;
            this.correctAnswer = correctAnswer;
            this.option2 = option2;
            this.option3 = option3;
            this.option4 = option4;
        }

        public String getQuestion() { return question; }
        public String getImageResourceName() { return imageResourceName; }
        public String getCorrectAnswer() { return correctAnswer; }
        public String getOption2() { return option2; }
        public String getOption3() { return option3; }
        public String getOption4() { return option4; }
    }
}
