package com.hugomathus.quizconsole;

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
