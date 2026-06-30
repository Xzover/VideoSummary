package com.videosummary.model.dto;

public class TimelineItem {

    private String timestamp;
    private String title;
    private String description;

    public TimelineItem() {}

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
