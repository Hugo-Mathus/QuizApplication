package com.hugomathus.scoreservice.scoring;

public interface ScoringStrategy {

    int calculateScore(int correctAnswers, int totalQuestions);

    int calculateMaxScore(int totalQuestions);
}
