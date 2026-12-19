package com.example.demo.model;

import java.io.Serializable;
import java.util.Objects;

/** One true/false statement with the explanation shown after it is answered. */
public class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String text;
    private final boolean answer;
    private final String explanation;
    private final Category category;

    public Question(int id, String text, boolean answer, String explanation, Category category) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text must not be blank");
        }
        if (category == null) {
            throw new IllegalArgumentException("Question category must not be null");
        }
        this.id = id;
        this.text = text.trim();
        this.answer = answer;
        this.explanation = explanation == null ? "" : explanation.trim();
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    /** The correct answer: true or false. */
    public boolean isAnswer() {
        return answer;
    }

    public String getAnswerLabel() {
        return answer ? "True" : "False";
    }

    public String getExplanation() {
        return explanation;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isCorrectAnswer(boolean given) {
        return given == answer;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Question other && other.id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Question#" + id + "[" + text + "]";
    }
}
