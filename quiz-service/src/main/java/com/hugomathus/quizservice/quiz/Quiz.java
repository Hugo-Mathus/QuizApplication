package com.hugomathus.quizservice.quiz;

import com.hugomathus.quizservice.iterator.QuestionCollection;
import com.hugomathus.quizservice.iterator.QuestionIterator;
import com.hugomathus.quizservice.iterator.QuizIterator;
import com.hugomathus.quizservice.question.Question;

import java.util.List;

public final class Quiz implements QuestionCollection {

    private final String id;
    private final int numberOfQuestions;
    private final String category;
    private final Difficulty difficulty;
    private final List<Question> questions;

    Quiz(String id, int numberOfQuestions, String category, Difficulty difficulty, List<Question> questions) {
        this.id = id;
        this.numberOfQuestions = numberOfQuestions;
        this.category = category;
        this.difficulty = difficulty;
        this.questions = List.copyOf(questions);
    }

    public String getId() {
        return id;
    }

    public int getNumberOfQuestions() {
        return numberOfQuestions;
    }

    public String getCategory() {
        return category;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    @Override
    public QuestionIterator createIterator() {
        return new QuizIterator(questions);
    }
}
