# Lab 6 – Brief Description

For this lab, I created a Spring Boot REST application using Java. The application provides endpoints that can be called through HTTP requests. I kept the root and echo endpoints from the lab example and added the two required functions: password-quality checking and basic email-address validation.

The email endpoint receives an email address through a URL query parameter and checks whether it follows a basic email format. It returns a message identifying the address as valid or invalid. The password endpoint receives a password through a URL query parameter and classifies it as Weak, Moderate, or Strong. Since the assignment handout does not define password-strength thresholds, I documented the rules used by my implementation in the README.

I placed the validation logic in a service class so that it can be tested independently of the REST controller. I wrote JUnit tests for valid and invalid email addresses, the password-quality categories, and representative REST endpoint responses. The README includes setup instructions, endpoint details, example PowerShell curl commands, and instructions for running the tests.
