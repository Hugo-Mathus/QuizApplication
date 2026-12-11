package com.hugomathus.quizservice.question;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class QuestionFactoryTest {

    private final QuestionFactory multipleChoiceFactory = new MultipleChoiceFactory();
    private final QuestionFactory trueFalseFactory = new TrueFalseFactory();

    @Test
    void createsMultipleChoiceQuestion() {
        Question question = multipleChoiceFactory.createQuestion(
                "Which color is primary?", List.of("Red", "Green", "Blue", "Yellow"), "Red");

        assertInstanceOf(MultipleChoiceQuestion.class, question);
        assertEquals("Which color is primary?", question.getText());
        assertEquals(List.of("Red", "Green", "Blue", "Yellow"), question.getOptions());
        assertEquals("Red", question.getCorrectAnswer());
    }

    @Test
    void createsTrueFalseQuestionWithFixedOptions() {
        Question question = trueFalseFactory.createQuestion(
                "The sky is blue.", List.of("False", "True"), "True");

        assertInstanceOf(TrueFalseQuestion.class, question);
        assertEquals(List.of("True", "False"), question.getOptions());
        assertEquals("True", question.getCorrectAnswer());
    }

    @Test
    void rejectsBlankText() {
        assertThrows(IllegalArgumentException.class, () -> multipleChoiceFactory.createQuestion(
                " ", List.of("A", "B", "C", "D"), "A"));
    }

    @Test
    void rejectsWrongMultipleChoiceOptionCount() {
        assertThrows(IllegalArgumentException.class, () -> multipleChoiceFactory.createQuestion(
                "Question", List.of("A", "B", "C"), "A"));
    }

    @Test
    void rejectsBlankAndDuplicateOptions() {
        assertThrows(IllegalArgumentException.class, () -> multipleChoiceFactory.createQuestion(
                "Question", List.of("A", "", "C", "D"), "A"));
        assertThrows(IllegalArgumentException.class, () -> multipleChoiceFactory.createQuestion(
                "Question", List.of("A", "A", "C", "D"), "A"));
    }

    @Test
    void rejectsMissingOrDuplicatedCorrectAnswer() {
        assertThrows(IllegalArgumentException.class, () -> multipleChoiceFactory.createQuestion(
                "Question", List.of("A", "B", "C", "D"), "E"));
        assertThrows(IllegalArgumentException.class, () -> multipleChoiceFactory.createQuestion(
                "Question", List.of("A", "A", "C", "D"), "A"));
    }

    @Test
    void rejectsInvalidTrueFalseInput() {
        assertThrows(IllegalArgumentException.class, () -> trueFalseFactory.createQuestion(
                "Question", List.of("Yes", "No"), "Yes"));
        assertThrows(IllegalArgumentException.class, () -> trueFalseFactory.createQuestion(
                "Question", List.of("True", "False"), "Unknown"));
    }

    @Test
    void questionDataIsDefensivelyCopiedAndUnmodifiable() {
        List<String> options = new ArrayList<>(List.of("A", "B", "C", "D"));
        Question question = multipleChoiceFactory.createQuestion("Question", options, "A");

        options.set(0, "Changed");

        assertEquals("A", question.getOptions().get(0));
        assertThrows(UnsupportedOperationException.class, () -> question.getOptions().add("E"));
    }
}
