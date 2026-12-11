package com.hugomathus.quizservice.session;

public final class InProgressState implements QuizState {

    @Override
    public void start(QuizSession session) {
        throw new IllegalStateException("Quiz has already started");
    }

    @Override
    public void submitAnswer(QuizSession session, int answer) {
        session.validateAnswer(answer);
        session.recordAnswer(answer);

        if (session.hasNextQuestion()) {
            session.advanceQuestion();
        } else {
            session.setState(new CompletedState());
        }
    }

    @Override
    public void submit(QuizSession session) {
        throw new IllegalStateException("Quiz is not complete");
    }
}
