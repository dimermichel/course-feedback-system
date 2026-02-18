package com.feedback.model;

public class FeedbackResponse {
    private String message;
    private String feedbackId;
    private String urgencyStatus;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String message, String feedbackId, String urgencyStatus) {
        this.message = message;
        this.feedbackId = feedbackId;
        this.urgencyStatus = urgencyStatus;
    }

    public String getMessage() {
        return message;
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    public String getUrgencyStatus() {
        return urgencyStatus;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
    }

    public void setUrgencyStatus(String urgencyStatus) {
        this.urgencyStatus = urgencyStatus;
    }
}
