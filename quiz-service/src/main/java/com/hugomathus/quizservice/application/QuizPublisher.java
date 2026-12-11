package com.hugomathus.quizservice.application;

import com.hugomathus.quizservice.messaging.QuizSubmitted;

public interface QuizPublisher {

    void publish(QuizSubmitted submission);
}
