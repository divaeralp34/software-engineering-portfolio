package com.example.demo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One player's run through a list of questions.
 *
 * <p>The flow for each question is: {@link #submitAnswer(boolean)} records the answer and
 * waits ("awaiting next") so feedback can be shown, then {@link #next()} moves on.
 * After the last {@code next()} the quiz is finished.
 */
public class Quiz implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String playerName;
    private final Category category;
    private final List<Question> questions;
    private final boolean practice;
    private final List<AnswerRecord> records = new ArrayList<>();

    private int index = 0;
    private boolean awaitingNext = false;
    private int score = 0;
    private int streak = 0;
    private int bestStreak = 0;
    private boolean resultSaved = false;

    public Quiz(String playerName, Category category, List<Question> questions) {
        this(playerName, category, questions, false);
    }

    /**
     * @param category the topic, or null for every topic
     * @param practice practice rounds (such as "retry missed") are not added to the leaderboard
     */
    public Quiz(String playerName, Category category, List<Question> questions, boolean practice) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("A quiz needs at least one question");
        }
        this.playerName = PlayerName.clean(playerName);
        this.category = category;
        this.questions = Collections.unmodifiableList(new ArrayList<>(questions));
        this.practice = practice;
    }

    // ---- actions ----

    /** Records the player's answer to the current question. */
    public AnswerRecord submitAnswer(boolean answer) {
        if (isFinished()) {
            throw new IllegalStateException("The quiz is already finished");
        }
        if (awaitingNext) {
            throw new IllegalStateException("This question is already answered; call next()");
        }
        AnswerRecord record = new AnswerRecord(getCurrentQuestion(), answer);
        records.add(record);
        if (record.isCorrect()) {
            score++;
            streak++;
            bestStreak = Math.max(bestStreak, streak);
        } else {
            streak = 0;
        }
        awaitingNext = true;
        return record;
    }

    /** Moves to the next question, or finishes the quiz after the last one. */
    public void next() {
        if (!awaitingNext) {
            throw new IllegalStateException("Answer the current question first");
        }
        index++;
        awaitingNext = false;
    }

    public void markResultSaved() {
        resultSaved = true;
    }

    // ---- state ----

    public Question getCurrentQuestion() {
        return isFinished() ? null : questions.get(index);
    }

    public boolean isFinished() {
        return index >= questions.size();
    }

    public boolean isAwaitingNext() {
        return awaitingNext;
    }

    public boolean isLastQuestion() {
        return index == questions.size() - 1;
    }

    public boolean isPractice() {
        return practice;
    }

    public boolean isResultSaved() {
        return resultSaved;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Category getCategory() {
        return category;
    }

    public String getCategoryLabel() {
        return category == null ? "All topics" : category.getLabel();
    }

    public int getTotal() {
        return questions.size();
    }

    /** 1-based number of the current question (stays at the total once finished). */
    public int getCurrentNumber() {
        return Math.min(index + 1, questions.size());
    }

    public int getScore() {
        return score;
    }

    public int getStreak() {
        return streak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public int getAnsweredCount() {
        return records.size();
    }

    /** Share of questions answered so far, 0 to 100. */
    public int getProgressPercent() {
        return (int) Math.round(100.0 * records.size() / questions.size());
    }

    /** Share of all questions answered correctly, 0 to 100. */
    public int getPercentage() {
        return (int) Math.round(100.0 * score / questions.size());
    }

    public String getVerdict() {
        int pct = getPercentage();
        if (pct == 100) {
            return "Perfect score";
        } else if (pct >= 80) {
            return "Excellent";
        } else if (pct >= 60) {
            return "Good work";
        } else if (pct >= 40) {
            return "Getting there";
        }
        return "Worth another try";
    }

    public List<AnswerRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public AnswerRecord getLastRecord() {
        return records.isEmpty() ? null : records.get(records.size() - 1);
    }

    public List<Question> getMissedQuestions() {
        List<Question> missed = new ArrayList<>();
        for (AnswerRecord r : records) {
            if (!r.isCorrect()) {
                missed.add(r.getQuestion());
            }
        }
        return missed;
    }

    /**
     * One state per question for the progress strip:
     * "correct", "wrong", "current" or "pending".
     */
    public List<String> getPips() {
        List<String> pips = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            if (i < records.size()) {
                pips.add(records.get(i).isCorrect() ? "correct" : "wrong");
            } else if (i == index && !isFinished()) {
                pips.add("current");
            } else {
                pips.add("pending");
            }
        }
        return pips;
    }
}
