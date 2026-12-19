package com.example.demo.model;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * In-memory list of the best finished quizzes. Safe to share between requests.
 * Entries are ranked by percentage, then by number of questions (a harder quiz ranks higher),
 * then by who finished first.
 */
public class Leaderboard {
    /** Entries beyond this many are dropped so the list cannot grow forever. */
    public static final int MAX_ENTRIES = 50;

    private static final Comparator<LeaderboardEntry> RANKING =
            Comparator.comparingInt(LeaderboardEntry::getPercentage).reversed()
                    .thenComparing(Comparator.comparingInt(LeaderboardEntry::getTotal).reversed())
                    .thenComparing(LeaderboardEntry::getCreatedAt);

    private final List<LeaderboardEntry> entries = new ArrayList<>();
    private final Clock clock;

    public Leaderboard() {
        this(Clock.systemDefaultZone());
    }

    public Leaderboard(Clock clock) {
        this.clock = clock;
    }

    public synchronized LeaderboardEntry add(String name, int score, int total, String categoryLabel) {
        if (total < 1) {
            throw new IllegalArgumentException("total must be at least 1");
        }
        if (score < 0 || score > total) {
            throw new IllegalArgumentException("score must be between 0 and total");
        }
        LeaderboardEntry entry = new LeaderboardEntry(
                PlayerName.clean(name), score, total, categoryLabel, Instant.now(clock));
        entries.add(entry);
        entries.sort(RANKING);
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
        return entry;
    }

    /** The best {@code n} entries, best first. */
    public synchronized List<LeaderboardEntry> top(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative");
        }
        return new ArrayList<>(entries.subList(0, Math.min(n, entries.size())));
    }

    public synchronized int size() {
        return entries.size();
    }

    public synchronized void clear() {
        entries.clear();
    }
}
