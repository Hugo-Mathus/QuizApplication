package com.hugomathus.quizservice.application;

public final class QuizPublicationException extends RuntimeException {

    public QuizPublicationException(Throwable cause) {
        super("Quiz submission could not be published", cause);
    }
}
