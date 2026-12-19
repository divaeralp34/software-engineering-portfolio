# Week 9: True or False quiz server (Spring Boot + Thymeleaf)

## What I did

I started from `week09/basic-quiz-server-spring-boot`. The original project showed questions one after another
but never told the player whether an answer was right (it only printed "Correct!" to the console), kept the
question list in `static` fields that grew every time a page was loaded, and still had leftover greeting-form
demo code. I rebuilt the model and the pages and kept everything on Spring Boot 3.3.5 with Thymeleaf.

### 1. Unit tests for the models
All tests are under `src/test/java/com/example/demo/model`:

| Test class | What it covers |
|---|---|
| `QuestionTest` | fields, trimming, answer checking, validation, equality |
| `CategoryAndPlayerNameTest` | form-value parsing, name cleaning |
| `QuestionBankTest` | built-in questions, filtering by topic, random picking, bad input |
| `QuizTest` | scoring, streaks, state rules (no double answers), finishing, percentages, verdicts, progress strip, missed questions |
| `LeaderboardTest` | ranking and tie-breaks, limits, bad input, copy safety |

**Functional tests**
* `model/QuizPlaythroughFunctionalTest`: whole games played through the model classes (perfect run, mixed run, replay of missed questions, leaderboard ranking).
* `web/QuizControllerFunctionalTest`: starts the real application and drives it with `MockMvc` like a browser would: start, answer, feedback, next, results, leaderboard, retry, restart, double-submit, missing answer, two players with separate sessions. This also renders every Thymeleaf template.
* `WebsiteApplicationTests`: the original "context loads" test.

### 2. Looks
A new stylesheet (`static/css/style.css`) and shared page header/footer (`templates/fragments/layout.html`).
The statement is set large on a card, True and False are two big buttons, and a strip of coloured segments along the top
shows how the run is going (green right, red wrong, blue current). Works on phones, has visible keyboard focus, and
respects reduced-motion settings.

### 3. Useful features
* Instant feedback after every answer: correct or not, the right answer, and a short explanation.
* 23 questions in three topics (solar system, Java, Spring Boot and Thymeleaf); pick a topic and how many questions.
* Questions come in random order, no repeats within a quiz.
* Score, current streak and longest streak.
* Results page with percentage, verdict and a review of every question.
* "Replay the questions I missed": a practice round made only of the wrong answers.
* In-memory leaderboard (top 10, ranked by percentage). Practice rounds are not counted.
* Keyboard shortcuts: `T` = True, `F` = False, `Enter` = next question.
* Each player has their own quiz in their HTTP session, and each POST redirects to a GET so refreshing the page can't answer twice.
* The old `/get_question` URL still works (redirects to `/quiz`).

### 4. Thymeleaf with Spring Boot
Templates: `home`, `question`, `results`, `leaderboard` and the `fragments/layout` fragments, all rendered by `QuizController`.

## Project layout
```
src/main/java/com/example/demo
  WebsiteApplication.java        entry point
  config/AppConfig.java          shared QuestionBank and Leaderboard beans
  controller/QuizController.java web layer
  model/                         Category, Question, QuestionBank, AnswerRecord,
                                 Quiz, Leaderboard, LeaderboardEntry, PlayerName
src/main/resources
  templates/                     Thymeleaf pages and fragments
  static/css, static/js          stylesheet and keyboard shortcuts
src/test/java/com/example/demo   unit and functional tests
```

Removed: `Greeting`, `MyString`, `Count`, `GetQuestion`, `CurrentQuestionTrueFalse`, `greeting.html`, `result.html` (demo leftovers, replaced by the classes above) and the unused Lombok dependency.

## How to run
Needs Java 17 or newer. Maven is not required; the project includes the Maven wrapper.

```bash
cd basic-quiz-server-spring-boot
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```
Then open http://localhost:8080

Run all tests:
```bash
./mvnw test
```
(If `./mvnw` says permission denied, run `chmod +x mvnw`, or use `mvn` if Maven is installed.)

## Video
`demo-video.mp4` in the root of this zip.
