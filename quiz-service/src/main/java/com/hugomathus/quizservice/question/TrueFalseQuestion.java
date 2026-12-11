package com.hugomathus.quizservice.question;

import java.util.List;

public final class TrueFalseQuestion implements Question {

    private static final List<String> OPTIONS = List.of("True", "False");

    private final String text;
    private final String correctAnswer;

    public TrueFalseQuestion(String text, String correctAnswer) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text must not be blank");
        }
        if (!OPTIONS.contains(correctAnswer)) {
            throw new IllegalArgumentException("Correct answer must be True or False");
        }

        this.text = text;
        this.correctAnswer = correctAnswer;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public List<String> getOptions() {
        return OPTIONS;
    }

    @Override
    public String getCorrectAnswer() {
        return correctAnswer;
    }
}
