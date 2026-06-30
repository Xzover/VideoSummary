package com.videosummary.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LangChain-equivalent summarization using Spring AI ChatClient.
 */
@Service
public class SummaryService {

    private static final Logger log = LoggerFactory.getLogger(SummaryService.class);
    private final ChatClient.Builder chatClientBuilder;
    private final ObjectMapper mapper = new ObjectMapper();

    public SummaryService(ChatClient.Builder chatClientBuilder) {
        this.chatClientBuilder = chatClientBuilder;
    }

    // ── Prompt templates ─────────────────────────────────────────────────

    private static final String SYSTEM_PROMPT = """
        You are a professional video content analyst. Your task is to summarize \
        video transcripts into a well-structured, informative report.

        Follow these rules strictly:
        1. Write in {language}. If "auto", use the transcript's dominant language.
        2. Output ONLY valid JSON — no markdown fences, no extra text.
        3. The JSON must have exactly these keys:
           - "title": a concise, descriptive title for the video (string)
           - "summary": a 2-4 paragraph narrative summary in markdown (string)
           - "keyPoints": 5-8 bullet takeaways as an array of strings
           - "timeline": array of {"timestamp": "MM:SS", "title": "...", \
              "description": "..."} objects (4-10 entries)
           - "tags": 5-10 topic/category tags as an array of strings

        Be accurate, neutral, and thorough. Do not invent content not present in the transcript.
        """;

    // ── Public API ───────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public SummaryResult summarize(String transcript, String language, String detailLevel) {
        String userMessage = String.format("""
            Transcript:
            ---
            %s
            ---

            Detail level: %s
            Generate the JSON now:""",
            truncateIfNeeded(transcript),
            detailPrompt(detailLevel)
        );

        ChatClient client = chatClientBuilder.build();
        String raw = client.prompt()
                .system(SYSTEM_PROMPT.replace("{language}", language))
                .user(userMessage)
                .call()
                .content();

        return parseResponse(raw);
    }

    // ── helpers ──────────────────────────────────────────────────────────

    private String truncateIfNeeded(String transcript) {
        if (transcript.length() > 150_000) {
            log.warn("Transcript too long ({} chars), truncating to 150k", transcript.length());
            return transcript.substring(0, 150_000)
                    + "\n\n[Transcript truncated due to length...]";
        }
        return transcript;
    }

    private String detailPrompt(String level) {
        return switch (level) {
            case "brief" -> "Keep the summary to 1 short paragraph. Only 3-4 key points. Only 3-4 timeline items.";
            case "detailed" -> "Write a comprehensive 4+ paragraph summary with 8+ key points and 8-10 timeline items.";
            default -> "Provide a balanced 2-3 paragraph summary with 5-7 key points and 5-8 timeline items.";
        };
    }

    @SuppressWarnings("unchecked")
    private SummaryResult parseResponse(String raw) {
        String cleaned = raw.strip();
        cleaned = cleaned.replaceAll("^```(?:json)?\\s*", "");
        cleaned = cleaned.replaceAll("\\s*```$", "");

        try {
            Map<String, Object> map = mapper.readValue(cleaned, Map.class);
            return buildResult(map);
        } catch (JsonProcessingException e) {
            Matcher m = Pattern.compile("\\{.*\\}", Pattern.DOTALL).matcher(cleaned);
            if (m.find()) {
                try {
                    Map<String, Object> map = mapper.readValue(m.group(), Map.class);
                    return buildResult(map);
                } catch (JsonProcessingException ex) {
                    throw new SummaryException("Failed to parse LLM output as JSON: " + raw.substring(0, 300));
                }
            }
            throw new SummaryException("Failed to parse LLM output as JSON: " + raw.substring(0, 300));
        }
    }

    private SummaryResult buildResult(Map<String, Object> map) {
        return new SummaryResult(
                stringOrEmpty(map, "title"),
                stringOrEmpty(map, "summary"),
                listOfStrings(map, "keyPoints"),
                listOfMaps(map, "timeline"),
                listOfStrings(map, "tags")
        );
    }

    private String stringOrEmpty(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v instanceof String s ? s : "";
    }

    @SuppressWarnings("unchecked")
    private List<String> listOfStrings(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v instanceof List<?> list) {
            return list.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .toList();
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> listOfMaps(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v instanceof List<?> list) {
            return list.stream()
                    .filter(Map.class::isInstance)
                    .map(item -> (Map<String, Object>) item)
                    .map(m -> Map.of(
                            "timestamp", String.valueOf(m.getOrDefault("timestamp", "")),
                            "title", String.valueOf(m.getOrDefault("title", "")),
                            "description", String.valueOf(m.getOrDefault("description", ""))
                    ))
                    .toList();
        }
        return List.of();
    }

    // ── inner types ─────────────────────────────────────────────────────

    public record SummaryResult(
            String title,
            String summary,
            List<String> keyPoints,
            List<Map<String, String>> timeline,
            List<String> tags
    ) {}

    public static class SummaryException extends RuntimeException {
        public SummaryException(String message) { super(message); }
    }
}
