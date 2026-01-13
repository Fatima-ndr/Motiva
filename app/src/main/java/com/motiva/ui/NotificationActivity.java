package com.motiva.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motivapp.Helpers.DatabaseHelper;
import com.example.motivapp.Helpers.NotificationItem;
import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.R;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView rvNotifications;
    private NotificationAdapter adapter;
    private List<NotificationItem> notificationList;
    private DatabaseHelper databaseHelper;
    private PreferenceHelper preferenceHelper;
    private String userEmail;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        databaseHelper = new DatabaseHelper(this);
        preferenceHelper = new PreferenceHelper(this);
        userEmail = preferenceHelper.getUserEmail();
        
        // Seed some sample notifications if empty
        seedNotificationsIfNeeded();

        initViews();
        loadNotifications();
    }

    private void seedNotificationsIfNeeded() {
        // Just for demo purposes
        List<NotificationItem> existing = databaseHelper.getNotifications(userEmail);
        if (existing.isEmpty()) {
            databaseHelper.addNotification(userEmail, "Welcome back!", "Time to continue your learning journey.", "REMINDER", null);
            databaseHelper.addNotification(userEmail, "New Feature", "Check out the new AI Chat!", "UPDATE", null);
            databaseHelper.addNotification(userEmail, "Goal Reached", "You reached your daily goal yesterday.", "ACHIEVEMENT", null);
        }
    }

    private void initViews() {
        rvNotifications = findViewById(R.id.rv_notifications);
        ImageView btnBack = findViewById(R.id.btn_back);
        TextView btnMarkAllRead = findViewById(R.id.btn_mark_all_read);

        notificationList = new ArrayList<>();
        adapter = new NotificationAdapter(notificationList, item -> {
            // On Item Click
            databaseHelper.markNotificationAsRead(item.getId());
            item.setRead(true);
            adapter.notifyDataSetChanged();
            
            if (item.getActionUrl() != null) {
                // Handle navigation/action
                Toast.makeText(this, "Opening specific content...", Toast.LENGTH_SHORT).show();
            }
        });

        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        rvNotifications.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        
        btnMarkAllRead.setOnClickListener(v -> {
            databaseHelper.markAllNotificationsAsRead(userEmail);
            for(NotificationItem item : notificationList) {
                item.setRead(true);
            }
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "All marked as read", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadNotifications() {
        notificationList.clear();
        notificationList.addAll(databaseHelper.getNotifications(userEmail));
        adapter.notifyDataSetChanged();
    }
}
