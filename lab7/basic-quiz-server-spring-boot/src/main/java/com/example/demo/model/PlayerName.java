package com.example.demo.model;

/** Cleans up names typed into the form. */
public final class PlayerName {
    public static final int MAX_LENGTH = 20;
    public static final String DEFAULT = "Anonymous";

    private PlayerName() { }

    /** Trims the name, falls back to "Anonymous" if blank and cuts it to 20 characters. */
    public static String clean(String raw) {
        if (raw == null) {
            return DEFAULT;
        }
        String name = raw.trim().replaceAll("\\s+", " ");
        if (name.isEmpty()) {
            return DEFAULT;
        }
        return name.length() > MAX_LENGTH ? name.substring(0, MAX_LENGTH).trim() : name;
    }
}
