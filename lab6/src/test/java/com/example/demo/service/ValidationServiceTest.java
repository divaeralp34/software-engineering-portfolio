package com.example.demo.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationServiceTest {

    private final ValidationService service = new ValidationService();

    @Test
    void emailWithAtAndValidDomainFormatIsValid() {
        assertTrue(service.isEmailValid("alan@ias.edu"));
    }

    @Test
    void emailWithoutAtSignIsInvalid() {
        assertFalse(service.isEmailValid("alan.ias.edu"));
    }

    @Test
    void emailWithoutDomainDotIsInvalid() {
        assertFalse(service.isEmailValid("alan@ias"));
    }

    @Test
    void blankEmailIsInvalid() {
        assertFalse(service.isEmailValid(" "));
    }

    @Test
    void shortPasswordIsWeak() {
        assertEquals("Weak", service.getPasswordQuality("Ab1!"));
    }

    @Test
    void passwordWithAtLeastEightCharactersIsModerateWhenItMissesStrongCriteria() {
        assertEquals("Moderate", service.getPasswordQuality("password123"));
    }

    @Test
    void longPasswordWithAllCharacterTypesIsStrong() {
        assertEquals("Strong", service.getPasswordQuality("Example@12345"));
    }

    @Test
    void longPasswordWithoutSpecialCharacterIsModerate() {
        assertEquals("Moderate", service.getPasswordQuality("Example123456"));
    }
}
