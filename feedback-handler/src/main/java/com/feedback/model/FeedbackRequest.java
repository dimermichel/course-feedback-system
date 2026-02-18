package com.feedback.model;

public class FeedbackRequest {
    private String description;
    private int grade;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String description, int grade) {
        this.description = description;
        this.grade = grade;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }
}
