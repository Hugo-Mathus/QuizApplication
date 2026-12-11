package com.hugomathus.quizservice.question;

import java.util.List;

public abstract class QuestionFactory {

    public abstract Question createQuestion(String text, List<String> options, String correctAnswer);
}
