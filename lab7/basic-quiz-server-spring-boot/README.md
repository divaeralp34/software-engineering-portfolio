# Lab 7 — True/False Quiz Website

## What it does
A server-rendered True/False quiz website. Players choose a category and question count, answer questions, see results, retry missed questions in a practice round, restart, and view a leaderboard. Each active quiz is stored in the player's HTTP session. The leaderboard and question bank are in-memory application objects and reset when the server restarts.

## Technology actually configured in this project
- Java 17 (`pom.xml` sets `java.version` to `17`)
- Spring Boot 3.3.5
- Spring Web / Spring MVC
- Thymeleaf
- Maven Wrapper
- Spring Boot Test (JUnit 5 / Spring test support)

The course preparation slide mentions Java 23 and Spring Boot 3.4.x, but the uploaded project is configured for Java 17 and Spring Boot 3.3.5. This README records the checked-in configuration; confirm with the instructor whether the project must be upgraded to match the preparation slide before submission.

## Architecture — MVC

```mermaid
flowchart TD
  Browser[Browser / Thymeleaf HTML] -->|GET and POST| Controller[QuizController]
  Controller -->|reads and updates| Session[(HTTP session: current Quiz)]
  Controller --> QuestionBank[QuestionBank model]
  Controller --> Quiz[Quiz model]
  Controller --> Leaderboard[Leaderboard model]
  Controller -->|model attributes and view name| Templates[Thymeleaf templates]
  Templates -->|HTML response| Browser
  Config[AppConfig] -->|creates shared beans| QuestionBank
  Config -->|creates shared beans| Leaderboard
```

### Architecture discussion
- **Model:** `Quiz`, `Question`, `QuestionBank`, `Category`, `Leaderboard`, and related classes hold quiz data and behavior.
- **View:** Thymeleaf templates in `src/main/resources/templates/` render the home, question, results, and leaderboard pages.
- **Controller:** `QuizController` maps HTTP requests to application actions, places data in the view model, and selects templates or redirects.
- **Configuration / dependency injection:** `AppConfig` exposes the shared question bank and leaderboard as Spring beans; Spring injects them into the controller.
- **State:** the current player's quiz is stored in `HttpSession`; the shared question bank and leaderboard are in memory.

## Design patterns and principles
- **Model–View–Controller (MVC):** separates request handling, domain state/logic, and HTML presentation.
- **Dependency Injection:** `QuizController` receives `QuestionBank` and `Leaderboard` through its constructor rather than constructing them itself.
- **Singleton-scoped Spring beans:** the configured question bank and leaderboard are shared application beans by default. Player-specific quiz state remains session-scoped through the HTTP session.
- **Post/Redirect/Get:** POST actions redirect to GET routes so refreshing a result page does not resubmit the form.

## Requirements
- JDK 17
- Internet access on the first build so Maven can download dependencies

## Run the website
Windows PowerShell:
```powershell
.\mvnw.cmd spring-boot:run
```
macOS/Linux:
```bash
chmod +x mvnw
./mvnw spring-boot:run
```
Open `http://localhost:8080`.

## Run tests
Windows PowerShell:
```powershell
.\mvnw.cmd test
```
macOS/Linux:
```bash
./mvnw test
```

The test suite includes model unit tests and functional tests for quiz playthrough and controller HTTP behavior.

## Project structure
- `src/main/java/.../controller/` — Spring MVC controller
- `src/main/java/.../model/` — quiz, question bank, category, and leaderboard domain classes
- `src/main/java/.../config/` — Spring bean configuration
- `src/main/resources/templates/` — Thymeleaf views
- `src/main/resources/static/` — CSS and JavaScript assets
- `src/test/java/` — unit and functional tests
- `pom.xml` — dependencies and Java/Spring configuration
