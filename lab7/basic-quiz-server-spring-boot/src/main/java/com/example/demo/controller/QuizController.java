package com.example.demo.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Category;
import com.example.demo.model.Leaderboard;
import com.example.demo.model.Question;
import com.example.demo.model.QuestionBank;
import com.example.demo.model.Quiz;

import jakarta.servlet.http.HttpSession;

/**
 * Web layer for the quiz. Each player's {@link Quiz} lives in their HTTP session.
 * Every POST redirects to a GET so refreshing the page never re-submits an answer.
 */
@Controller
public class QuizController {

    /** Name of the session attribute that holds the player's quiz. */
    public static final String QUIZ = "quiz";

    private final QuestionBank bank;
    private final Leaderboard leaderboard;
    private final Random random = new Random();

    public QuizController(QuestionBank bank, Leaderboard leaderboard) {
        this.bank = bank;
        this.leaderboard = leaderboard;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Category c : Category.values()) {
            counts.put(c.name(), bank.countByCategory(c));
        }
        Quiz quiz = currentQuiz(session);
        model.addAttribute("categories", Category.values());
        model.addAttribute("counts", counts);
        model.addAttribute("totalQuestions", bank.size());
        model.addAttribute("inProgress", quiz != null && !quiz.isFinished());
        model.addAttribute("quiz", quiz);
        return "home";
    }

    /** Old URLs from the original project still work. */
    @GetMapping({"/get_question", "/get-question"})
    public String legacyQuestionUrl() {
        return "redirect:/quiz";
    }

    @PostMapping("/quiz/start")
    public String start(@RequestParam(defaultValue = "") String name,
                        @RequestParam(required = false) String category,
                        @RequestParam(defaultValue = "10") int count,
                        HttpSession session) {
        Category chosen = Category.fromParam(category);
        int available = bank.countByCategory(chosen);
        int howMany = Math.max(1, Math.min(count, available));
        List<Question> picked = bank.pick(chosen, howMany, random);
        session.setAttribute(QUIZ, new Quiz(name, chosen, picked));
        return "redirect:/quiz";
    }

    @GetMapping("/quiz")
    public String question(Model model, HttpSession session) {
        Quiz quiz = currentQuiz(session);
        if (quiz == null) {
            return "redirect:/";
        }
        if (quiz.isFinished()) {
            return "redirect:/results";
        }
        model.addAttribute("quiz", quiz);
        return "question";
    }

    @PostMapping("/quiz/answer")
    public String answer(@RequestParam(required = false) Boolean answer,
                         HttpSession session,
                         RedirectAttributes redirect) {
        Quiz quiz = currentQuiz(session);
        if (quiz == null) {
            return "redirect:/";
        }
        if (quiz.isFinished()) {
            return "redirect:/results";
        }
        if (answer == null) {
            redirect.addFlashAttribute("error", "Choose True or False before you submit.");
            return "redirect:/quiz";
        }
        if (!quiz.isAwaitingNext()) {
            quiz.submitAnswer(answer);
        }
        return "redirect:/quiz";
    }

    @PostMapping("/quiz/next")
    public String next(HttpSession session) {
        Quiz quiz = currentQuiz(session);
        if (quiz == null) {
            return "redirect:/";
        }
        if (quiz.isAwaitingNext()) {
            quiz.next();
        }
        return quiz.isFinished() ? "redirect:/results" : "redirect:/quiz";
    }

    @GetMapping("/results")
    public String results(Model model, HttpSession session) {
        Quiz quiz = currentQuiz(session);
        if (quiz == null) {
            return "redirect:/";
        }
        if (!quiz.isFinished()) {
            return "redirect:/quiz";
        }
        if (!quiz.isPractice() && !quiz.isResultSaved()) {
            leaderboard.add(quiz.getPlayerName(), quiz.getScore(), quiz.getTotal(), quiz.getCategoryLabel());
            quiz.markResultSaved();
        }
        model.addAttribute("quiz", quiz);
        model.addAttribute("missedCount", quiz.getMissedQuestions().size());
        return "results";
    }

    /** Starts a practice round made only of the questions the player got wrong. */
    @PostMapping("/quiz/retry-missed")
    public String retryMissed(HttpSession session) {
        Quiz quiz = currentQuiz(session);
        if (quiz == null) {
            return "redirect:/";
        }
        List<Question> missed = new ArrayList<>(quiz.getMissedQuestions());
        if (!quiz.isFinished() || missed.isEmpty()) {
            return "redirect:/results";
        }
        Collections.shuffle(missed, random);
        session.setAttribute(QUIZ, new Quiz(quiz.getPlayerName(), quiz.getCategory(), missed, true));
        return "redirect:/quiz";
    }

    @PostMapping("/quiz/restart")
    public String restart(HttpSession session) {
        session.removeAttribute(QUIZ);
        return "redirect:/";
    }

    @GetMapping("/leaderboard")
    public String leaderboard(Model model) {
        model.addAttribute("entries", leaderboard.top(10));
        return "leaderboard";
    }

    private Quiz currentQuiz(HttpSession session) {
        Object value = session.getAttribute(QUIZ);
        return value instanceof Quiz q ? q : null;
    }
}
