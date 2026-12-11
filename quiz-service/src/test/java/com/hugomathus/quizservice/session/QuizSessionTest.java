package com.hugomathus.quizservice.session;

import com.hugomathus.quizservice.question.MultipleChoiceFactory;
import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.quiz.Difficulty;
import com.hugomathus.quizservice.quiz.Quiz;
import com.hugomathus.quizservice.quiz.QuizBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuizSessionTest {

    private final MultipleChoiceFactory factory = new MultipleChoiceFactory();

    @Test
    void startsAndAdvancesThroughQuestions() {
        Question first = question("First");
        Question second = question("Second");
        QuizSession session = new QuizSession(quiz(first, second));

        session.start();

        assertEquals(InProgressState.class, session.getState().getClass());
        assertEquals(first, session.getCurrentQuestion());

        session.submitAnswer(2);

        assertEquals(List.of(2), session.getAnswers());
        assertEquals(second, session.getCurrentQuestion());
        assertEquals(InProgressState.class, session.getState().getClass());
    }

    @Test
    void finalAnswerCompletesSession() {
        QuizSession session = new QuizSession(quiz(question("First"), question("Second")));
        session.start();

        session.submitAnswer(1);
        session.submitAnswer(4);

        assertEquals(List.of(1, 4), session.getAnswers());
        assertEquals(CompletedState.class, session.getState().getClass());
    }

    @Test
    void invalidAnswerDoesNotAdvanceOrRecord() {
        Question first = question("First");
        QuizSession session = new QuizSession(quiz(first, question("Second")));
        session.start();

        assertThrows(IllegalArgumentException.class, () -> session.submitAnswer(5));

        assertEquals(first, session.getCurrentQuestion());
        assertEquals(List.of(), session.getAnswers());
        assertEquals(InProgressState.class, session.getState().getClass());
    }

    @Test
    void disallowsOperationsBeforeStart() {
        QuizSession session = new QuizSession(quiz(question("First")));

        assertThrows(IllegalStateException.class, () -> session.getCurrentQuestion());
        assertThrows(IllegalStateException.class, () -> session.submitAnswer(1));
        assertThrows(IllegalStateException.class, session::submit);
    }

    @Test
    void submissionTransitionsOnlyFromCompleted() {
        QuizSession session = new QuizSession(quiz(question("First")));
        session.start();

        assertThrows(IllegalStateException.class, session::submit);

        session.submitAnswer(1);
        session.submit();

        assertEquals(SubmittedState.class, session.getState().getClass());
        assertThrows(IllegalStateException.class, () -> session.submitAnswer(1));
        assertThrows(IllegalStateException.class, session::submit);
    }

    @Test
    void preservesAnswersWhenSubmissionIsNotPerformed() {
        QuizSession session = new QuizSession(quiz(question("First")));
        session.start();
        session.submitAnswer(3);

        assertEquals(CompletedState.class, session.getState().getClass());
        assertEquals(List.of(3), session.getAnswers());
    }

    private Quiz quiz(Question... questions) {
        return new QuizBuilder()
                .setNumberOfQuestions(questions.length)
                .setCategory("Science")
                .setDifficulty(Difficulty.EASY)
                .setQuestions(List.of(questions))
                .build();
    }

    private Question question(String text) {
        return factory.createQuestion(text, List.of("A", "B", "C", "D"), "A");
    }
}
