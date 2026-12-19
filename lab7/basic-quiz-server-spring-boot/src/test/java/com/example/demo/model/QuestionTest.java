package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class QuestionTest {

    private Question sample(int id, boolean answer) {
        return new Question(id, "  Earth is round.  ", answer, "  Because.  ", Category.SPACE);
    }

    @Test
    void storesFieldsAndTrimsText() {
        Question q = sample(7, true);
        assertEquals(7, q.getId());
        assertEquals("Earth is round.", q.getText());
        assertEquals("Because.", q.getExplanation());
        assertEquals(Category.SPACE, q.getCategory());
        assertTrue(q.isAnswer());
    }

    @Test
    void answerLabelMatchesAnswer() {
        assertEquals("True", sample(1, true).getAnswerLabel());
        assertEquals("False", sample(1, false).getAnswerLabel());
    }

    @Test
    void checksGivenAnswer() {
        Question q = sample(1, false);
        assertTrue(q.isCorrectAnswer(false));
        assertFalse(q.isCorrectAnswer(true));
    }

    @Test
    void nullExplanationBecomesEmpty() {
        assertEquals("", new Question(1, "Text", true, null, Category.JAVA).getExplanation());
    }

    @Test
    void rejectsBlankOrNullText() {
        assertThrows(IllegalArgumentException.class, () -> new Question(1, "  ", true, "", Category.JAVA));
        assertThrows(IllegalArgumentException.class, () -> new Question(1, null, true, "", Category.JAVA));
    }

    @Test
    void rejectsNullCategory() {
        assertThrows(IllegalArgumentException.class, () -> new Question(1, "Text", true, "", null));
    }

    @Test
    void equalityIsBasedOnId() {
        assertEquals(sample(3, true), sample(3, false));
        assertEquals(sample(3, true).hashCode(), sample(3, false).hashCode());
        assertNotEquals(sample(3, true), sample(4, true));
    }
}
