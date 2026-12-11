package com.hugomathus.scoreservice.scoring;

public final class WeightedScoring implements ScoringStrategy {

    private final int weight;

    public WeightedScoring(int weight) {
        if (weight < 1) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        this.weight = weight;
    }

    @Override
    public int calculateScore(int correctAnswers, int totalQuestions) {
        validate(correctAnswers, totalQuestions);
        return correctAnswers * weight;
    }

    @Override
    public int calculateMaxScore(int totalQuestions) {
        validate(0, totalQuestions);
        return totalQuestions * weight;
    }

    private static void validate(int correctAnswers, int totalQuestions) {
        if (totalQuestions < 1 || correctAnswers < 0 || correctAnswers > totalQuestions) {
            throw new IllegalArgumentException("Answer counts must be within the total question count");
        }
    }
}
