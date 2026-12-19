# Lab 6 — REST Endpoints (Email and Password Validation)

## What it does
A Spring Boot REST service with four endpoints: a health-check root, an echo endpoint, a basic email-address format checker, and a password-quality classifier (Weak / Moderate / Strong). The validation rules live in a separate service class so they can be unit-tested without starting a web server.

## Technology actually configured in this project
- Java 17 (`pom.xml` sets `java.version` to `17`)
- Spring Boot 3.5.6 (`spring-boot-starter-web`)
- Maven
- JUnit 5 and Spring Boot Test (`MockMvc`)

The course preparation slide mentions Java 23 and Spring Boot 3.4.x. This README records the checked-in configuration; confirm with the instructor whether Lab 6 must be moved to those versions.

## Architecture

```mermaid
flowchart TD
  Client[HTTP client: curl / browser] -->|GET / and POST + query params| Controller[MyRestController<br/>@RestController]
  Controller -->|isEmailValid / getPasswordQuality| Service[ValidationService<br/>@Service]
  Service -->|regex + length rules| Rules[(Validation rules)]
  Service -->|result| Controller
  Controller -->|plain-text body + HTTP status| Client
  App[DemoApplication<br/>@SpringBootApplication] -.->|component scan and wiring| Controller
  App -.->|component scan and wiring| Service
```

### Architecture discussion
- **Controller layer (`MyRestController`):** maps URLs to Java methods, reads `@RequestParam` values, sets HTTP status codes (`200 OK` for GET, `201 Created` for POST), and returns plain-text responses. It contains no validation logic.
- **Service layer (`ValidationService`):** holds the business rules — the email regular expression and the password-quality thresholds. It has no dependency on HTTP or Spring MVC.
- **Application bootstrap (`DemoApplication`):** starts embedded Tomcat and component-scans the controller and service.
- **State:** none. Every request is independent and nothing is stored.

## Design patterns and principles
- **Layered architecture / separation of concerns:** web handling (controller) is separated from business rules (service).
- **REST-style endpoint design:** resources are addressed by URL, HTTP verbs and status codes carry meaning, and the POST endpoints declare `consumes = "application/json"` as in the lab handout.
- **Dependency Injection:** `MyRestController` receives `ValidationService` through its constructor; Spring supplies the instance, and tests can substitute or import it directly.
- **Stateless service:** with no session or stored data, the endpoints are simple to test and scale.

## Requirements
- JDK 17 or later
- Maven 3.6 or later
- Internet access on the first build so Maven can download dependencies

## Run
```bash
mvn spring-boot:run
```
The server starts at `http://localhost:8080`.

## Test
```bash
mvn test
```
- **Unit tests** (`ValidationServiceTest`): valid and invalid emails, and the Weak / Moderate / Strong password categories.
- **HTTP endpoint tests** (`MyRestControllerTest`, using `MockMvc`): status codes and response bodies for each endpoint, with no running server needed.

## REST endpoints

| Method | Endpoint | Input | Response |
|---|---|---|---|
| GET | `/` | None | `200 OK`; `Good day!` |
| POST | `/say-hi-back?data=...` | `data` query parameter (optional) | `201 Created`; `Echo: ...` |
| POST | `/email-address-valid?email=...` | `email` query parameter | `201 Created`; valid/invalid message |
| POST | `/password-quality?password=...` | `password` query parameter | `201 Created`; Weak, Moderate, or Strong |

The POST endpoints require `Content-Type: application/json` (per the lab handout) but take their values from URL query parameters. See [`ENDPOINT_REPORT.md`](ENDPOINT_REPORT.md) for details.

### Try it with curl (PowerShell: use `curl.exe`)
```powershell
curl.exe http://localhost:8080/
curl.exe -X POST -H "Content-Type: application/json" "http://localhost:8080/say-hi-back?data=Hi_there"
curl.exe -X POST -H "Content-Type: application/json" "http://localhost:8080/email-address-valid?email=alan%40ias.edu"
curl.exe -X POST -H "Content-Type: application/json" "http://localhost:8080/password-quality?password=Example%4012345"
```
URL-encode special characters (`@` is `%40`).

## Rules
**Password quality** (the handout gives no thresholds, so these are this project's rules):
- **Weak:** fewer than 8 characters.
- **Moderate:** 8+ characters that do not meet every Strong requirement.
- **Strong:** 12+ characters with lowercase, uppercase, a digit, and a special character.

**Email:** a basic format check by regular expression. It does not verify that the mailbox exists.

## Project structure
- `src/main/java/com/example/demo/DemoApplication.java` — application entry point
- `src/main/java/com/example/demo/controller/` — REST controller
- `src/main/java/com/example/demo/service/` — validation logic
- `src/main/resources/application.properties` — server port
- `src/test/java/` — unit and HTTP endpoint tests
- `pom.xml` — dependencies and Java/Spring configuration
- `ENDPOINT_REPORT.md`, `DESCRIPTION.md` — endpoint reference and original lab description
