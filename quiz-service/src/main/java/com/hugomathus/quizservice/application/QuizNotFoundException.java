package com.hugomathus.quizservice.application;

public final class QuizNotFoundException extends RuntimeException {

    public QuizNotFoundException(String quizId) {
        super("Quiz was not found: " + quizId);
    }
}
