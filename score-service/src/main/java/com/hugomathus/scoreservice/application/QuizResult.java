package com.hugomathus.scoreservice.application;

import com.hugomathus.scoreservice.scoring.Difficulty;

public record QuizResult(
        String quizId,
        String category,
        Difficulty difficulty,
        int totalQuestions,
        int correctAnswers,
        int incorrectAnswers,
        int pointsEarned,
        int maxPoints,
        double accuracy,
        String scoringMethod) {
}
