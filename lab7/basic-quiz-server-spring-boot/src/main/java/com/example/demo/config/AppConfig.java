package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.model.Leaderboard;
import com.example.demo.model.QuestionBank;

/** Creates the two objects shared by every player: the questions and the leaderboard. */
@Configuration
public class AppConfig {

    @Bean
    public QuestionBank questionBank() {
        return new QuestionBank();
    }

    @Bean
    public Leaderboard leaderboard() {
        return new Leaderboard();
    }
}
