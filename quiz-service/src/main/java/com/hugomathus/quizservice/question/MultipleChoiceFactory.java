package com.hugomathus.quizservice.question;

import java.util.List;

public final class MultipleChoiceFactory extends QuestionFactory {

    @Override
    public Question createQuestion(String text, List<String> options, String correctAnswer) {
        return new MultipleChoiceQuestion(text, options, correctAnswer);
    }
}
