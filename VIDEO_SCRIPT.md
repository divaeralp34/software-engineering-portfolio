# Portfolio video overview (maximum 3 minutes)

**Recording checklist**
- Record one continuous screen capture with narration; target 2:30–2:50.
- Show the root `README.md`, then briefly open each project README and its source tree.
- For one Java project, show `mvn test`; for one Flask project, show the tests; for Lab 6, show a curl call to an endpoint; for Lab 7, show the quiz in a browser and its test command. Do not spend time waiting for long builds.
- Save the recording as `portfolio-overview.mp4` in this repository's root.

**Suggested narration**

“Hi, this is my Software Engineering project portfolio. It brings together the labs I completed during the course. The top-level README is the index, and each project has its own instructions, architecture diagram, design discussion, and tests.

Lab 1 is a Java hybrid-vehicle model. It uses gasoline and electric interfaces and demonstrates calculations for MPG and MPGe. Lab 2 introduces a Connecticut pizza factory. The factory creates different pizza implementations through a common Pizza interface. Lab 3 carries that project into Maven so the build and JUnit tests can be run consistently.

Lab 4 is a Python Flask HTTP service. It accepts JSON requests and includes a prime-factor endpoint. Lab 5 demonstrates a publish/subscribe concept: clients can register and unregister, view subscribers, and trigger notifications. The current lab implementation prints notifications on the server rather than making outbound calls to subscriber URLs.

Lab 6 is a Spring Boot REST service. A controller exposes endpoints for email-format checking and password-quality classification, and a separate service class holds the rules, so they can be unit-tested on their own and the endpoints tested with MockMvc.

The final web application is Lab 7, a True/False quiz built with Spring Boot and Thymeleaf. It uses MVC: the controller handles web requests, the model contains quiz and leaderboard behavior, and Thymeleaf renders the pages. Quiz state is kept in the player's HTTP session. The project includes unit tests and functional tests for the web flow.

Across the portfolio, the projects show my progression with object-oriented programming, design patterns, automated testing, HTTP APIs, Maven, and server-rendered web applications. Thank you for reviewing my work.”

**Important:** Edit the narration to match what you actually demonstrate. Do not claim a test passed unless you run it successfully on the recording.
