package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LeaderboardTest {

    /** A clock we can move forward so "who finished first" is predictable. */
    static class TickingClock extends Clock {
        private Instant now = Instant.parse("2026-11-21T10:00:00Z");
        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { Instant i = now; now = now.plusSeconds(1); return i; }
    }

    private Leaderboard board;

    @BeforeEach
    void setUp() {
        board = new Leaderboard(new TickingClock());
    }

    @Test
    void startsEmpty() {
        assertEquals(0, board.size());
        assertTrue(board.top(10).isEmpty());
    }

    @Test
    void addReturnsTheNewEntry() {
        LeaderboardEntry e = board.add("Ada", 8, 10, "All topics");
        assertEquals("Ada", e.getName());
        assertEquals(8, e.getScore());
        assertEquals(10, e.getTotal());
        assertEquals(80, e.getPercentage());
        assertEquals("All topics", e.getCategoryLabel());
        assertFalse(e.getWhen().isBlank());
    }

    @Test
    void ranksByPercentageHighestFirst() {
        board.add("low", 3, 10, "x");
        board.add("high", 10, 10, "x");
        board.add("mid", 7, 10, "x");
        List<LeaderboardEntry> top = board.top(10);
        assertEquals("high", top.get(0).getName());
        assertEquals("mid", top.get(1).getName());
        assertEquals("low", top.get(2).getName());
    }

    @Test
    void percentageBeatsRawScore() {
        board.add("fiveOfFive", 5, 5, "x");      // 100%
        board.add("nineOfTen", 9, 10, "x");      // 90%
        assertEquals("fiveOfFive", board.top(1).get(0).getName());
    }

    @Test
    void tieOnPercentageFavoursMoreQuestions() {
        board.add("short", 5, 5, "x");
        board.add("long", 10, 10, "x");
        assertEquals("long", board.top(2).get(0).getName());
    }

    @Test
    void fullTieFavoursWhoFinishedFirst() {
        board.add("first", 4, 5, "x");
        board.add("second", 4, 5, "x");
        assertEquals("first", board.top(2).get(0).getName());
    }

    @Test
    void topLimitsTheNumberReturned() {
        for (int i = 0; i < 5; i++) {
            board.add("p" + i, i, 5, "x");
        }
        assertEquals(3, board.top(3).size());
        assertEquals(5, board.top(100).size());
        assertEquals(0, board.top(0).size());
    }

    @Test
    void topRejectsNegative() {
        assertThrows(IllegalArgumentException.class, () -> board.top(-1));
    }

    @Test
    void cleansNames() {
        assertEquals("Anonymous", board.add("   ", 1, 1, "x").getName());
        assertEquals("Ada L", board.add("  Ada   L ", 1, 1, "x").getName());
    }

    @Test
    void rejectsImpossibleScores() {
        assertThrows(IllegalArgumentException.class, () -> board.add("a", 11, 10, "x"));
        assertThrows(IllegalArgumentException.class, () -> board.add("a", -1, 10, "x"));
        assertThrows(IllegalArgumentException.class, () -> board.add("a", 0, 0, "x"));
        assertEquals(0, board.size());
    }

    @Test
    void keepsOnlyTheBestEntries() {
        for (int i = 0; i < Leaderboard.MAX_ENTRIES + 5; i++) {
            board.add("p" + i, 5, 10, "x");
        }
        assertEquals(Leaderboard.MAX_ENTRIES, board.size());
        board.add("star", 10, 10, "x");
        assertEquals("star", board.top(1).get(0).getName());
        assertEquals(Leaderboard.MAX_ENTRIES, board.size());
    }

    @Test
    void clearEmptiesTheBoard() {
        board.add("a", 1, 1, "x");
        board.clear();
        assertEquals(0, board.size());
    }

    @Test
    void returnedListIsACopy() {
        board.add("a", 1, 1, "x");
        board.top(10).clear();
        assertEquals(1, board.size());
    }
}
