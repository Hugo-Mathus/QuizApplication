package com.hugomathus.quizservice.iterator;

import com.hugomathus.quizservice.question.Question;

public interface QuestionIterator {

    boolean hasNext();

    Question next();
}
