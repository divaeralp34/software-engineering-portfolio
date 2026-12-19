package com.example.demo.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CategoryAndPlayerNameTest {

    @Test
    void fromParamFindsCategoryIgnoringCase() {
        assertEquals(Category.JAVA, Category.fromParam("JAVA"));
        assertEquals(Category.SPRING, Category.fromParam(" spring "));
    }

    @Test
    void fromParamReturnsNullForAllBlankNullOrUnknown() {
        assertNull(Category.fromParam("ALL"));
        assertNull(Category.fromParam(""));
        assertNull(Category.fromParam(null));
        assertNull(Category.fromParam("cooking"));
    }

    @Test
    void everyCategoryHasALabel() {
        for (Category c : Category.values()) {
            assertFalse(c.getLabel().isBlank());
        }
    }

    @Test
    void cleanTrimsAndCollapsesSpaces() {
        assertEquals("Ada Lovelace", PlayerName.clean("   Ada    Lovelace  "));
    }

    @Test
    void cleanFallsBackToAnonymous() {
        assertEquals("Anonymous", PlayerName.clean(null));
        assertEquals("Anonymous", PlayerName.clean("    "));
    }

    @Test
    void cleanLimitsLength() {
        String result = PlayerName.clean("x".repeat(50));
        assertEquals(PlayerName.MAX_LENGTH, result.length());
    }
}
