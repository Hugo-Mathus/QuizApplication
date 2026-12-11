package com.hugomathus.scoreservice;

import com.hugomathus.scoreservice.application.QuizResultStore;
import com.hugomathus.scoreservice.application.ScoreService;
import com.hugomathus.scoreservice.messaging.QuizSubmissionListener;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ScoreServiceApplication {

    @Bean
    ScoreService scoreService() {
        return new ScoreService(new QuizResultStore());
    }

    @Bean
    QuizSubmissionListener quizSubmissionListener(ScoreService scoreService) {
        return new QuizSubmissionListener(scoreService);
    }

    public static void main(String[] args) {
        SpringApplication.run(ScoreServiceApplication.class, args);
    }
}
