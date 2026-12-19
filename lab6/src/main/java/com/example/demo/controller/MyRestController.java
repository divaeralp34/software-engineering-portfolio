package com.example.demo.controller;

import com.example.demo.service.ValidationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MyRestController {

    private final ValidationService validationService;

    public MyRestController(ValidationService validationService) {
        this.validationService = validationService;
    }

    @GetMapping(path = "/")
    @ResponseStatus(HttpStatus.OK)
    public String getRoot() {
        return "Good day!";
    }

    // Example: curl.exe -X POST -H "Content-Type: application/json" ^
    // "http://localhost:8080/say-hi-back?data=Hi_there"
    @PostMapping(path = "/say-hi-back", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public String sayHiBack(
            @RequestParam(value = "data", defaultValue = "Enjoy your day!") String data) {
        return "Echo: " + data;
    }

    // Example: curl.exe -X POST -H "Content-Type: application/json" ^
    // "http://localhost:8080/email-address-valid?email=alan%40ias.edu"
    @PostMapping(path = "/email-address-valid", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public String isEmailValid(@RequestParam("email") String email) {
        String result = validationService.isEmailValid(email)
                ? "Valid email address."
                : "Invalid email address.";
        return "Email check: " + email + " is " + result;
    }

    // Example: curl.exe -X POST -H "Content-Type: application/json" ^
    // "http://localhost:8080/password-quality?password=Example%40123"
    @PostMapping(path = "/password-quality", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public String passwordQuality(@RequestParam("password") String password) {
        return "Password quality: " + validationService.getPasswordQuality(password);
    }
}
