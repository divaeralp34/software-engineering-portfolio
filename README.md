# Software Engineering Project Portfolio

A collection of course projects demonstrating object-oriented design, automated testing, HTTP services, event-notification concepts, Spring Boot REST endpoints, a Spring Boot web application, and a React single-page application. Each project folder contains its own build/run/test instructions, architecture diagram, design discussion, and `.gitignore`.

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
| [Lab 8 — React Quiz](lab8/) | React single-page quiz with a scoring controller, results page, and unit, functional, and Selenium tests. | JavaScript, React 18, React Router, Jest, React Testing Library, Selenium |

## Build and test

Run each command from the relevant project folder.

- Labs 1–3: `mvn test` (requires a JDK and Maven).
- Labs 4–5: `python -m pip install -r requirements.txt` followed by `python -m unittest -v`.
- Lab 6: `mvn test` (JDK 17+ and Maven; run with `mvn spring-boot:run`).
- Lab 7: `./mvnw test` on macOS/Linux, or `mvnw.cmd test` on Windows.
- Lab 8: `npm install` then `npm run test:ci` (requires Node.js; run with `npm start`).

See each project's README for run instructions and endpoint examples.

## Architecture and design overview

The projects progress from small object-oriented Java models to web APIs and a server-rendered web application. Labs 1–3 use interface-based polymorphism and a simple factory; Labs 4–5 use Flask route handlers to expose HTTP operations; Lab 6 separates a Spring REST controller from a validation service layer; Lab 7 follows MVC, with Spring MVC controllers, model/domain classes, and Thymeleaf templates; Lab 8 applies the same model/view/controller split in a React single-page app.
