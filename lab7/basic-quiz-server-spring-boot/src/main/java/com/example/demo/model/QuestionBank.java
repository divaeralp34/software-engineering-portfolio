package com.example.demo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Holds every available question and picks random sets of them for a quiz. */
public class QuestionBank {
    private final List<Question> questions;

    /** A bank with the built-in questions. */
    public QuestionBank() {
        this(defaultQuestions());
    }

    public QuestionBank(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("A question bank needs at least one question");
        }
        this.questions = Collections.unmodifiableList(new ArrayList<>(questions));
    }

    public int size() {
        return questions.size();
    }

    public List<Question> getAll() {
        return questions;
    }

    /** Questions for one topic. A null category means every topic. */
    public List<Question> getByCategory(Category category) {
        if (category == null) {
            return questions;
        }
        List<Question> result = new ArrayList<>();
        for (Question q : questions) {
            if (q.getCategory() == category) {
                result.add(q);
            }
        }
        return result;
    }

    public int countByCategory(Category category) {
        return getByCategory(category).size();
    }

    public Optional<Question> findById(int id) {
        return questions.stream().filter(q -> q.getId() == id).findFirst();
    }

    /**
     * Picks up to {@code count} different questions from a topic, in random order.
     * If the topic has fewer questions than requested, all of them are returned.
     */
    public List<Question> pick(Category category, int count, Random random) {
        if (count < 1) {
            throw new IllegalArgumentException("count must be at least 1");
        }
        List<Question> pool = new ArrayList<>(getByCategory(category));
        if (pool.isEmpty()) {
            throw new IllegalArgumentException("No questions for category " + category);
        }
        Collections.shuffle(pool, random);
        return new ArrayList<>(pool.subList(0, Math.min(count, pool.size())));
    }

    private static List<Question> defaultQuestions() {
        List<Question> list = new ArrayList<>();
        int id = 1;

        // Solar system (the original five questions, with typos fixed, plus more)
        list.add(new Question(id++, "Earth is the third planet from the Sun.", true,
                "Mercury and Venus orbit closer to the Sun, so Earth is third.", Category.SPACE));
        list.add(new Question(id++, "Earth and Mars have the same atmosphere.", false,
                "Earth's air is mostly nitrogen and oxygen. Mars has a thin atmosphere that is mostly carbon dioxide.", Category.SPACE));
        list.add(new Question(id++, "Saturn is the largest planet in the solar system.", false,
                "Jupiter is larger. Saturn is second.", Category.SPACE));
        list.add(new Question(id++, "Jupiter is the largest planet in the solar system.", true,
                "Jupiter is more than twice as massive as all the other planets combined.", Category.SPACE));
        list.add(new Question(id++, "No planets are retrograde in our solar system.", false,
                "Venus and Uranus spin in the opposite direction to most planets, and every outer planet "
                        + "appears to move backwards in the sky now and then (apparent retrograde motion).", Category.SPACE));
        list.add(new Question(id++, "Venus is the hottest planet in the solar system.", true,
                "Its thick carbon dioxide atmosphere traps heat, making it hotter than Mercury even though Mercury is closer to the Sun.", Category.SPACE));
        list.add(new Question(id++, "A day on Venus is longer than a year on Venus.", true,
                "Venus takes about 243 Earth days to rotate once but only about 225 to orbit the Sun.", Category.SPACE));
        list.add(new Question(id++, "Sunlight takes about eight minutes to reach Earth.", true,
                "The Sun is roughly 150 million km away and light covers that in a little over 8 minutes.", Category.SPACE));

        // Java
        list.add(new Question(id++, "Java is a statically typed language.", true,
                "Types are checked at compile time, so assigning a String to an int variable will not compile.", Category.JAVA));
        list.add(new Question(id++, "In Java, == always compares the contents of two Strings.", false,
                "== compares references. Use equals() to compare the characters.", Category.JAVA));
        list.add(new Question(id++, "A Java interface can contain default methods.", true,
                "Default methods were added in Java 8 so interfaces can grow without breaking implementers.", Category.JAVA));
        list.add(new Question(id++, "int is an object type in Java.", false,
                "int is a primitive. Integer is the object wrapper.", Category.JAVA));
        list.add(new Question(id++, "Java arrays are indexed starting at zero.", true,
                "The first element is at index 0 and the last is at length - 1.", Category.JAVA));
        list.add(new Question(id++, "Java Strings are immutable.", true,
                "Methods like toUpperCase() return a new String and never change the original.", Category.JAVA));
        list.add(new Question(id++, "A class declared final can be extended.", false,
                "final on a class prevents subclassing. String is an example.", Category.JAVA));
        list.add(new Question(id++, "ArrayList is thread-safe.", false,
                "ArrayList is not synchronized. Use Collections.synchronizedList or CopyOnWriteArrayList when threads share a list.", Category.JAVA));

        // Spring Boot and Thymeleaf
        list.add(new Question(id++, "@SpringBootApplication combines @Configuration, @EnableAutoConfiguration and @ComponentScan.", true,
                "It is a convenience annotation that turns on all three at once.", Category.SPRING));
        list.add(new Question(id++, "Thymeleaf templates live in src/main/resources/templates by default.", true,
                "Spring Boot looks there for view names returned by controllers.", Category.SPRING));
        list.add(new Question(id++, "A Spring Boot web app needs a separately installed Tomcat server to run.", false,
                "Spring Boot embeds Tomcat, so the app starts with java -jar or mvn spring-boot:run.", Category.SPRING));
        list.add(new Question(id++, "A @RestController method that returns \"home\" renders home.html with Thymeleaf.", false,
                "@RestController writes the return value straight into the response body. Use @Controller to resolve a view name.", Category.SPRING));
        list.add(new Question(id++, "A Spring Boot web application listens on port 8080 by default.", true,
                "Change it with server.port in application.properties.", Category.SPRING));
        list.add(new Question(id++, "th:text escapes HTML characters by default.", true,
                "That protects against script injection. th:utext leaves the markup unescaped.", Category.SPRING));
        list.add(new Question(id++, "@GetMapping handles HTTP POST requests.", false,
                "@GetMapping handles GET. Use @PostMapping for POST.", Category.SPRING));

        return list;
    }
}
