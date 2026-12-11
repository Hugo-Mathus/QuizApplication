package com.hugomathus.quizservice.session;

public final class CompletedState implements QuizState {

    @Override
    public void start(QuizSession session) {
        throw new IllegalStateException("Quiz is already complete");
    }

    @Override
    public void submitAnswer(QuizSession session, int answer) {
        throw new IllegalStateException("Quiz is already complete");
    }

    @Override
    public void submit(QuizSession session) {
        session.setState(new SubmittedState());
    }
}
