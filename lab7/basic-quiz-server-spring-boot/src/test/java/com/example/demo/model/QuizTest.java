package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QuizTest {

    private Question q1, q2, q3, q4;
    private Quiz quiz;

    @BeforeEach
    void setUp() {
        q1 = new Question(1, "One is true", true, "e1", Category.JAVA);
        q2 = new Question(2, "Two is false", false, "e2", Category.JAVA);
        q3 = new Question(3, "Three is true", true, "e3", Category.SPACE);
        q4 = new Question(4, "Four is false", false, "e4", Category.SPACE);
        quiz = new Quiz("Ada", Category.JAVA, List.of(q1, q2, q3, q4));
    }

    /** Answers the current question correctly and moves on. */
    private void answerRight() {
        quiz.submitAnswer(quiz.getCurrentQuestion().isAnswer());
        quiz.next();
    }

    private void answerWrong() {
        quiz.submitAnswer(!quiz.getCurrentQuestion().isAnswer());
        quiz.next();
    }

    // ---- starting state ----

    @Test
    void startsOnTheFirstQuestionWithNothingScored() {
        assertEquals(q1, quiz.getCurrentQuestion());
        assertEquals(1, quiz.getCurrentNumber());
        assertEquals(4, quiz.getTotal());
        assertEquals(0, quiz.getScore());
        assertEquals(0, quiz.getStreak());
        assertFalse(quiz.isFinished());
        assertFalse(quiz.isAwaitingNext());
        assertNull(quiz.getLastRecord());
        assertTrue(quiz.getRecords().isEmpty());
    }

    @Test
    void usesCleanedPlayerNameAndCategoryLabel() {
        assertEquals("Ada", quiz.getPlayerName());
        assertEquals("Java language", quiz.getCategoryLabel());
        assertEquals("Anonymous", new Quiz("  ", null, List.of(q1)).getPlayerName());
        assertEquals("All topics", new Quiz("x", null, List.of(q1)).getCategoryLabel());
    }

    @Test
    void rejectsEmptyOrNullQuestionList() {
        assertThrows(IllegalArgumentException.class, () -> new Quiz("x", null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Quiz("x", null, null));
    }

    // ---- answering ----

    @Test
    void correctAnswerScoresAndWaitsForNext() {
        AnswerRecord record = quiz.submitAnswer(true);
        assertTrue(record.isCorrect());
        assertEquals(1, quiz.getScore());
        assertEquals(1, quiz.getStreak());
        assertTrue(quiz.isAwaitingNext());
        assertSame(record, quiz.getLastRecord());
        assertEquals(q1, quiz.getCurrentQuestion(), "still on the same question until next()");
    }

    @Test
    void wrongAnswerDoesNotScoreAndResetsStreak() {
        quiz.submitAnswer(true);
        quiz.next();
        AnswerRecord record = quiz.submitAnswer(true); // q2 is false, so this is wrong
        assertFalse(record.isCorrect());
        assertEquals("True", record.getGivenAnswerLabel());
        assertEquals(1, quiz.getScore());
        assertEquals(0, quiz.getStreak());
        assertEquals(1, quiz.getBestStreak());
    }

    @Test
    void cannotAnswerTwiceWithoutNext() {
        quiz.submitAnswer(true);
        assertThrows(IllegalStateException.class, () -> quiz.submitAnswer(true));
        assertEquals(1, quiz.getAnsweredCount());
    }

    @Test
    void cannotCallNextBeforeAnswering() {
        assertThrows(IllegalStateException.class, () -> quiz.next());
    }

    @Test
    void nextMovesToTheFollowingQuestion() {
        quiz.submitAnswer(true);
        quiz.next();
        assertEquals(q2, quiz.getCurrentQuestion());
        assertEquals(2, quiz.getCurrentNumber());
        assertFalse(quiz.isAwaitingNext());
    }

    // ---- streaks ----

    @Test
    void bestStreakKeepsTheLongestRun() {
        answerRight();
        answerRight();
        answerRight();   // streak of 3
        answerWrong();   // reset
        assertEquals(0, quiz.getStreak());
        assertEquals(3, quiz.getBestStreak());
    }

    // ---- finishing ----

    @Test
    void finishesAfterTheLastNext() {
        for (int i = 0; i < 3; i++) {
            answerRight();
        }
        assertTrue(quiz.isLastQuestion());
        quiz.submitAnswer(false);
        assertFalse(quiz.isFinished(), "still showing feedback for the last question");
        quiz.next();
        assertTrue(quiz.isFinished());
        assertNull(quiz.getCurrentQuestion());
        assertEquals(4, quiz.getCurrentNumber(), "number stays at the total");
    }

    @Test
    void cannotAnswerAfterFinishing() {
        for (int i = 0; i < 4; i++) {
            answerRight();
        }
        assertThrows(IllegalStateException.class, () -> quiz.submitAnswer(true));
    }

    // ---- percentages and verdicts ----

    @Test
    void percentagesAndProgressFollowTheAnswers() {
        assertEquals(0, quiz.getProgressPercent());
        answerRight();
        assertEquals(25, quiz.getProgressPercent());
        assertEquals(25, quiz.getPercentage());
        answerWrong();
        assertEquals(50, quiz.getProgressPercent());
        assertEquals(25, quiz.getPercentage());
    }

    @Test
    void percentageIsRounded() {
        Quiz three = new Quiz("x", null, List.of(q1, q2, q3));
        three.submitAnswer(true);
        assertEquals(33, three.getPercentage());
        three.next();
        three.submitAnswer(false);
        assertEquals(67, three.getPercentage());
    }

    @Test
    void verdictMatchesScoreBands() {
        assertEquals("Perfect score", finishWithCorrect(4).getVerdict());
        assertEquals("Excellent", finishWithCorrect(10, 8).getVerdict());
        assertEquals("Good work", finishWithCorrect(10, 6).getVerdict());
        assertEquals("Getting there", finishWithCorrect(10, 4).getVerdict());
        assertEquals("Worth another try", finishWithCorrect(10, 1).getVerdict());
    }

    private Quiz finishWithCorrect(int correct) {
        return finishWithCorrect(4, correct);
    }

    /** Builds a quiz of {@code total} true statements and answers {@code correct} of them right. */
    private Quiz finishWithCorrect(int total, int correct) {
        List<Question> qs = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            qs.add(new Question(100 + i, "Statement " + i, true, "", Category.JAVA));
        }
        Quiz q = new Quiz("x", null, qs);
        for (int i = 0; i < total; i++) {
            q.submitAnswer(i < correct);
            q.next();
        }
        return q;
    }

    // ---- review helpers ----

    @Test
    void missedQuestionsListsOnlyWrongAnswersInOrder() {
        answerRight();   // q1
        answerWrong();   // q2
        answerRight();   // q3
        answerWrong();   // q4
        assertEquals(List.of(q2, q4), quiz.getMissedQuestions());
    }

    @Test
    void pipsShowCorrectWrongCurrentAndPending() {
        assertEquals(List.of("current", "pending", "pending", "pending"), quiz.getPips());
        answerRight();
        answerWrong();
        assertEquals(List.of("correct", "wrong", "current", "pending"), quiz.getPips());
        quiz.submitAnswer(quiz.getCurrentQuestion().isAnswer());
        assertEquals(List.of("correct", "wrong", "correct", "pending"), quiz.getPips());
    }

    @Test
    void pipsHaveNoCurrentWhenFinished() {
        for (int i = 0; i < 4; i++) {
            answerRight();
        }
        assertEquals(List.of("correct", "correct", "correct", "correct"), quiz.getPips());
    }

    @Test
    void recordsCannotBeModifiedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> quiz.getRecords().add(null));
    }

    // ---- flags ----

    @Test
    void practiceAndResultSavedFlags() {
        assertFalse(quiz.isPractice());
        assertTrue(new Quiz("x", null, List.of(q1), true).isPractice());
        assertFalse(quiz.isResultSaved());
        quiz.markResultSaved();
        assertTrue(quiz.isResultSaved());
    }

    @Test
    void answerRecordRejectsNullQuestion() {
        assertThrows(IllegalArgumentException.class, () -> new AnswerRecord(null, true));
    }
}
