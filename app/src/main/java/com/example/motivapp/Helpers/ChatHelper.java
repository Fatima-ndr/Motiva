package com.example.motivapp.Helpers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class ChatHelper {
    
    private DatabaseHelper dbHelper;
    
    public ChatHelper(Context context) {
        dbHelper = new DatabaseHelper(context);
    }
    
    public static class ChatMessage {
        public int id;
        public String userEmail;
        public String message;
        public boolean isUser;
        public long timestamp;
        
        public ChatMessage(int id, String userEmail, String message, boolean isUser, long timestamp) {
            this.id = id;
            this.userEmail = userEmail;
            this.message = message;
            this.isUser = isUser;
            this.timestamp = timestamp;
        }
    }
    
    public void createMessagesTable() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String createTable = "CREATE TABLE IF NOT EXISTS ai_messages (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_email TEXT NOT NULL, " +
                "message TEXT NOT NULL, " +
                "is_user INTEGER NOT NULL, " +
                "timestamp INTEGER NOT NULL)";
        db.execSQL(createTable);
        db.close();
    }
    
    public long saveMessage(String userEmail, String message, boolean isUser) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_email", userEmail);
        values.put("message", message);
        values.put("is_user", isUser ? 1 : 0);
        values.put("timestamp", System.currentTimeMillis());
        
        long id = db.insert("ai_messages", null, values);
        db.close();
        return id;
    }
    
    public List<ChatMessage> getMessages(String userEmail, int limit) {
        List<ChatMessage> messages = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        String query = "SELECT * FROM ai_messages WHERE user_email = ? " +
                      "ORDER BY timestamp DESC LIMIT ?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail, String.valueOf(limit)});
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("user_email"));
                String message = cursor.getString(cursor.getColumnIndexOrThrow("message"));
                boolean isUser = cursor.getInt(cursor.getColumnIndexOrThrow("is_user")) == 1;
                long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"));
                
                messages.add(0, new ChatMessage(id, email, message, isUser, timestamp));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return messages;
    }
    
    public void clearMessages(String userEmail) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("ai_messages", "user_email = ?", new String[]{userEmail});
        db.close();
    }
}
