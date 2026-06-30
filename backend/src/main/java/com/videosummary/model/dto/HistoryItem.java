package com.videosummary.model.dto;

import java.time.LocalDateTime;

public class HistoryItem {

    private String id;
    private String videoTitle;
    private String videoUrl;
    private LocalDateTime createdAt;

    public HistoryItem() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getVideoTitle() { return videoTitle; }
    public void setVideoTitle(String videoTitle) { this.videoTitle = videoTitle; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
