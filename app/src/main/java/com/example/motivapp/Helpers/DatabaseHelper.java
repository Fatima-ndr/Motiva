package com.example.motivapp.Helpers;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Motiva.db";
    private static final int DATABASE_VERSION = 3;

    // Table Users
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_XP = "xp";
    public static final String COLUMN_LEVEL = "level";
    public static final String COLUMN_STREAK = "streak";
    public static final String COLUMN_DAILY_GOAL = "daily_goal";
    public static final String COLUMN_PROFILE_PICTURE = "profile_picture";
    public static final String COLUMN_CREATED_AT = "created_at";

    // Table LearningPaths
    public static final String TABLE_LEARNING_PATHS = "learning_paths";
    public static final String COLUMN_PATH_ID = "path_id";
    public static final String COLUMN_USER_EMAIL = "user_email";
    public static final String COLUMN_TARGET_LANGUAGE = "target_language";
    public static final String COLUMN_NATIVE_LANGUAGE = "native_language";
    public static final String COLUMN_LEARNING_GOAL = "learning_goal";
    public static final String COLUMN_TIME_AVAILABILITY = "time_availability";
    public static final String COLUMN_SKILLS_FOCUS = "skills_focus";
    public static final String COLUMN_EXPERIENCE_LEVEL = "experience_level";
    public static final String COLUMN_PATH_CREATED_AT = "created_at";

    // Table UserLevels
    public static final String TABLE_USER_LEVELS = "user_levels";
    public static final String COLUMN_LEVEL_ID = "level_id";
    public static final String COLUMN_LEVEL_USER_EMAIL = "user_email";
    public static final String COLUMN_CALCULATED_LEVEL = "calculated_level";
    public static final String COLUMN_LEVEL_CREATED_AT = "created_at";

    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NAME + " TEXT NOT NULL,"
            + COLUMN_EMAIL + " TEXT UNIQUE NOT NULL,"
            + COLUMN_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_XP + " INTEGER DEFAULT 0,"
            + COLUMN_LEVEL + " INTEGER DEFAULT 1,"
            + COLUMN_STREAK + " INTEGER DEFAULT 0,"
            + COLUMN_DAILY_GOAL + " INTEGER DEFAULT 10,"
            + COLUMN_PROFILE_PICTURE + " TEXT,"
            + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    private static final String CREATE_TABLE_LEARNING_PATHS = "CREATE TABLE " + TABLE_LEARNING_PATHS + "("
            + COLUMN_PATH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_EMAIL + " TEXT NOT NULL,"
            + COLUMN_TARGET_LANGUAGE + " TEXT NOT NULL,"
            + COLUMN_NATIVE_LANGUAGE + " TEXT NOT NULL,"
            + COLUMN_LEARNING_GOAL + " TEXT NOT NULL,"
            + COLUMN_TIME_AVAILABILITY + " TEXT NOT NULL,"
            + COLUMN_SKILLS_FOCUS + " TEXT NOT NULL,"
            + COLUMN_EXPERIENCE_LEVEL + " TEXT NOT NULL,"
            + COLUMN_PATH_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "FOREIGN KEY(" + COLUMN_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + ")"
            + ")";

    private static final String CREATE_TABLE_USER_LEVELS = "CREATE TABLE " + TABLE_USER_LEVELS + "("
            + COLUMN_LEVEL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_LEVEL_USER_EMAIL + " TEXT NOT NULL,"
            + COLUMN_CALCULATED_LEVEL + " TEXT NOT NULL,"
            + COLUMN_LEVEL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + "FOREIGN KEY(" + COLUMN_LEVEL_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + ")"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Table Notifications
    public static final String TABLE_NOTIFICATIONS = "notifications";
    public static final String COLUMN_NOTIF_ID = "id";
    public static final String COLUMN_NOTIF_EMAIL = "user_email";
    public static final String COLUMN_NOTIF_TITLE = "title";
    public static final String COLUMN_NOTIF_MESSAGE = "message";
    public static final String COLUMN_NOTIF_TYPE = "type";
    public static final String COLUMN_NOTIF_TIMESTAMP = "timestamp";
    public static final String COLUMN_NOTIF_IS_READ = "is_read";
    public static final String COLUMN_NOTIF_ACTION_URL = "action_url";

    private static final String CREATE_TABLE_NOTIFICATIONS = "CREATE TABLE " + TABLE_NOTIFICATIONS + "("
            + COLUMN_NOTIF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NOTIF_EMAIL + " TEXT NOT NULL,"
            + COLUMN_NOTIF_TITLE + " TEXT NOT NULL,"
            + COLUMN_NOTIF_MESSAGE + " TEXT NOT NULL,"
            + COLUMN_NOTIF_TYPE + " TEXT NOT NULL,"
            + COLUMN_NOTIF_TIMESTAMP + " INTEGER NOT NULL,"
            + COLUMN_NOTIF_IS_READ + " INTEGER DEFAULT 0,"
            + COLUMN_NOTIF_ACTION_URL + " TEXT,"
            + "FOREIGN KEY(" + COLUMN_NOTIF_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_EMAIL + ")"
            + ")";

    public void addNotification(String email, String title, String message, String type, String actionUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(COLUMN_NOTIF_EMAIL, email);
        values.put(COLUMN_NOTIF_TITLE, title);
        values.put(COLUMN_NOTIF_MESSAGE, message);
        values.put(COLUMN_NOTIF_TYPE, type);
        values.put(COLUMN_NOTIF_TIMESTAMP, System.currentTimeMillis());
        values.put(COLUMN_NOTIF_IS_READ, 0); // Not read by default
        values.put(COLUMN_NOTIF_ACTION_URL, actionUrl);
        db.insert(TABLE_NOTIFICATIONS, null, values);
    }

    public java.util.List<NotificationItem> getNotifications(String email) {
        java.util.List<NotificationItem> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_NOTIF_EMAIL + " = ?";
        String[] selectionArgs = {email};
        String orderBy = COLUMN_NOTIF_TIMESTAMP + " DESC";
        
        android.database.Cursor cursor = db.query(TABLE_NOTIFICATIONS, null, selection, selectionArgs, null, null, orderBy);
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TITLE));
                String message = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_MESSAGE));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TYPE));
                long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TIMESTAMP));
                boolean isRead = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_IS_READ)) == 1;
                String actionUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_ACTION_URL));
                
                list.add(new NotificationItem(id, email, title, message, type, timestamp, isRead, actionUrl));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public void markNotificationAsRead(int notificationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(COLUMN_NOTIF_IS_READ, 1);
        db.update(TABLE_NOTIFICATIONS, values, COLUMN_NOTIF_ID + " = ?", new String[]{String.valueOf(notificationId)});
    }

    public void markAllNotificationsAsRead(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(COLUMN_NOTIF_IS_READ, 1);
        db.update(TABLE_NOTIFICATIONS, values, COLUMN_NOTIF_EMAIL + " = ?", new String[]{email});
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_LEARNING_PATHS);
        db.execSQL(CREATE_TABLE_USER_LEVELS);
        db.execSQL(CREATE_TABLE_NOTIFICATIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
             // Upgrade logic for v3
             try {
                db.execSQL(CREATE_TABLE_NOTIFICATIONS);
             } catch (Exception e) {
                 // Table might already exist if we are developing iteratively
             }
        } else {
             db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
             db.execSQL("DROP TABLE IF EXISTS " + TABLE_LEARNING_PATHS);
             db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_LEVELS);
             db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
             onCreate(db);
        }
    }


    // Canvas for User Stats
    public android.database.Cursor getUserStats(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_XP, COLUMN_STREAK, COLUMN_LEVEL};
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};
        return db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
    }

    public void addXToUser(String email, int xpToAdd) {
        SQLiteDatabase db = this.getWritableDatabase();
        // first get current xp
        android.database.Cursor cursor = getUserStats(email);
        int currentXp = 0;
        int currentLevel = 1;
        if (cursor != null && cursor.moveToFirst()) {
            currentXp = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_XP));
            currentLevel = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LEVEL));
            cursor.close();
        }
        
        int newXp = currentXp + xpToAdd;

        android.content.ContentValues values = new android.content.ContentValues();
        values.put(COLUMN_XP, newXp);

        db.update(TABLE_USERS, values, COLUMN_EMAIL + " = ?", new String[]{email});
    }

    public void incrementUserLevel(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        // first get current level
        android.database.Cursor cursor = getUserStats(email);
        int currentLevel = 1;
        if (cursor != null && cursor.moveToFirst()) {
            currentLevel = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LEVEL));
            cursor.close();
        }
        
        int newLevel = currentLevel + 1;
        
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(COLUMN_LEVEL, newLevel);
        
        db.update(TABLE_USERS, values, COLUMN_EMAIL + " = ?", new String[]{email});
    }
    
    // Call this daily if needed, or when opening app
    public void updateStreak(String email, int days) {
        // NOTE: Real streak logic needs date checking. For now we just set/increment manually to test.
        SQLiteDatabase db = this.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(COLUMN_STREAK, days);
        db.update(TABLE_USERS, values, COLUMN_EMAIL + " = ?", new String[]{email});
    }
}
