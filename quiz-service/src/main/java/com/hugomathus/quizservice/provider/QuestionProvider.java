package com.hugomathus.quizservice.provider;

import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.quiz.Difficulty;

import java.util.List;

public interface QuestionProvider {

    List<Question> getQuestions(int amount, String category, Difficulty difficulty);
}
