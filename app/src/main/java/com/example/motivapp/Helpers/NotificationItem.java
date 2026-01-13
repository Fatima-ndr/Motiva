package com.example.motivapp.Helpers;

public class NotificationItem {
    private int id;
    private String userEmail;
    private String title;
    private String message;
    private String type;
    private long timestamp;
    private boolean isRead;
    private String actionUrl;

    public NotificationItem(int id, String userEmail, String title, String message, String type, long timestamp, boolean isRead, String actionUrl) {
        this.id = id;
        this.userEmail = userEmail;
        this.title = title;
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
        this.isRead = isRead;
        this.actionUrl = actionUrl;
    }

    public int getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public long getTimestamp() { return timestamp; }
    public boolean isRead() { return isRead; }
    public String getActionUrl() { return actionUrl; }

    public void setRead(boolean read) { isRead = read; }
}
