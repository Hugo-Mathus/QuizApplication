package com.hugomathus.scoreservice.messaging;

import com.hugomathus.scoreservice.application.ScoreService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

public final class QuizSubmissionListener {

    private final ScoreService scoreService;

    public QuizSubmissionListener(ScoreService scoreService) {
        if (scoreService == null) {
            throw new IllegalArgumentException("Score Service must not be null");
        }
        this.scoreService = scoreService;
    }

    @RabbitListener(queues = RabbitScoreConfiguration.QUEUE_NAME)
    public void receive(QuizSubmitted submission) {
        scoreService.calculateResult(submission);
    }
}
