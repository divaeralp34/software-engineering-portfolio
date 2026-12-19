# Software Engineering Project Portfolio

A collection of course projects demonstrating object-oriented design, automated testing, HTTP services, event-notification concepts, Spring Boot REST endpoints, and a Spring Boot web application. Each project folder contains its own build/run/test instructions, architecture diagram, design discussion, and `.gitignore`.

## Project index

| Project | Summary | Main technologies |
|---|---|---|
| [Lab 1 — Hybrid Vehicle](lab1/) | Models gasoline/electric capabilities with Java interfaces and calculates MPG/MPGe. | Java, JUnit 4, Maven |
| [Lab 2 — Connecticut Pizza Factory](lab2/) | Creates pizza variants through a centralized factory and processes orders. | Java, Factory pattern, JUnit 4, Maven |
| [Lab 3 — Maven Pizza Factory](lab3/) | Repackages the pizza factory as a Maven-managed project with automated tests. | Java, Maven, JUnit 4 |
| [Lab 4 — Prime Factors HTTP Service](lab4/) | Flask endpoints, including a JSON API that returns prime factors. | Python, Flask, unittest |
| [Lab 5 — Publish/Subscribe Service](lab5/) | REST endpoints to manage subscribers and print update notifications. | Python, Flask, unittest |
| [Lab 6 — REST Endpoints](lab6/) | Spring Boot REST service that checks email-address format and classifies password quality (Weak/Moderate/Strong). | Java 17, Spring Boot 3.5.6, Maven, JUnit 5, MockMvc |
| [Lab 7 — True/False Quiz](lab7/basic-quiz-server-spring-boot/) | Browser-based quiz with categories, per-session playthroughs, results, retry, and leaderboard. | Java 17, Spring Boot 3.3.5, Thymeleaf, Maven, JUnit 5 |

## Build and test

Run each command from the relevant project folder.

- Labs 1–3: `mvn test` (requires a JDK and Maven).
- Labs 4–5: `python -m pip install -r requirements.txt` followed by `python -m unittest -v`.
- Lab 6: `mvn test` (JDK 17+ and Maven; run with `mvn spring-boot:run`).
- Lab 7: `./mvnw test` on macOS/Linux, or `mvnw.cmd test` on Windows.

See each project's README for run instructions and endpoint examples.

## Architecture and design overview

The projects progress from small object-oriented Java models to web APIs and a server-rendered web application. Labs 1–3 use interface-based polymorphism and a simple factory; Labs 4–5 use Flask route handlers to expose HTTP operations; Lab 6 separates a Spring REST controller from a validation service layer; Lab 7 follows MVC, with Spring MVC controllers, model/domain classes, and Thymeleaf templates.

## Video overview

The required video is not included because no final portfolio overview recording was provided in the uploads. Use [`VIDEO_SCRIPT.md`](VIDEO_SCRIPT.md) to record a single overview of no more than three minutes and place it at the portfolio root as `portfolio-overview.mp4` before submission.
