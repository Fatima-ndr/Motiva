package com.example.motivapp.Helpers;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceHelper {
    private static final String PREF_NAME = "MotivaPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_DAILY_XP = "dailyXp";
    private static final String KEY_LAST_XP_DATE = "lastXpDate";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Context context;

    public PreferenceHelper(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void setLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void setUserEmail(String email) {
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, null);
    }
    
    public void clear() {
        editor.clear();
        editor.apply();
    }

    public void addDailyXp(int xp) {
        String today = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault()).format(new java.util.Date());
        String lastDate = sharedPreferences.getString(KEY_LAST_XP_DATE, "");

        int currentDailyXp = 0;
        if (lastDate.equals(today)) {
            currentDailyXp = sharedPreferences.getInt(KEY_DAILY_XP, 0);
        }

        currentDailyXp += xp;

        editor.putString(KEY_LAST_XP_DATE, today);
        editor.putInt(KEY_DAILY_XP, currentDailyXp);
        editor.apply();
    }
    
    public int getDailyXp() {
        String today = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault()).format(new java.util.Date());
        String lastDate = sharedPreferences.getString(KEY_LAST_XP_DATE, "");
        if (!lastDate.equals(today)) {
            return 0;
        }
        return sharedPreferences.getInt(KEY_DAILY_XP, 0);
    }
}
