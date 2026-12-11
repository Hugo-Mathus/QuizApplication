package com.hugomathus.quizservice.question;

import java.util.List;

public final class TrueFalseFactory extends QuestionFactory {

    private static final List<String> REQUIRED_OPTIONS = List.of("True", "False");

    @Override
    public Question createQuestion(String text, List<String> options, String correctAnswer) {
        if (options == null || options.size() != REQUIRED_OPTIONS.size()
                || !options.containsAll(REQUIRED_OPTIONS)
                || options.stream().distinct().count() != REQUIRED_OPTIONS.size()) {
            throw new IllegalArgumentException("True/false questions must provide True and False options");
        }
        return new TrueFalseQuestion(text, correctAnswer);
    }
}
