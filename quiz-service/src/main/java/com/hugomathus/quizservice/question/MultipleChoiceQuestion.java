package com.hugomathus.quizservice.question;

import java.util.List;

public final class MultipleChoiceQuestion implements Question {

    private static final int OPTION_COUNT = 4;

    private final String text;
    private final List<String> options;
    private final String correctAnswer;

    public MultipleChoiceQuestion(String text, List<String> options, String correctAnswer) {
        validateText(text);
        validateOptions(options, OPTION_COUNT);
        validateCorrectAnswer(options, correctAnswer);

        this.text = text;
        this.options = List.copyOf(options);
        this.correctAnswer = correctAnswer;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public List<String> getOptions() {
        return options;
    }

    @Override
    public String getCorrectAnswer() {
        return correctAnswer;
    }

    private static void validateText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text must not be blank");
        }
    }

    private static void validateOptions(List<String> options, int requiredCount) {
        if (options == null || options.size() != requiredCount) {
            throw new IllegalArgumentException("Question must have exactly " + requiredCount + " options");
        }
        if (options.stream().anyMatch(option -> option == null || option.isBlank())) {
            throw new IllegalArgumentException("Question options must not be blank");
        }
        if (options.stream().distinct().count() != options.size()) {
            throw new IllegalArgumentException("Question options must be distinct");
        }
    }

    private static void validateCorrectAnswer(List<String> options, String correctAnswer) {
        if (correctAnswer == null || correctAnswer.isBlank()
                || options.stream().filter(correctAnswer::equals).count() != 1) {
            throw new IllegalArgumentException("Correct answer must appear exactly once in the options");
        }
    }
}
