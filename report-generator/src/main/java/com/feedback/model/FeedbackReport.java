package com.feedback.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class FeedbackReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalFeedback;
    private int highUrgencyCount;
    private int moderateUrgencyCount;
    private int lowUrgencyCount;
    private Map<LocalDate, DailyStats> dailyBreakdown;
    private List<FeedbackDetail> feedbackDetails;

    public static class FeedbackDetail {
        private String id;
        private String description;
        private int grade;
        private String urgencyStatus;
        private String timestamp;

        // Constructors
        public FeedbackDetail() {
        }

        public FeedbackDetail(String id, String description, int grade, String urgencyStatus, String timestamp) {
            this.id = id;
            this.description = description;
            this.grade = grade;
            this.urgencyStatus = urgencyStatus;
            this.timestamp = timestamp;
        }

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public int getGrade() { return grade; }
        public void setGrade(int grade) { this.grade = grade; }

        public String getUrgencyStatus() { return urgencyStatus; }
        public void setUrgencyStatus(String urgencyStatus) { this.urgencyStatus = urgencyStatus; }

        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    }

    // Constructors
    public FeedbackReport() {
    }

    // Getters and Setters
    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getTotalFeedback() {
        return totalFeedback;
    }

    public void setTotalFeedback(int totalFeedback) {
        this.totalFeedback = totalFeedback;
    }

    public int getHighUrgencyCount() {
        return highUrgencyCount;
    }

    public void setHighUrgencyCount(int highUrgencyCount) {
        this.highUrgencyCount = highUrgencyCount;
    }

    public int getModerateUrgencyCount() {
        return moderateUrgencyCount;
    }

    public void setModerateUrgencyCount(int moderateUrgencyCount) {
        this.moderateUrgencyCount = moderateUrgencyCount;
    }

    public int getLowUrgencyCount() {
        return lowUrgencyCount;
    }

    public void setLowUrgencyCount(int lowUrgencyCount) {
        this.lowUrgencyCount = lowUrgencyCount;
    }

    public Map<LocalDate, DailyStats> getDailyBreakdown() {
        return dailyBreakdown;
    }

    public void setDailyBreakdown(Map<LocalDate, DailyStats> dailyBreakdown) {
        this.dailyBreakdown = dailyBreakdown;
    }

    public List<FeedbackDetail> getFeedbackDetails() {
        return feedbackDetails;
    }

    public void setFeedbackDetails(List<FeedbackDetail> feedbackDetails) {
        this.feedbackDetails = feedbackDetails;
    }
}
