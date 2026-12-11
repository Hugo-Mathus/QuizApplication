package com.hugomathus.quizservice.quiz;

import com.hugomathus.quizservice.question.MultipleChoiceFactory;
import com.hugomathus.quizservice.question.Question;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuizBuilderTest {

    private final Question question = new MultipleChoiceFactory().createQuestion(
            "Which answer is correct?", List.of("A", "B", "C", "D"), "A");

    @Test
    void buildsQuizWithFluentConfiguration() {
        Quiz quiz = new QuizBuilder()
                .setNumberOfQuestions(1)
                .setCategory("Science")
                .setDifficulty(Difficulty.MEDIUM)
                .setQuestions(List.of(question))
                .build();

        assertEquals(1, quiz.getNumberOfQuestions());
        assertEquals("Science", quiz.getCategory());
        assertEquals(Difficulty.MEDIUM, quiz.getDifficulty());
        assertEquals(List.of(question), quiz.getQuestions());
        assertEquals(36, quiz.getId().length());
    }

    @Test
    void supportsEveryDifficulty() {
        for (Difficulty difficulty : Difficulty.values()) {
            Quiz quiz = validBuilder().setDifficulty(difficulty).build();
            assertEquals(difficulty, quiz.getDifficulty());
        }
    }

    @Test
    void createsUniqueIds() {
        Quiz first = validBuilder().build();
        Quiz second = validBuilder().build();

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void rejectsMissingConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new QuizBuilder().build());
        assertThrows(IllegalArgumentException.class, () -> new QuizBuilder()
                .setNumberOfQuestions(1).setCategory("Science").setQuestions(List.of(question)).build());
    }

    @Test
    void rejectsInvalidQuestionCounts() {
        assertThrows(IllegalArgumentException.class, () -> validBuilder().setNumberOfQuestions(0).build());
        assertThrows(IllegalArgumentException.class, () -> validBuilder().setNumberOfQuestions(11).build());
        assertThrows(IllegalArgumentException.class, () -> validBuilder().setNumberOfQuestions(-1).build());
    }

    @Test
    void rejectsBlankCategory() {
        assertThrows(IllegalArgumentException.class, () -> validBuilder().setCategory(" ").build());
    }

    @Test
    void rejectsNullDifficultyAndQuestions() {
        assertThrows(IllegalArgumentException.class, () -> validBuilder().setDifficulty(null).build());
        assertThrows(IllegalArgumentException.class, () -> validBuilder().setQuestions(null).build());
        assertThrows(IllegalArgumentException.class, () -> validBuilder()
                .setQuestions(java.util.Collections.singletonList(null)).build());
    }

    @Test
    void rejectsMismatchedQuestionCount() {
        assertThrows(IllegalArgumentException.class, () -> validBuilder()
                .setNumberOfQuestions(2).build());
    }

    @Test
    void quizDefensivelyCopiesAndProtectsQuestions() {
        List<Question> questions = new ArrayList<>(List.of(question));
        Quiz quiz = validBuilder().setQuestions(questions).build();

        questions.clear();

        assertEquals(1, quiz.getQuestions().size());
        assertThrows(UnsupportedOperationException.class, () -> quiz.getQuestions().clear());
    }

    private QuizBuilder validBuilder() {
        return new QuizBuilder()
                .setNumberOfQuestions(1)
                .setCategory("Science")
                .setDifficulty(Difficulty.EASY)
                .setQuestions(List.of(question));
    }
}
