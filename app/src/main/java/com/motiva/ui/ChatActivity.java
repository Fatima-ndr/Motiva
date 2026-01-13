package com.motiva.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motivapp.Helpers.ChatHelper;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.R;
import com.example.motivapp.Services.AIService;
import com.example.motivapp.Services.MockAIService;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private TextInputEditText etMessage;
    private FloatingActionButton fabSend;
    private ImageView btnMic, btnClearChat;
    private Chip chipCorrect, chipGrammar, chipPractice;

    private ChatHelper chatHelper;
    private PreferenceHelper preferenceHelper;
    private AIService aiService;
    private String userEmail;
    
    private List<ChatHelper.ChatMessage> messages;
    private MessagesAdapter adapter;
    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        chatHelper = new ChatHelper(this);
        preferenceHelper = new PreferenceHelper(this);
        userEmail = preferenceHelper.getUserEmail();
        
        // Initialize AI Service
        // TODO: Replace MockAIService with real AI implementation
        // Example: aiService = new OpenAIService(API_KEY);
        aiService = new MockAIService();
        
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        // Create table if not exists
        chatHelper.createMessagesTable();

        initViews();
        setupListeners();
        loadMessages();
    }

    private void initViews() {
        rvMessages = findViewById(R.id.rv_messages);
        etMessage = findViewById(R.id.et_message);
        fabSend = findViewById(R.id.fab_send);
        btnMic = findViewById(R.id.btn_mic);
        btnClearChat = findViewById(R.id.btn_clear_chat);
        chipCorrect = findViewById(R.id.chip_correct);
        chipGrammar = findViewById(R.id.chip_grammar);
        chipPractice = findViewById(R.id.chip_practice);

        messages = new ArrayList<>();
        adapter = new MessagesAdapter(messages);
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvMessages.setLayoutManager(layoutManager);
        rvMessages.setAdapter(adapter);
    }

    private void setupListeners() {
        fabSend.setOnClickListener(v -> sendMessage());
        
        btnMic.setOnClickListener(v -> {
            // TODO: Implement voice input
            Toast.makeText(this, "Voice input coming soon!", Toast.LENGTH_SHORT).show();
        });
        
        btnClearChat.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Clear Chat")
                    .setMessage("Are you sure you want to clear all messages?")
                    .setPositiveButton("Clear", (dialog, which) -> {
                        chatHelper.clearMessages(userEmail);
                        messages.clear();
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        
        chipCorrect.setOnClickListener(v -> sendQuickAction("Please correct my text"));
        chipGrammar.setOnClickListener(v -> sendQuickAction("Can you explain a grammar rule?"));
        chipPractice.setOnClickListener(v -> sendQuickAction("Let's practice a dialogue"));
    }

    private void loadMessages() {
        messages.clear();
        messages.addAll(chatHelper.getMessages(userEmail, 50));
        adapter.notifyDataSetChanged();
        scrollToBottom();
    }

    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (messageText.isEmpty()) return;

        // Add user message
        addMessage(messageText, true);
        etMessage.setText("");

        // Get AI response in background
        executorService.execute(() -> {
            try {
                // Build context for AI
                // TODO: Fetch real user data (level, recent lessons)
                AIService.AIContext context = new AIService.AIContext(
                        "B1", // User level - fetch from database
                        "Lesson 1, Lesson 2", // Recent lessons - fetch from database
                        messages.size()
                );

                // Call AI service
                String response = aiService.sendMessage(
                        userEmail,
                        "English", // TODO: Get from user preferences
                        messageText,
                        context
                );

                // Update UI on main thread
                mainHandler.post(() -> addMessage(response, false));
                
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> 
                    Toast.makeText(this, "Failed to get AI response", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void sendQuickAction(String message) {
        etMessage.setText(message);
        sendMessage();
    }

    private void addMessage(String text, boolean isUser) {
        long timestamp = System.currentTimeMillis();
        chatHelper.saveMessage(userEmail, text, isUser);
        
        ChatHelper.ChatMessage message = new ChatHelper.ChatMessage(
                0, userEmail, text, isUser, timestamp
        );
        messages.add(message);
        adapter.notifyItemInserted(messages.size() - 1);
        scrollToBottom();
    }

    private void scrollToBottom() {
        if (messages.size() > 0) {
            rvMessages.smoothScrollToPosition(messages.size() - 1);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }

    // Adapter
    private class MessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int VIEW_TYPE_USER = 1;
        private static final int VIEW_TYPE_AI = 2;
        
        private List<ChatHelper.ChatMessage> messages;
        private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        MessagesAdapter(List<ChatHelper.ChatMessage> messages) {
            this.messages = messages;
        }

        @Override
        public int getItemViewType(int position) {
            return messages.get(position).isUser ? VIEW_TYPE_USER : VIEW_TYPE_AI;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_USER) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_message_user, parent, false);
                return new UserMessageViewHolder(view);
            } else {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_message_ai, parent, false);
                return new AIMessageViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            ChatHelper.ChatMessage message = messages.get(position);
            String time = timeFormat.format(new Date(message.timestamp));
            
            if (holder instanceof UserMessageViewHolder) {
                ((UserMessageViewHolder) holder).bind(message.message, time);
            } else {
                ((AIMessageViewHolder) holder).bind(message.message, time);
            }
        }

        @Override
        public int getItemCount() {
            return messages.size();
        }

        class UserMessageViewHolder extends RecyclerView.ViewHolder {
            TextView tvMessage, tvTimestamp;

            UserMessageViewHolder(View itemView) {
                super(itemView);
                tvMessage = itemView.findViewById(R.id.tv_message);
                tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
            }

            void bind(String message, String time) {
                tvMessage.setText(message);
                tvTimestamp.setText(time);
            }
        }

        class AIMessageViewHolder extends RecyclerView.ViewHolder {
            TextView tvMessage, tvTimestamp;

            AIMessageViewHolder(View itemView) {
                super(itemView);
                tvMessage = itemView.findViewById(R.id.tv_message);
                tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
            }

            void bind(String message, String time) {
                tvMessage.setText(message);
                tvTimestamp.setText(time);
            }
        }
    }
}
