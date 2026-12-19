package com.example.demo.model;

import java.io.Serializable;

/** What the player answered for one question, and whether it was right. */
public class AnswerRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Question question;
    private final boolean givenAnswer;
    private final boolean correct;

    public AnswerRecord(Question question, boolean givenAnswer) {
        if (question == null) {
            throw new IllegalArgumentException("question must not be null");
        }
        this.question = question;
        this.givenAnswer = givenAnswer;
        this.correct = question.isCorrectAnswer(givenAnswer);
    }

    public Question getQuestion() {
        return question;
    }

    public boolean isGivenAnswer() {
        return givenAnswer;
    }

    public String getGivenAnswerLabel() {
        return givenAnswer ? "True" : "False";
    }

    public boolean isCorrect() {
        return correct;
    }
}
