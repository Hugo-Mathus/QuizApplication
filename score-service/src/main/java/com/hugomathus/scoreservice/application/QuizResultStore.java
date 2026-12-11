package com.hugomathus.scoreservice.application;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class QuizResultStore {

    private final Map<String, QuizResult> results = new ConcurrentHashMap<>();

    public boolean saveIfAbsent(QuizResult result) {
        if (result == null) {
            throw new IllegalArgumentException("Result must not be null");
        }
        return results.putIfAbsent(result.quizId(), result) == null;
    }

    public QuizResult findById(String quizId) {
        if (quizId == null || quizId.isBlank()) {
            return null;
        }
        return results.get(quizId);
    }
}
