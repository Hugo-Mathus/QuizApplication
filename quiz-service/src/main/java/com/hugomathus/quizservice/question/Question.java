package com.hugomathus.quizservice.question;

import java.util.List;

public interface Question {

    String getText();

    List<String> getOptions();

    String getCorrectAnswer();
}
