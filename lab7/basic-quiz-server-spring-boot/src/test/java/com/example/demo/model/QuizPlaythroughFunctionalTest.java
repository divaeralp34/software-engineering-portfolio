package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Functional tests for the model: several classes working together the way
 * the controller uses them, with no web layer involved.
 */
class QuizPlaythroughFunctionalTest {

    private final QuestionBank bank = new QuestionBank();

    /** Plays a whole quiz, answering right for the first {@code rightCount} questions and wrong after that. */
    private void play(Quiz quiz, int rightCount) {
        int asked = 0;
        while (!quiz.isFinished()) {
            boolean right = asked < rightCount;
            boolean answer = right == quiz.getCurrentQuestion().isAnswer();
            quiz.submitAnswer(answer);
            quiz.next();
            asked++;
        }
    }

    @Test
    void perfectRunOverTheWholeBank() {
        Quiz quiz = new Quiz("Ada", null, bank.pick(null, bank.size(), new Random(5)));
        play(quiz, bank.size());

        assertTrue(quiz.isFinished());
        assertEquals(bank.size(), quiz.getScore());
        assertEquals(100, quiz.getPercentage());
        assertEquals("Perfect score", quiz.getVerdict());
        assertEquals(bank.size(), quiz.getBestStreak());
        assertTrue(quiz.getMissedQuestions().isEmpty());
    }

    @Test
    void mixedRunThenRetryMissedThenLeaderboard() {
        Leaderboard board = new Leaderboard();

        // Round 1: 10 random questions, first 6 answered right, last 4 wrong.
        Quiz round1 = new Quiz("Grace", null, bank.pick(null, 10, new Random(7)));
        play(round1, 6);
        assertEquals(6, round1.getScore());
        assertEquals(60, round1.getPercentage());
        assertEquals("Good work", round1.getVerdict());
        assertEquals(6, round1.getBestStreak());

        // The controller adds the real round to the leaderboard.
        board.add(round1.getPlayerName(), round1.getScore(), round1.getTotal(), round1.getCategoryLabel());

        // Round 2: practice round made of the missed questions only.
        List<Question> missed = round1.getMissedQuestions();
        assertEquals(4, missed.size());
        Quiz round2 = new Quiz(round1.getPlayerName(), round1.getCategory(), missed, true);
        play(round2, 4);
        assertEquals(4, round2.getScore());
        assertEquals(100, round2.getPercentage());
        assertTrue(round2.isPractice());

        // Practice rounds are not added, so the board still has one entry.
        assertEquals(1, board.size());
        LeaderboardEntry entry = board.top(1).get(0);
        assertEquals("Grace", entry.getName());
        assertEquals("6 / 10", entry.getScore() + " / " + entry.getTotal());
    }

    @Test
    void singleTopicQuizOnlyAsksThatTopic() {
        Quiz quiz = new Quiz("Linus", Category.JAVA, bank.pick(Category.JAVA, 5, new Random(11)));
        while (!quiz.isFinished()) {
            assertEquals(Category.JAVA, quiz.getCurrentQuestion().getCategory());
            quiz.submitAnswer(true);
            quiz.next();
        }
        assertEquals(5, quiz.getAnsweredCount());
        assertEquals("Java language", quiz.getCategoryLabel());
    }

    @Test
    void progressMovesFromZeroToOneHundred() {
        Quiz quiz = new Quiz("Ken", null, bank.pick(null, 4, new Random(3)));
        int[] expected = {25, 50, 75, 100};
        for (int step = 0; step < 4; step++) {
            quiz.submitAnswer(true);
            assertEquals(expected[step], quiz.getProgressPercent());
            quiz.next();
        }
        assertTrue(quiz.isFinished());
    }

    @Test
    void leaderboardRanksSeveralPlayers() {
        Leaderboard board = new Leaderboard();
        String[] names = {"Ana", "Ben", "Cem"};
        int[] rights = {4, 10, 7};
        for (int i = 0; i < names.length; i++) {
            Quiz quiz = new Quiz(names[i], null, bank.pick(null, 10, new Random(i)));
            play(quiz, rights[i]);
            board.add(quiz.getPlayerName(), quiz.getScore(), quiz.getTotal(), quiz.getCategoryLabel());
        }
        List<LeaderboardEntry> top = board.top(3);
        assertEquals("Ben", top.get(0).getName());
        assertEquals("Cem", top.get(1).getName());
        assertEquals("Ana", top.get(2).getName());
    }
}
