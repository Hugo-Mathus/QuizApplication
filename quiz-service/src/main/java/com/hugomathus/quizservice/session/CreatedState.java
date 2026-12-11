package com.hugomathus.quizservice.session;

public final class CreatedState implements QuizState {

    @Override
    public void start(QuizSession session) {
        session.initialize();
        session.setState(new InProgressState());
    }

    @Override
    public void submitAnswer(QuizSession session, int answer) {
        throw new IllegalStateException("Quiz has not started");
    }

    @Override
    public void submit(QuizSession session) {
        throw new IllegalStateException("Quiz has not been completed");
    }
}
