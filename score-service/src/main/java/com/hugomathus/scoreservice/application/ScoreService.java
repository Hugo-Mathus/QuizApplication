package com.hugomathus.scoreservice.application;

import com.hugomathus.scoreservice.messaging.QuizSubmitted;
import com.hugomathus.scoreservice.scoring.Difficulty;
import com.hugomathus.scoreservice.scoring.ScoringStrategy;
import com.hugomathus.scoreservice.scoring.StandardScoring;
import com.hugomathus.scoreservice.scoring.WeightedScoring;

public final class ScoreService {

    private final QuizResultStore resultStore;

    public ScoreService(QuizResultStore resultStore) {
        if (resultStore == null) {
            throw new IllegalArgumentException("Result store must not be null");
        }
        this.resultStore = resultStore;
    }

    public QuizResult calculateResult(QuizSubmitted submission) {
        validateSubmission(submission);

        QuizResult existingResult = resultStore.findById(submission.quizId());
        if (existingResult != null) {
            return existingResult;
        }

        int correctAnswers = countCorrectAnswers(submission);
        int incorrectAnswers = submission.totalQuestions() - correctAnswers;
        ScoringStrategy strategy = selectStrategy(submission.difficulty());
        int pointsEarned = strategy.calculateScore(correctAnswers, submission.totalQuestions());
        int maxPoints = strategy.calculateMaxScore(submission.totalQuestions());
        double accuracy = correctAnswers * 100.0 / submission.totalQuestions();

        QuizResult result = new QuizResult(
                submission.quizId(),
                submission.category(),
                submission.difficulty(),
                submission.totalQuestions(),
                correctAnswers,
                incorrectAnswers,
                pointsEarned,
                maxPoints,
                accuracy,
                scoringMethod(submission.difficulty()));

        resultStore.saveIfAbsent(result);
        return resultStore.findById(submission.quizId());
    }

    ScoringStrategy selectStrategy(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> new StandardScoring();
            case MEDIUM -> new WeightedScoring(2);
            case HARD -> new WeightedScoring(3);
        };
    }

    public QuizResult findResult(String quizId) {
        return resultStore.findById(quizId);
    }

    private static int countCorrectAnswers(QuizSubmitted submission) {
        int correct = 0;
        for (int index = 0; index < submission.totalQuestions(); index++) {
            if (submission.userAnswers().get(index).equals(submission.correctAnswers().get(index))) {
                correct++;
            }
        }
        return correct;
    }

    private static String scoringMethod(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> "StandardScoring";
            case MEDIUM -> "WeightedScoring(2)";
            case HARD -> "WeightedScoring(3)";
        };
    }

    private static void validateSubmission(QuizSubmitted submission) {
        if (submission == null || submission.quizId() == null || submission.quizId().isBlank()) {
            throw new IllegalArgumentException("Submission quiz ID must not be blank");
        }
        if (submission.category() == null || submission.category().isBlank()) {
            throw new IllegalArgumentException("Submission category must not be blank");
        }
        if (submission.difficulty() == null) {
            throw new IllegalArgumentException("Submission difficulty must not be null");
        }
        if (submission.totalQuestions() < 1 || submission.totalQuestions() > 10) {
            throw new IllegalArgumentException("Submission total must be between 1 and 10");
        }
        if (submission.userAnswers() == null || submission.correctAnswers() == null
                || submission.userAnswers().size() != submission.totalQuestions()
                || submission.correctAnswers().size() != submission.totalQuestions()) {
            throw new IllegalArgumentException("Submission answer arrays must match the total");
        }
        if (submission.userAnswers().stream().anyMatch(answer -> answer == null || answer < 1)
                || submission.correctAnswers().stream().anyMatch(answer -> answer == null || answer < 1)) {
            throw new IllegalArgumentException("Submission answer indices must be positive");
        }
    }
}
