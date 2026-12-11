package com.hugomathus.quizservice.messaging;

import com.hugomathus.quizservice.quiz.Difficulty;

import java.util.List;

public record QuizSubmitted(
        String quizId,
        String category,
        Difficulty difficulty,
        int totalQuestions,
        List<Integer> userAnswers,
        List<Integer> correctAnswers) {

    public QuizSubmitted {
        userAnswers = List.copyOf(userAnswers);
        correctAnswers = List.copyOf(correctAnswers);
    }
}
