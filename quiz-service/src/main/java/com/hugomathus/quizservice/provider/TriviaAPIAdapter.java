package com.hugomathus.quizservice.provider;

import com.hugomathus.quizservice.question.MultipleChoiceFactory;
import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.question.QuestionFactory;
import com.hugomathus.quizservice.question.TrueFalseFactory;
import com.hugomathus.quizservice.quiz.Difficulty;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TriviaAPIAdapter implements QuestionProvider {

    private final TriviaAPIClient apiClient;
    private final QuestionFactory multipleChoiceFactory;
    private final QuestionFactory trueFalseFactory;

    public TriviaAPIAdapter(TriviaAPIClient apiClient) {
        if (apiClient == null) {
            throw new IllegalArgumentException("Trivia API client must not be null");
        }
        this.apiClient = apiClient;
        this.multipleChoiceFactory = new MultipleChoiceFactory();
        this.trueFalseFactory = new TrueFalseFactory();
    }

    @Override
    public List<Question> getQuestions(int amount, String category, Difficulty difficulty) {
        if (amount < 1 || amount > 10) {
            throw new IllegalArgumentException("Amount must be between 1 and 10");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty must not be null");
        }

        List<TriviaQuestion> externalQuestions = apiClient.fetchQuestions(amount, category, difficulty);
        if (externalQuestions == null || externalQuestions.size() != amount) {
            throw new IllegalStateException("Trivia API returned insufficient questions");
        }

        List<Question> questions = new ArrayList<>();
        for (TriviaQuestion externalQuestion : externalQuestions) {
            questions.add(convertQuestion(externalQuestion));
        }
        return List.copyOf(questions);
    }

    private Question convertQuestion(TriviaQuestion data) {
        if (data == null || data.getType() == null) {
            throw new IllegalStateException("Trivia API returned an invalid question");
        }

        String text = decode(data.getQuestion());
        String correctAnswer = decode(data.getCorrectAnswer());

        if ("multiple".equalsIgnoreCase(data.getType())) {
            List<String> options = new ArrayList<>();
            for (String incorrectAnswer : data.getIncorrectAnswers()) {
                options.add(decode(incorrectAnswer));
            }
            options.add(correctAnswer);
            Collections.shuffle(options);
            return multipleChoiceFactory.createQuestion(text, options, correctAnswer);
        }

        if ("boolean".equalsIgnoreCase(data.getType())) {
            return trueFalseFactory.createQuestion(
                    text,
                    List.of("True", "False"),
                    correctAnswer);
        }

        throw new IllegalStateException("Unsupported trivia question type: " + data.getType());
    }

    private static String decode(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Trivia API returned blank question data");
        }
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
