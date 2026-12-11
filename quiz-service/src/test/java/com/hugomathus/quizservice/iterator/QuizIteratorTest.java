package com.hugomathus.quizservice.iterator;

import com.hugomathus.quizservice.question.MultipleChoiceFactory;
import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.quiz.Difficulty;
import com.hugomathus.quizservice.quiz.Quiz;
import com.hugomathus.quizservice.quiz.QuizBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizIteratorTest {

    private final MultipleChoiceFactory factory = new MultipleChoiceFactory();

    @Test
    void traversesQuestionsInOrder() {
        Question first = question("First");
        Question second = question("Second");
        QuizIterator iterator = new QuizIterator(List.of(first, second));

        assertTrue(iterator.hasNext());
        assertEquals(first, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(second, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void throwsWhenExhausted() {
        QuizIterator iterator = new QuizIterator(List.of(question("Only")));

        iterator.next();

        assertThrows(NoSuchElementException.class, iterator::next);
        assertFalse(iterator.hasNext());
    }

    @Test
    void rejectsNullCollectionAndElements() {
        assertThrows(IllegalArgumentException.class, () -> new QuizIterator(null));
        assertThrows(IllegalArgumentException.class,
                () -> new QuizIterator(java.util.Collections.singletonList(null)));
    }

    @Test
    void quizCreatesIndependentForwardOnlyIterators() {
        Question first = question("First");
        Question second = question("Second");
        Quiz quiz = new QuizBuilder()
                .setNumberOfQuestions(2)
                .setCategory("Science")
                .setDifficulty(Difficulty.EASY)
                .setQuestions(List.of(first, second))
                .build();

        QuestionIterator firstIterator = quiz.createIterator();
        QuestionIterator secondIterator = quiz.createIterator();

        assertEquals(first, firstIterator.next());
        assertEquals(first, secondIterator.next());
        assertEquals(second, firstIterator.next());
        assertFalse(firstIterator.hasNext());
        assertTrue(secondIterator.hasNext());
    }

    private Question question(String text) {
        return factory.createQuestion(text, List.of("A", "B", "C", "D"), "A");
    }
}
