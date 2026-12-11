package com.hugomathus.quizservice.quiz;

import com.hugomathus.quizservice.question.Question;

import java.util.List;
import java.util.UUID;

public final class QuizBuilder {

    private Integer numberOfQuestions;
    private String category;
    private Difficulty difficulty;
    private List<Question> questions;

    public QuizBuilder setNumberOfQuestions(int numberOfQuestions) {
        this.numberOfQuestions = numberOfQuestions;
        return this;
    }

    public QuizBuilder setCategory(String category) {
        this.category = category;
        return this;
    }

    public QuizBuilder setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        return this;
    }

    public QuizBuilder setQuestions(List<Question> questions) {
        this.questions = questions;
        return this;
    }

    public Quiz build() {
        validateConfiguration();
        return new Quiz(
                UUID.randomUUID().toString(),
                numberOfQuestions,
                category,
                difficulty,
                questions);
    }

    private void validateConfiguration() {
        if (numberOfQuestions == null || numberOfQuestions < 1 || numberOfQuestions > 10) {
            throw new IllegalArgumentException("Number of questions must be between 1 and 10");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty must not be null");
        }
        if (questions == null) {
            throw new IllegalArgumentException("Questions must not be null");
        }
        if (questions.size() != numberOfQuestions) {
            throw new IllegalArgumentException("Question count must match the configured amount");
        }
        if (questions.stream().anyMatch(question -> question == null)) {
            throw new IllegalArgumentException("Questions must not contain null values");
        }
    }
}
