package com.hugomathus.quizservice.session;

public interface QuizState {

    void start(QuizSession session);

    void submitAnswer(QuizSession session, int answer);

    void submit(QuizSession session);
}
