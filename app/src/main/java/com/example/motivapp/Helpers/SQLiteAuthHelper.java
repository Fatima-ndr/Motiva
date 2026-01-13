package com.example.motivapp.Helpers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class SQLiteAuthHelper {

    private DatabaseHelper dbHelper;

    public SQLiteAuthHelper(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, name);
        values.put(DatabaseHelper.COLUMN_EMAIL, email);
        values.put(DatabaseHelper.COLUMN_PASSWORD, password);

        long result = db.insert(DatabaseHelper.TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {DatabaseHelper.COLUMN_ID};
        String selection = DatabaseHelper.COLUMN_EMAIL + " = ?" + " AND " + DatabaseHelper.COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public boolean checkEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {DatabaseHelper.COLUMN_ID};
        String selection = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }
    
    public String getUserName(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {DatabaseHelper.COLUMN_NAME};
        String selection = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        String name = "";
        if (cursor.moveToFirst()) {
            int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NAME);
            if (nameIndex != -1) {
                name = cursor.getString(nameIndex);
            }
        }
        cursor.close();
        db.close();
        return name;
    }
    public Cursor getUserProfile(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {
                DatabaseHelper.COLUMN_NAME,
                DatabaseHelper.COLUMN_EMAIL,
                DatabaseHelper.COLUMN_XP,
                DatabaseHelper.COLUMN_LEVEL,
                DatabaseHelper.COLUMN_STREAK,
                DatabaseHelper.COLUMN_DAILY_GOAL,
                DatabaseHelper.COLUMN_PROFILE_PICTURE
        };
        String selection = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};
        return db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);
    }

    public boolean updateDailyGoal(String email, int goal) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_DAILY_GOAL, goal);
        String whereClause = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] whereArgs = {email};
        int rows = db.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
        db.close();
        return rows > 0;
    }

    public boolean updateProfile(String email, String name, String profilePictureUri) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, name);
        if (profilePictureUri != null) {
            values.put(DatabaseHelper.COLUMN_PROFILE_PICTURE, profilePictureUri);
        }
        String whereClause = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] whereArgs = {email};
        int rows = db.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
        db.close();
        return rows > 0;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PASSWORD, newPassword);
        String whereClause = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] whereArgs = {email};
        int rows = db.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
        db.close();
        return rows > 0;
    }
}
