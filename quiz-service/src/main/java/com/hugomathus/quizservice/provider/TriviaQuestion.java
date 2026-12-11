package com.hugomathus.quizservice.provider;

import java.util.List;

public final class TriviaQuestion {

    private final String type;
    private final String category;
    private final String difficulty;
    private final String question;
    private final String correctAnswer;
    private final List<String> incorrectAnswers;

    public TriviaQuestion(
            String type,
            String category,
            String difficulty,
            String question,
            String correctAnswer,
            List<String> incorrectAnswers) {
        this.type = type;
        this.category = category;
        this.difficulty = difficulty;
        this.question = question;
        this.correctAnswer = correctAnswer;
        this.incorrectAnswers = List.copyOf(incorrectAnswers);
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getQuestion() {
        return question;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public List<String> getIncorrectAnswers() {
        return incorrectAnswers;
    }
}
