package com.example.demo.service;

import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class ValidationService {

    // A basic email-format check, not a guarantee that the mailbox exists.
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public boolean isEmailValid(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /*
     * Password-quality rules used for this lab:
     * Weak: fewer than 8 characters.
     * Strong: at least 12 characters and includes lowercase, uppercase,
     * a digit, and a special character.
     * Moderate: all other passwords with at least 8 characters.
     */
    public String getPasswordQuality(String password) {
        if (password == null || password.length() < 8) {
            return "Weak";
        }

        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[^A-Za-z0-9].*");

        if (password.length() >= 12
                && hasLowercase
                && hasUppercase
                && hasDigit
                && hasSpecial) {
            return "Strong";
        }

        return "Moderate";
    }
}
