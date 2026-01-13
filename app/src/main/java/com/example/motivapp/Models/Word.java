package com.example.motivapp.Models;

public class Word {
    private String id;
    private String text;
    private String translation;
    private String level;
    private boolean isChecked;
    private String targetLanguage;

    public Word(String text, String translation, String level, String targetLanguage) {
        this.text = text;
        this.translation = translation;
        this.level = level;
        this.targetLanguage = targetLanguage;
        this.isChecked = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public String getTargetLanguage() {
        return targetLanguage;
    }

    public void setTargetLanguage(String targetLanguage) {
        this.targetLanguage = targetLanguage;
    }
}
