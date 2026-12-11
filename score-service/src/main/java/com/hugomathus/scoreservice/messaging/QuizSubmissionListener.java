package com.hugomathus.scoreservice.messaging;

import com.hugomathus.scoreservice.application.ScoreService;

public final class QuizSubmissionListener {

    private final ScoreService scoreService;

    public QuizSubmissionListener(ScoreService scoreService) {
        if (scoreService == null) {
            throw new IllegalArgumentException("Score Service must not be null");
        }
        this.scoreService = scoreService;
    }

    public void receive(QuizSubmitted submission) {
        scoreService.calculateResult(submission);
    }
}
