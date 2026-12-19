# Lab 8 - React Quiz with Scoring Controller

Software Engineering (Prof. Bradford) - builds on https://github.com/wonder-phil/2024_simple_quiz

## What I did

**1. Refactored scoring into a controller folder (`src/controller/`).**
Originally the score was kept in the `Quiz` component's own state and copied into a
global model object on "Done". Now it follows a clean model / controller / view split:

| Layer | File | Responsibility |
|---|---|---|
| Model | `src/model/MyState.js`, `basic_questions.json` | Stores the answer picked for each question (by question id) |
| Controller | `src/controller/QuizController.js` | Scoring rules: select answer, score, percentage, grade, feedback message, review rows, completion check, reset |
| View | `src/pages/*`, `src/components/*` | Render what the controller returns; no scoring logic |

Bugs fixed along the way:
- Clicking several answers on one question used to add to the score every time. Answers are now stored per question (overwrite, not add), and an answered question is locked in the UI.
- `MyState.zeroScore()` called an undefined `setScore()` and crashed; it now works.
- Blocking `alert()` pop-ups replaced by inline "Correct!" / "Not quite" feedback.
- Typo "neigher" fixed; two more questions added (5 total).

**2. Added new pages** (React Router): Home (`/`), Quiz (`/quiz`), and the new **Results** page (`/results`) with score ring, percentage, grade, message, a per-question review, and a Retake button. A nav bar links all pages. Styled with a dark-navy gradient theme, cards, progress bar, and animations - responsive down to phone width.

**3. Testing** (all in the repo):
- **Unit tests (model):** `src/model/MyState.test.js`, `src/model/basic_questions.test.js` (question data integrity)
- **Unit tests (controller):** `src/controller/QuizController.test.js` (scoring, grade boundaries, errors, reset, no score inflation)
- **Functional tests (whole app in the DOM, React Testing Library):** `src/App.test.js` - home -> quiz -> results flows, feedback, locking, progress bar, Done disabled until complete, Retake, navigation, 404
- **Functional tests (real browser, Selenium):** `test/quiz.spec.js`

59 Jest tests pass (`npm run test:ci`).

## Architecture

```mermaid
flowchart TD
  Browser[Browser] --> Index[index.js<br/>BrowserRouter]
  Index --> App[App.js<br/>routes + layout]
  App -->|/| Home[Home page]
  App -->|/quiz| QuizPage[QuizPage]
  App -->|/results| ResultsPage[ResultsPage]
  QuizPage --> QuestionCard[QuestionCard]
  QuizPage --> ProgressBar[ProgressBar]
  QuizPage -->|selectAnswer, isComplete| Controller[quizController<br/>QuizController.js]
  ResultsPage -->|getResults, getGrade, reset| Controller
  Controller -->|recordAnswer, getAnswer| Model[MyState.js<br/>answers by question id]
  Controller -->|reads questions| Data[(basic_questions.json)]
```

### Architecture discussion
- **Model:** `MyState` stores which answer was picked for each question id, and `basic_questions.json` holds the question data. It has no scoring policy.
- **Controller:** `QuizController` owns the scoring rules (select answer, score, percentage, grade, feedback message, review rows, completion check, reset). One shared instance is exported as the app's single source of truth.
- **View:** the pages and components render what the controller returns and contain no scoring logic.
- **Routing:** `App.js` maps `/`, `/quiz`, and `/results` to pages using React Router, with a catch-all 404 page.

### Design patterns and principles
- **Model–View–Controller (MVC):** the same split as the Spring Boot quiz in Lab 7, applied to a React single-page app.
- **Separation of concerns:** keeping logic out of components makes the scoring rules unit-testable without rendering anything.
- **Single source of truth (shared controller instance):** every page reads from and writes to the same controller, so the Quiz and Results pages never disagree.
- **Component composition:** small reusable components (`QuestionCard`, `ProgressBar`, `NavBar`) are assembled by the page components.

## How to run

```bash
npm install            # use the code as shipped; node_modules is not included
npm start              # http://localhost:3000
```

### Run the tests
```bash
npm run test:ci        # unit + functional (Jest / React Testing Library)
npm test               # same, in watch mode

# Selenium end-to-end (needs Chrome installed):
npm start              # terminal 1
npm run stests         # terminal 2
```
`stests` uses the `chromedriver` package already listed in `package.json`.
Set `QUIZ_URL` if the app is not on `http://localhost:3000`.

## Project layout
```
src/
  model/        MyState.js, basic_questions.json  (+ unit tests)
  controller/   QuizController.js                 (+ unit tests)
  pages/        Home.js, QuizPage.js, ResultsPage.js
  components/   NavBar, QuestionCard, ProgressBar, ScrollToTop
  App.js  App.css  App.test.js  index.js
test/           quiz.spec.js   (Selenium)
```
