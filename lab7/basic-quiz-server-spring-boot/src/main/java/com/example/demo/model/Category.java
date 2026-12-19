package com.example.demo.model;

/** Topics a question can belong to. */
public enum Category {
    SPACE("Solar system"),
    JAVA("Java language"),
    SPRING("Spring Boot and Thymeleaf");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Converts a form value to a Category.
     * Null, blank, "ALL" or an unknown value all mean "every topic" and return null.
     */
    public static Category fromParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        for (Category c : values()) {
            if (c.name().equalsIgnoreCase(value.trim())) {
                return c;
            }
        }
        return null;
    }
}
