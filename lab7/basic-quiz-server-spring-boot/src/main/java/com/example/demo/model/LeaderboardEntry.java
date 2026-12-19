package com.example.demo.model;

import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** One finished quiz on the leaderboard. */
public class LeaderboardEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("MMM d, HH:mm");

    private final String name;
    private final int score;
    private final int total;
    private final String categoryLabel;
    private final Instant createdAt;

    public LeaderboardEntry(String name, int score, int total, String categoryLabel, Instant createdAt) {
        this.name = name;
        this.score = score;
        this.total = total;
        this.categoryLabel = categoryLabel;
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public int getTotal() {
        return total;
    }

    public String getCategoryLabel() {
        return categoryLabel;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public int getPercentage() {
        return (int) Math.round(100.0 * score / total);
    }

    /** Date and time for display, in the server's time zone. */
    public String getWhen() {
        return WHEN.format(createdAt.atZone(ZoneId.systemDefault()));
    }
}
