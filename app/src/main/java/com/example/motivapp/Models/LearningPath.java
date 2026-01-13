package com.example.motivapp.Models;

public class LearningPath {
    private String userEmail;
    private String targetLanguage;
    private String nativeLanguage;
    private String learningGoal;
    private String timeAvailability;
    private String skillsFocus;
    private String experienceLevel;
    private String createdAt;

    public LearningPath(String userEmail, String targetLanguage, String nativeLanguage, String learningGoal, String timeAvailability, String skillsFocus, String experienceLevel, String createdAt) {
        this.userEmail = userEmail;
        this.targetLanguage = targetLanguage;
        this.nativeLanguage = nativeLanguage;
        this.learningGoal = learningGoal;
        this.timeAvailability = timeAvailability;
        this.skillsFocus = skillsFocus;
        this.experienceLevel = experienceLevel;
        this.createdAt = createdAt;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getTargetLanguage() {
        return targetLanguage;
    }

    public void setTargetLanguage(String targetLanguage) {
        this.targetLanguage = targetLanguage;
    }

    public String getNativeLanguage() {
        return nativeLanguage;
    }

    public void setNativeLanguage(String nativeLanguage) {
        this.nativeLanguage = nativeLanguage;
    }

    public String getLearningGoal() {
        return learningGoal;
    }

    public void setLearningGoal(String learningGoal) {
        this.learningGoal = learningGoal;
    }

    public String getTimeAvailability() {
        return timeAvailability;
    }

    public void setTimeAvailability(String timeAvailability) {
        this.timeAvailability = timeAvailability;
    }

    public String getSkillsFocus() {
        return skillsFocus;
    }

    public void setSkillsFocus(String skillsFocus) {
        this.skillsFocus = skillsFocus;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
