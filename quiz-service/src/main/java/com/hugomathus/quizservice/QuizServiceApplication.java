package com.hugomathus.quizservice;

import com.hugomathus.quizservice.application.QuizService;
import com.hugomathus.quizservice.application.QuizSessionStore;
import com.hugomathus.quizservice.messaging.RabbitQuizPublisher;
import com.hugomathus.quizservice.provider.TriviaAPIAdapter;
import com.hugomathus.quizservice.provider.TriviaAPIClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class QuizServiceApplication {

    @Bean
    QuizService quizService(RabbitTemplate rabbitTemplate,
                            @Value("${trivia.base-url:https://opentdb.com}") String triviaBaseUrl) {
        return new QuizService(new TriviaAPIAdapter(new TriviaAPIClient(triviaBaseUrl)),
                new QuizSessionStore(), new RabbitQuizPublisher(rabbitTemplate));
    }

    public static void main(String[] args) {
        SpringApplication.run(QuizServiceApplication.class, args);
    }
}
