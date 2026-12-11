package com.hugomathus.quizservice.iterator;

import com.hugomathus.quizservice.question.Question;

import java.util.List;
import java.util.NoSuchElementException;

public final class QuizIterator implements QuestionIterator {

    private final List<Question> questions;
    private int position;

    public QuizIterator(List<Question> questions) {
        if (questions == null) {
            throw new IllegalArgumentException("Questions must not be null");
        }
        if (questions.stream().anyMatch(question -> question == null)) {
            throw new IllegalArgumentException("Questions must not contain null values");
        }
        this.questions = List.copyOf(questions);
    }

    @Override
    public boolean hasNext() {
        return position < questions.size();
    }

    @Override
    public Question next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No questions remain");
        }
        return questions.get(position++);
    }
}
