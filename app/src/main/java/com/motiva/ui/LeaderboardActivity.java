package com.motiva.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motivapp.Helpers.PreferenceHelper;
import com.example.motivapp.Helpers.SQLiteAuthHelper;
import com.example.motivapp.R;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private RecyclerView rvLeaderboard;
    private TextView tvMyRank, tvMyName, tvMyCefr, tvMyLevelNum, tvMyScore;
    
    // Add DatabaseHelper
    private com.example.motivapp.Helpers.DatabaseHelper dbHelper;

    private PreferenceHelper preferenceHelper;
    private SQLiteAuthHelper authHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        preferenceHelper = new PreferenceHelper(this);
        authHelper = new SQLiteAuthHelper(this);
        dbHelper = new com.example.motivapp.Helpers.DatabaseHelper(this);
        userEmail = preferenceHelper.getUserEmail();

        initViews();
        setupTabs();
        loadLeaderboard("week");
        loadMyPosition();
    }

    private void initViews() {
        tabLayout = findViewById(R.id.tab_layout);
        rvLeaderboard = findViewById(R.id.rv_leaderboard);
        tvMyRank = findViewById(R.id.tv_my_rank);
        tvMyName = findViewById(R.id.tv_my_name);
        tvMyCefr = findViewById(R.id.tv_my_cefr);
        tvMyLevelNum = findViewById(R.id.tv_my_level_num);
        tvMyScore = findViewById(R.id.tv_my_score);

        rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("Today"));
        tabLayout.addTab(tabLayout.newTab().setText("This Week"));
        tabLayout.addTab(tabLayout.newTab().setText("This Month"));
        tabLayout.addTab(tabLayout.newTab().setText("All Time"));

        tabLayout.selectTab(tabLayout.getTabAt(1)); // Select "This Week" by default

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String period = "";
                switch (tab.getPosition()) {
                    case 0: period = "today"; break;
                    case 1: period = "week"; break;
                    case 2: period = "month"; break;
                    case 3: period = "alltime"; break;
                }
                loadLeaderboard(period);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadLeaderboard(String period) {
        // Generate mock data
        List<LeaderboardEntry> entries = generateMockData(period);
        LeaderboardAdapter adapter = new LeaderboardAdapter(entries);
        rvLeaderboard.setAdapter(adapter);
    }

    private List<LeaderboardEntry> generateMockData(String period) {
        List<LeaderboardEntry> entries = new ArrayList<>();
        String[] names = {"Alice", "Bob", "Charlie", "Diana", "Eve", "Frank", "Grace", "Henry", "Ivy", "Jack"};
        
        int baseScore = 2000;
        for (int i = 0; i < 10; i++) {
            int score = baseScore - (i * 150);
            int level = 10 - i;
            // Mock CEFR calculation
            String cefr = "A2";
            if (level >= 25) cefr = "C1";
            else if (level >= 15) cefr = "B1";
            
            entries.add(new LeaderboardEntry(i + 1, names[i], cefr, level, score));
        }
        
        return entries;
    }

    private void loadMyPosition() {
        String userName = authHelper.getUserName(userEmail);
        tvMyName.setText(userName.isEmpty() ? "You" : userName);
        tvMyRank.setText("#12");
        
        tvMyName.setText(userName.isEmpty() ? "You" : userName);
        tvMyRank.setText("#12");
        
        // Fetch real stats
        android.database.Cursor cursor = dbHelper.getUserStats(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
             int xp = cursor.getInt(cursor.getColumnIndexOrThrow(com.example.motivapp.Helpers.DatabaseHelper.COLUMN_XP));
             int level = cursor.getInt(cursor.getColumnIndexOrThrow(com.example.motivapp.Helpers.DatabaseHelper.COLUMN_LEVEL));
             
             // Calculate CEFR
             String cefr = "A1";
             if (level >= 30) cefr = "C2";
             else if (level >= 25) cefr = "C1";
             else if (level >= 20) cefr = "B2";
             else if (level >= 15) cefr = "B1";
             else if (level >= 10) cefr = "A2";
             
             tvMyCefr.setText(cefr);
             tvMyLevelNum.setText("Lvl " + level);
             tvMyScore.setText(xp + " XP");
             cursor.close();
        } else {
             // Fallback
             tvMyCefr.setText("A1");
             tvMyLevelNum.setText("Lvl 1");
             tvMyScore.setText("0 XP");
        }
    }

    // Data class
    private static class LeaderboardEntry {
        int rank;
        String username;
        String cefr;
        int levelNum;
        int score;

        LeaderboardEntry(int rank, String username, String cefr, int levelNum, int score) {
            this.rank = rank;
            this.username = username;
            this.cefr = cefr;
            this.levelNum = levelNum;
            this.score = score;
        }
    }

    // Adapter
    private class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {
        private List<LeaderboardEntry> entries;

        LeaderboardAdapter(List<LeaderboardEntry> entries) {
            this.entries = entries;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_leaderboard, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            LeaderboardEntry entry = entries.get(position);
            holder.tvRank.setText(String.valueOf(entry.rank));
            holder.tvUsername.setText(entry.username);
            
            holder.tvCefr.setText(entry.cefr);
            holder.tvLevelNum.setText("Level " + entry.levelNum);
            
            holder.tvScore.setText(entry.score + " XP");

            // Highlight top 3
            if (entry.rank <= 3) {
                holder.tvRank.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    getResources().getColor(entry.rank == 1 ? R.color.pastel_yellow :
                                           entry.rank == 2 ? R.color.pastel_blue :
                                           R.color.pastel_turquoise, null)));
            }
        }

        @Override
        public int getItemCount() {
            return entries.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvRank, tvAvatar, tvUsername, tvCefr, tvLevelNum, tvScore;

            ViewHolder(View itemView) {
                super(itemView);
                tvRank = itemView.findViewById(R.id.tv_rank);
                tvAvatar = itemView.findViewById(R.id.tv_avatar);
                tvUsername = itemView.findViewById(R.id.tv_username);
                tvCefr = itemView.findViewById(R.id.tv_cefr);
                tvLevelNum = itemView.findViewById(R.id.tv_level_num);
                tvScore = itemView.findViewById(R.id.tv_score);
            }
        }
    }
}
