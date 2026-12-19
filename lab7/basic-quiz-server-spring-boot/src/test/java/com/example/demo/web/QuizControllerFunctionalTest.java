package com.example.demo.web;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.controller.QuizController;
import com.example.demo.model.Category;
import com.example.demo.model.Leaderboard;
import com.example.demo.model.QuestionBank;
import com.example.demo.model.Quiz;

/**
 * Functional tests: drive the whole app (controller, model and Thymeleaf templates)
 * through HTTP-style requests, the way a browser would.
 */
@SpringBootTest
@AutoConfigureMockMvc
class QuizControllerFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Leaderboard leaderboard;

    @Autowired
    private QuestionBank bank;

    @BeforeEach
    void emptyLeaderboard() {
        leaderboard.clear();
    }

    // ---- helpers ----

    private MockHttpSession startQuiz(String name, String category, int count) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/quiz/start").session(session)
                        .param("name", name)
                        .param("category", category)
                        .param("count", String.valueOf(count)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/quiz"));
        return session;
    }

    private Quiz quizOf(MockHttpSession session) {
        return (Quiz) session.getAttribute(QuizController.QUIZ);
    }

    private void submit(MockHttpSession session, boolean value) throws Exception {
        mockMvc.perform(post("/quiz/answer").session(session).param("answer", String.valueOf(value)))
                .andExpect(redirectedUrl("/quiz"));
    }

    /** Answers every remaining question, all right or all wrong, until the quiz is finished. */
    private void playToTheEnd(MockHttpSession session, boolean wantCorrect) throws Exception {
        while (!quizOf(session).isFinished()) {
            boolean right = quizOf(session).getCurrentQuestion().isAnswer();
            submit(session, wantCorrect ? right : !right);
            mockMvc.perform(post("/quiz/next").session(session));
        }
    }

    // ---- pages that need no quiz ----

    @Test
    void homePageShowsTheStartForm() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(containsString("Start a quiz")))
                .andExpect(content().string(containsString("Solar system")));
    }

    @Test
    void leaderboardIsEmptyAtFirst() throws Exception {
        mockMvc.perform(get("/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("leaderboard"))
                .andExpect(content().string(containsString("No scores yet")));
    }

    @Test
    void quizAndResultsPagesRedirectHomeWithoutAQuiz() throws Exception {
        mockMvc.perform(get("/quiz")).andExpect(redirectedUrl("/"));
        mockMvc.perform(get("/results")).andExpect(redirectedUrl("/"));
        mockMvc.perform(post("/quiz/next")).andExpect(redirectedUrl("/"));
    }

    @Test
    void oldQuestionUrlsStillWork() throws Exception {
        mockMvc.perform(get("/get_question")).andExpect(redirectedUrl("/quiz"));
        mockMvc.perform(get("/get-question")).andExpect(redirectedUrl("/quiz"));
    }

    // ---- starting ----

    @Test
    void startingAQuizShowsTheFirstQuestion() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        Quiz quiz = quizOf(session);
        assertEquals(3, quiz.getTotal());
        assertEquals(Category.JAVA, quiz.getCategory());

        mockMvc.perform(get("/quiz").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("question"))
                .andExpect(content().string(containsString(quiz.getCurrentQuestion().getText())))
                .andExpect(content().string(containsString("Question")))
                .andExpect(content().string(containsString("answer-true")))
                .andExpect(content().string(containsString("answer-false")));
    }

    @Test
    void questionCountIsLimitedToWhatTheTopicHas() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 999);
        assertEquals(bank.countByCategory(Category.JAVA), quizOf(session).getTotal());
    }

    @Test
    void unknownTopicMeansAllTopics() throws Exception {
        MockHttpSession session = startQuiz("Ada", "nonsense", 5);
        assertNull(quizOf(session).getCategory());
        assertEquals(5, quizOf(session).getTotal());
    }

    @Test
    void homePageOffersToContinueAQuizInProgress() throws Exception {
        MockHttpSession session = startQuiz("Ada", "SPACE", 4);
        mockMvc.perform(get("/").session(session))
                .andExpect(content().string(containsString("Continue quiz")));
    }

    // ---- answering ----

    @Test
    void rightAnswerShowsCorrectFeedback() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        submit(session, quizOf(session).getCurrentQuestion().isAnswer());

        assertEquals(1, quizOf(session).getScore());
        mockMvc.perform(get("/quiz").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Correct")))
                .andExpect(content().string(containsString("Next question")));
    }

    @Test
    void wrongAnswerShowsTheRightOneAndTheExplanation() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        String explanation = quizOf(session).getCurrentQuestion().getExplanation();
        submit(session, !quizOf(session).getCurrentQuestion().isAnswer());

        assertEquals(0, quizOf(session).getScore());
        mockMvc.perform(get("/quiz").session(session))
                .andExpect(content().string(containsString("Not quite")))
                .andExpect(content().string(containsString("The answer is")));
        assertFalse(explanation.isBlank());
    }

    @Test
    void submittingWithoutChoosingShowsAnError() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        mockMvc.perform(post("/quiz/answer").session(session))
                .andExpect(redirectedUrl("/quiz"))
                .andExpect(flash().attributeExists("error"));
        assertEquals(0, quizOf(session).getAnsweredCount());
    }

    @Test
    void submittingTwiceCountsOnlyOnce() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        boolean right = quizOf(session).getCurrentQuestion().isAnswer();
        submit(session, right);
        submit(session, right);   // like a double click or a refresh
        assertEquals(1, quizOf(session).getAnsweredCount());
        assertEquals(1, quizOf(session).getScore());
    }

    @Test
    void nextBeforeAnsweringStaysOnTheSameQuestion() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        mockMvc.perform(post("/quiz/next").session(session)).andExpect(redirectedUrl("/quiz"));
        assertEquals(1, quizOf(session).getCurrentNumber());
    }

    @Test
    void resultsPageRedirectsBackWhileTheQuizIsUnfinished() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        mockMvc.perform(get("/results").session(session)).andExpect(redirectedUrl("/quiz"));
    }

    // ---- finishing ----

    @Test
    void finishingAQuizShowsResultsAndFillsTheLeaderboard() throws Exception {
        MockHttpSession session = startQuiz("Ada Tester", "JAVA", 3);
        playToTheEnd(session, true);

        mockMvc.perform(get("/quiz").session(session)).andExpect(redirectedUrl("/results"));
        mockMvc.perform(get("/results").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("results"))
                .andExpect(content().string(containsString("3 / 3")))
                .andExpect(content().string(containsString("Perfect score")));

        // Reloading the results page must not add a second entry.
        mockMvc.perform(get("/results").session(session)).andExpect(status().isOk());
        assertEquals(1, leaderboard.size());

        mockMvc.perform(get("/leaderboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ada Tester")))
                .andExpect(content().string(containsString("3 / 3")));
    }

    @Test
    void resultsReviewListsEveryQuestion() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        playToTheEnd(session, false);
        String firstQuestion = quizOf(session).getRecords().get(0).getQuestion().getText();

        mockMvc.perform(get("/results").session(session))
                .andExpect(content().string(containsString("0 / 3")))
                .andExpect(content().string(containsString(firstQuestion)))
                .andExpect(content().string(containsString("Replay the 3 questions I missed")));
    }

    // ---- retry and restart ----

    @Test
    void retryMissedStartsAPracticeRoundThatSkipsTheLeaderboard() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        playToTheEnd(session, false);
        mockMvc.perform(get("/results").session(session)).andExpect(status().isOk());
        assertEquals(1, leaderboard.size());

        mockMvc.perform(post("/quiz/retry-missed").session(session)).andExpect(redirectedUrl("/quiz"));
        Quiz practice = quizOf(session);
        assertTrue(practice.isPractice());
        assertEquals(3, practice.getTotal());

        playToTheEnd(session, true);
        mockMvc.perform(get("/results").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("3 / 3")))
                .andExpect(content().string(containsString("Practice round")));
        assertEquals(1, leaderboard.size(), "practice rounds are not added");
    }

    @Test
    void retryMissedDoesNothingWhenNothingWasMissed() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        playToTheEnd(session, true);
        mockMvc.perform(post("/quiz/retry-missed").session(session)).andExpect(redirectedUrl("/results"));
        assertFalse(quizOf(session).isPractice());
    }

    @Test
    void restartClearsTheQuiz() throws Exception {
        MockHttpSession session = startQuiz("Ada", "JAVA", 3);
        mockMvc.perform(post("/quiz/restart").session(session)).andExpect(redirectedUrl("/"));
        assertNull(session.getAttribute(QuizController.QUIZ));
    }

    @Test
    void twoPlayersHaveSeparateQuizzes() throws Exception {
        MockHttpSession ada = startQuiz("Ada", "JAVA", 3);
        MockHttpSession bob = startQuiz("Bob", "SPACE", 4);
        submit(ada, quizOf(ada).getCurrentQuestion().isAnswer());

        assertEquals(1, quizOf(ada).getAnsweredCount());
        assertEquals(0, quizOf(bob).getAnsweredCount());
        assertEquals(4, quizOf(bob).getTotal());
    }
}
