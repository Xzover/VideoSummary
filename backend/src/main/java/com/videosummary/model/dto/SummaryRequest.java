package com.videosummary.model.dto;

import jakarta.validation.constraints.NotBlank;

public class SummaryRequest {

    @NotBlank(message = "Video URL is required")
    private String url;

    private String language = "auto";

    private String detailLevel = "standard";

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getDetailLevel() { return detailLevel; }
    public void setDetailLevel(String detailLevel) { this.detailLevel = detailLevel; }
}
