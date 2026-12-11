package com.hugomathus.quizservice.application;

import com.hugomathus.quizservice.session.QuizSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class QuizSessionStore {

    private final Map<String, QuizSession> sessions = new ConcurrentHashMap<>();

    public void save(QuizSession session) {
        if (session == null) {
            throw new IllegalArgumentException("Session must not be null");
        }
        sessions.put(session.getQuiz().getId(), session);
    }

    public QuizSession findById(String quizId) {
        if (quizId == null || quizId.isBlank()) {
            return null;
        }
        return sessions.get(quizId);
    }
}
