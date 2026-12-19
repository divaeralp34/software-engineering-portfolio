package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class QuestionBankTest {

    private final QuestionBank bank = new QuestionBank();

    @Test
    void defaultBankHasPlentyOfQuestions() {
        assertTrue(bank.size() >= 20);
        assertEquals(bank.size(), bank.getAll().size());
    }

    @Test
    void everyCategoryHasAtLeastFiveQuestions() {
        for (Category c : Category.values()) {
            assertTrue(bank.countByCategory(c) >= 5, c + " has too few questions");
        }
    }

    @Test
    void idsAreUnique() {
        Set<Integer> ids = new HashSet<>();
        for (Question q : bank.getAll()) {
            assertTrue(ids.add(q.getId()), "duplicate id " + q.getId());
        }
    }

    @Test
    void everyQuestionHasAnExplanation() {
        for (Question q : bank.getAll()) {
            assertFalse(q.getExplanation().isBlank(), "no explanation for " + q);
        }
    }

    @Test
    void bankContainsBothTrueAndFalseAnswers() {
        assertTrue(bank.getAll().stream().anyMatch(Question::isAnswer));
        assertTrue(bank.getAll().stream().anyMatch(q -> !q.isAnswer()));
    }

    @Test
    void getByCategoryFilters() {
        for (Question q : bank.getByCategory(Category.JAVA)) {
            assertEquals(Category.JAVA, q.getCategory());
        }
    }

    @Test
    void nullCategoryMeansEveryQuestion() {
        assertEquals(bank.size(), bank.getByCategory(null).size());
        assertEquals(bank.size(), bank.countByCategory(null));
    }

    @Test
    void categoryCountsAddUpToTotal() {
        int sum = 0;
        for (Category c : Category.values()) {
            sum += bank.countByCategory(c);
        }
        assertEquals(bank.size(), sum);
    }

    @Test
    void findByIdFindsOrReturnsEmpty() {
        assertTrue(bank.findById(1).isPresent());
        assertTrue(bank.findById(-99).isEmpty());
    }

    @Test
    void pickReturnsRequestedNumberWithoutDuplicates() {
        List<Question> picked = bank.pick(null, 10, new Random(1));
        assertEquals(10, picked.size());
        assertEquals(10, new HashSet<>(picked).size());
    }

    @Test
    void pickStaysInsideTheCategory() {
        for (Question q : bank.pick(Category.SPRING, 5, new Random(2))) {
            assertEquals(Category.SPRING, q.getCategory());
        }
    }

    @Test
    void pickReturnsEverythingWhenAskedForTooMany() {
        assertEquals(bank.countByCategory(Category.SPACE), bank.pick(Category.SPACE, 1000, new Random(3)).size());
    }

    @Test
    void sameSeedGivesSameOrderDifferentSeedUsuallyDoesNot() {
        assertEquals(bank.pick(null, 10, new Random(42)), bank.pick(null, 10, new Random(42)));
        assertNotEquals(bank.pick(null, 10, new Random(42)), bank.pick(null, 10, new Random(43)));
    }

    @Test
    void pickRejectsCountBelowOne() {
        assertThrows(IllegalArgumentException.class, () -> bank.pick(null, 0, new Random()));
    }

    @Test
    void pickRejectsCategoryWithNoQuestions() {
        QuestionBank small = new QuestionBank(List.of(new Question(1, "Only one", true, "", Category.JAVA)));
        assertThrows(IllegalArgumentException.class, () -> small.pick(Category.SPACE, 1, new Random()));
    }

    @Test
    void bankRejectsEmptyOrNullList() {
        assertThrows(IllegalArgumentException.class, () -> new QuestionBank(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new QuestionBank(null));
    }

    @Test
    void listFromBankCannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> bank.getAll().clear());
    }
}
