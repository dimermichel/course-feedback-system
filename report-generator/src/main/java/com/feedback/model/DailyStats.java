package com.feedback.model;

public class DailyStats {
    private int totalCount;
    private int highCount;
    private int moderateCount;
    private int lowCount;

    public DailyStats() {
    }

    public DailyStats(int totalCount, int highCount, int moderateCount, int lowCount) {
        this.totalCount = totalCount;
        this.highCount = highCount;
        this.moderateCount = moderateCount;
        this.lowCount = lowCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getHighCount() {
        return highCount;
    }

    public void setHighCount(int highCount) {
        this.highCount = highCount;
    }

    public int getModerateCount() {
        return moderateCount;
    }

    public void setModerateCount(int moderateCount) {
        this.moderateCount = moderateCount;
    }

    public int getLowCount() {
        return lowCount;
    }

    public void setLowCount(int lowCount) {
        this.lowCount = lowCount;
    }
}
