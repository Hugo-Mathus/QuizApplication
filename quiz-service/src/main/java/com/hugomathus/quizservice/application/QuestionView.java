package com.hugomathus.quizservice.application;

import java.util.List;

public record QuestionView(
        int questionNumber,
        int totalQuestions,
        String text,
        List<String> options) {

    public QuestionView {
        options = List.copyOf(options);
    }
}
