package com.hugomathus.scoreservice.scoring;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoringStrategyTest {

    @Test
    void standardScoringUsesOnePointPerCorrectAnswer() {
        ScoringStrategy strategy = new StandardScoring();

        assertEquals(4, strategy.calculateScore(4, 5));
        assertEquals(5, strategy.calculateMaxScore(5));
    }

    @Test
    void weightedScoringUsesConfiguredWeight() {
        ScoringStrategy strategy = new WeightedScoring(2);

        assertEquals(8, strategy.calculateScore(4, 5));
        assertEquals(10, strategy.calculateMaxScore(5));
    }

    @Test
    void weightedScoringSupportsHardWeight() {
        ScoringStrategy strategy = new WeightedScoring(3);

        assertEquals(12, strategy.calculateScore(4, 5));
        assertEquals(15, strategy.calculateMaxScore(5));
    }

    @Test
    void allIncorrectProducesZeroPoints() {
        assertEquals(0, new StandardScoring().calculateScore(0, 5));
        assertEquals(0, new WeightedScoring(3).calculateScore(0, 5));
    }

    @Test
    void allCorrectProducesMaximumPoints() {
        ScoringStrategy strategy = new WeightedScoring(2);

        assertEquals(strategy.calculateMaxScore(5), strategy.calculateScore(5, 5));
    }

    @Test
    void rejectsInvalidAnswerCounts() {
        ScoringStrategy strategy = new StandardScoring();

        assertThrows(IllegalArgumentException.class, () -> strategy.calculateScore(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> strategy.calculateScore(6, 5));
        assertThrows(IllegalArgumentException.class, () -> strategy.calculateScore(0, 0));
        assertThrows(IllegalArgumentException.class, () -> strategy.calculateMaxScore(0));
    }

    @Test
    void rejectsNonPositiveWeight() {
        assertThrows(IllegalArgumentException.class, () -> new WeightedScoring(0));
        assertThrows(IllegalArgumentException.class, () -> new WeightedScoring(-1));
    }
}
