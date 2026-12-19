# Validation record

Labs 1–7 were run on the submitter's computer on 2026-12-19 and passed. Lab 8 was run on 2026-12-19 in a separate Node.js 22 environment.

**Environment:** Windows 11, Java 25 (Eclipse Adoptium), Apache Maven 3.10.0, Python 3.15.3, Flask 3.1.3.

| Project | Command | Tests run | Result |
|---|---|---|---|
| Lab 1 | `mvn test` | 4 | Passed (BUILD SUCCESS) |
| Lab 2 | `mvn test` | 6 | Passed (BUILD SUCCESS) |
| Lab 3 | `mvn test` | 9 | Passed (BUILD SUCCESS) |
| Lab 4 | `python -m unittest -v` | 5 | Passed (OK) |
| Lab 5 | `python -m unittest -v` | 6 | Passed (OK) |
| Lab 6 | `mvn test` | 14 (8 unit, 6 HTTP endpoint) | Passed (BUILD SUCCESS) |
| Lab 7 | `.\mvnw.cmd test` | 89 (including functional tests) | Passed (BUILD SUCCESS) |
| Lab 8 | `npm install` then `npm run test:ci` | 59 (unit and functional) | Passed (4 suites) |

**Notes**
- Labs 1–3 compile for Java 8 and print an "obsolete source/target" warning on newer JDKs; this does not affect the results.
- Labs 6 and 7 print Mockito/Tomcat warnings about dynamic agents and native access on Java 25; these are harmless.
- Labs 6 and 7 target Java 17 (Spring Boot 3.5.6 and 3.3.5), not the Java 23 / Spring Boot 3.4.x on the course preparation slide.
- Lab 8's Selenium end-to-end test (`npm run stests`) needs Chrome and a running app, and was not run.
