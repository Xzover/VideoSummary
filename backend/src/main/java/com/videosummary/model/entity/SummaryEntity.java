package com.videosummary.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "summaries")
public class SummaryEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String videoUrl;

    private String videoTitle;

    private Integer durationSeconds;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String keyPoints;     // JSON array string

    @Column(columnDefinition = "TEXT")
    private String timeline;      // JSON array string

    @Column(columnDefinition = "TEXT")
    private String tags;          // JSON array string

    private String language;

    private LocalDateTime createdAt;

    // ── No-arg constructor (required by JPA) ──
    public SummaryEntity() {}

    // ── Getters / Setters ────────────────────────────────
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getVideoTitle() { return videoTitle; }
    public void setVideoTitle(String videoTitle) { this.videoTitle = videoTitle; }

    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getKeyPoints() { return keyPoints; }
    public void setKeyPoints(String keyPoints) { this.keyPoints = keyPoints; }

    public String getTimeline() { return timeline; }
    public void setTimeline(String timeline) { this.timeline = timeline; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
