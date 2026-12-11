package com.hugomathus.scoreservice.scoring;

public final class StandardScoring implements ScoringStrategy {

    @Override
    public int calculateScore(int correctAnswers, int totalQuestions) {
        validate(correctAnswers, totalQuestions);
        return correctAnswers;
    }

    @Override
    public int calculateMaxScore(int totalQuestions) {
        validate(0, totalQuestions);
        return totalQuestions;
    }

    private static void validate(int correctAnswers, int totalQuestions) {
        if (totalQuestions < 1 || correctAnswers < 0 || correctAnswers > totalQuestions) {
            throw new IllegalArgumentException("Answer counts must be within the total question count");
        }
    }
}
