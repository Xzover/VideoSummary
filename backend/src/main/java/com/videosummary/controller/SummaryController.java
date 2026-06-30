package com.videosummary.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.videosummary.model.dto.*;
import com.videosummary.model.entity.SummaryEntity;
import com.videosummary.model.repository.SummaryRepository;
import com.videosummary.service.SummaryService;
import com.videosummary.service.TranscriptService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class SummaryController {

    private static final Logger log = LoggerFactory.getLogger(SummaryController.class);

    private final TranscriptService transcriptService;
    private final SummaryService summaryService;
    private final SummaryRepository repository;
    private final ObjectMapper mapper;

    public SummaryController(TranscriptService transcriptService,
                             SummaryService summaryService,
                             SummaryRepository repository,
                             ObjectMapper mapper) {
        this.transcriptService = transcriptService;
        this.summaryService = summaryService;
        this.repository = repository;
        this.mapper = mapper;
    }

    // ── POST /api/summary ──────────────────────────────────────────────

    @PostMapping("/summary")
    public SummaryResponse createSummary(@Valid @RequestBody SummaryRequest req) {
        // 1. Fetch metadata
        TranscriptService.VideoMeta meta = transcriptService.getMetadata(req.getUrl());

        // 2. Extract transcript
        String transcript;
        try {
            transcript = transcriptService.extractTranscript(req.getUrl());
        } catch (TranscriptService.TranscriptException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        if (transcript.length() < 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Transcript is too short (less than 50 chars). The video may have no captions.");
        }

        // 3. Summarize via Spring AI
        SummaryService.SummaryResult result;
        try {
            result = summaryService.summarize(transcript, req.getLanguage(), req.getDetailLevel());
        } catch (SummaryService.SummaryException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "LLM summarization failed: " + e.getMessage());
        }

        // 4. Persist
        SummaryEntity entity = new SummaryEntity();
        entity.setId(UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        entity.setVideoUrl(req.getUrl());
        entity.setVideoTitle(result.title().isBlank() ? meta.title() : result.title());
        entity.setDurationSeconds(meta.durationSeconds());
        entity.setSummary(result.summary());
        entity.setKeyPoints(toJson(result.keyPoints()));
        entity.setTimeline(toJson(result.timeline()));
        entity.setTags(toJson(result.tags()));
        entity.setLanguage(req.getLanguage());
        entity.setCreatedAt(LocalDateTime.now());
        repository.save(entity);

        log.info("Summary created: {} → {}", entity.getId(), entity.getVideoTitle());
        return toResponse(entity);
    }

    // ── GET /api/history ───────────────────────────────────────────────

    @GetMapping("/history")
    public List<HistoryItem> listHistory() {
        List<HistoryItem> items = new ArrayList<>();
        for (SummaryEntity e : repository.findAllByOrderByCreatedAtDesc()) {
            HistoryItem item = new HistoryItem();
            item.setId(e.getId());
            item.setVideoTitle(e.getVideoTitle());
            item.setVideoUrl(e.getVideoUrl());
            item.setCreatedAt(e.getCreatedAt());
            items.add(item);
        }
        return items;
    }

    // ── GET /api/summary/{id} ──────────────────────────────────────────

    @GetMapping("/summary/{id}")
    public SummaryResponse getSummary(@PathVariable String id) {
        SummaryEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Summary not found"));
        return toResponse(entity);
    }

    // ── GET /health ────────────────────────────────────────────────────

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "VideoSummary AI (Spring Boot)");
    }

    // ── helpers ────────────────────────────────────────────────────────

    private String toJson(Object obj) {
        try { return mapper.writeValueAsString(obj); }
        catch (JsonProcessingException e) { return "[]"; }
    }

    private SummaryResponse toResponse(SummaryEntity e) {
        SummaryResponse r = new SummaryResponse();
        r.setId(e.getId());
        r.setVideoUrl(e.getVideoUrl());
        r.setVideoTitle(e.getVideoTitle());
        r.setDurationSeconds(e.getDurationSeconds());
        r.setSummary(e.getSummary());
        r.setKeyPoints(parseJsonList(e.getKeyPoints(), String.class));
        r.setTimeline(parseJsonList(e.getTimeline(), TimelineItem.class));
        r.setTags(parseJsonList(e.getTags(), String.class));
        r.setLanguage(e.getLanguage());
        r.setCreatedAt(e.getCreatedAt());
        return r;
    }

    private <T> List<T> parseJsonList(String json, Class<T> clazz) {
        if (json == null || json.isBlank()) return List.of();
        try {
            var type = mapper.getTypeFactory().constructCollectionType(List.class, clazz);
            return mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse JSON list: {}", json.substring(0, Math.min(100, json.length())));
            return List.of();
        }
    }
}
