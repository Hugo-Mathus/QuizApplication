package com.hugomathus.quizservice.session;

public final class SubmittedState implements QuizState {

    @Override
    public void start(QuizSession session) {
        throw new IllegalStateException("Quiz has already been submitted");
    }

    @Override
    public void submitAnswer(QuizSession session, int answer) {
        throw new IllegalStateException("Quiz has already been submitted");
    }

    @Override
    public void submit(QuizSession session) {
        throw new IllegalStateException("Quiz has already been submitted");
    }
}
