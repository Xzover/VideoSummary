package com.videosummary.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;

/**
 * Extracts video metadata and subtitles via yt-dlp CLI.
 */
@Service
public class TranscriptService {

    private static final Logger log = LoggerFactory.getLogger(TranscriptService.class);
    private final String ytDlpPath;

    public TranscriptService(@Value("${video-summary.yt-dlp-path:yt-dlp}") String ytDlpPath) {
        this.ytDlpPath = ytDlpPath;
    }

    public VideoMeta getMetadata(String url) {
        try {
            String[] cmd = { ytDlpPath, "--print", "%(title)s", "--print", "%(duration)s", "--skip-download", url };
            ProcessResult r = run(cmd, 30);
            String[] lines = r.stdout.split("\\R");
            String title = lines.length > 0 ? lines[0].strip() : "Unknown";
            Integer duration = parseDuration(lines.length > 1 ? lines[1].strip() : null);
            return new VideoMeta(title, duration);
        } catch (Exception e) {
            log.warn("yt-dlp metadata failed for {}: {}", url, e.getMessage());
            return new VideoMeta("Unknown", null);
        }
    }

    public String extractTranscript(String url) {
        Path tmpDir = null;
        try {
            tmpDir = Files.createTempDirectory("yt-subs-");
            String outTmpl = tmpDir.resolve("%(id)s").toString();

            String[] cmd = {
                ytDlpPath,
                "--skip-download",
                "--write-auto-subs",
                "--sub-langs", "en,zh-Hans,zh,ja,ko,all",
                "--sub-format", "vtt",
                "--output", outTmpl,
                "--no-warnings",
                url
            };
            run(cmd, 120);

            Path vttFile;
            try (var stream = Files.list(tmpDir)) {
                vttFile = stream
                        .filter(f -> f.getFileName().toString().endsWith(".vtt"))
                        .findFirst()
                        .orElse(null);
            }

            if (vttFile == null) {
                throw new TranscriptException(
                    "No subtitles found. This video may not have auto-generated captions."
                );
            }

            return stripVtt(Files.readString(vttFile));
        } catch (TranscriptException e) {
            throw e;
        } catch (Exception e) {
            throw new TranscriptException("Transcript extraction failed: " + e.getMessage());
        } finally {
            if (tmpDir != null) {
                try { deleteRecursively(tmpDir); } catch (Exception ignored) {}
            }
        }
    }

    // ── helpers ──────────────────────────────────────────────────────────

    private ProcessResult run(String[] cmd, int timeoutSec) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        StringBuilder out = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                out.append(line).append("\n");
            }
        }

        boolean done = p.waitFor(timeoutSec, TimeUnit.SECONDS);
        if (!done) {
            p.destroyForcibly();
            throw new TranscriptException("yt-dlp timed out after " + timeoutSec + "s");
        }
        return new ProcessResult(out.toString(), p.exitValue());
    }

    private Integer parseDuration(String s) {
        if (s == null || s.isBlank()) return null;
        try { return (int) Double.parseDouble(s); } catch (NumberFormatException e) { return null; }
    }

    private String stripVtt(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String line : raw.split("\\R")) {
            String trimmed = line.strip();
            if (trimmed.isEmpty() || trimmed.contains("-->")
                    || trimmed.startsWith("WEBVTT") || trimmed.startsWith("Kind:")
                    || trimmed.matches("\\d+")) {
                continue;
            }
            sb.append(trimmed).append(" ");
        }
        return sb.toString().trim();
    }

    private void deleteRecursively(Path dir) throws IOException {
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (Exception ignored) {}
            });
        }
    }

    // ── inner types ─────────────────────────────────────────────────────

    public record VideoMeta(String title, Integer durationSeconds) {}

    public static class TranscriptException extends RuntimeException {
        public TranscriptException(String message) { super(message); }
    }

    private record ProcessResult(String stdout, int exitCode) {}
}
