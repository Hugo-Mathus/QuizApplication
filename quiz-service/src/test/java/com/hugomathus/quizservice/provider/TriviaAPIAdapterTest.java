package com.hugomathus.quizservice.provider;

import com.hugomathus.quizservice.question.MultipleChoiceQuestion;
import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.question.TrueFalseQuestion;
import com.hugomathus.quizservice.quiz.Difficulty;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriviaAPIAdapterTest {

    @Test
    void convertsMultipleChoiceQuestionAndKeepsCorrectAnswerAligned() {
        TriviaAPIAdapter adapter = adapterReturning(List.of(new TriviaQuestion(
                "multiple", "Science", "medium", "Which%20one%3F", "Correct%20Answer", List.of("Wrong%201", "Wrong%202", "Wrong%203"))));

        Question question = adapter.getQuestions(1, "Science", Difficulty.MEDIUM).get(0);

        assertInstanceOf(MultipleChoiceQuestion.class, question);
        assertEquals("Which one?", question.getText());
        assertEquals("Correct Answer", question.getCorrectAnswer());
        assertEquals(4, question.getOptions().size());
        assertTrue(question.getOptions().contains(question.getCorrectAnswer()));
    }

    @Test
    void convertsTrueFalseQuestionToFixedOptions() {
        TriviaAPIAdapter adapter = adapterReturning(List.of(new TriviaQuestion(
                "boolean", "Science", "easy", "The%20sky%20is%20blue%2E", "True", List.of())));

        Question question = adapter.getQuestions(1, "Any Category", Difficulty.EASY).get(0);

        assertInstanceOf(TrueFalseQuestion.class, question);
        assertEquals("The sky is blue.", question.getText());
        assertEquals(List.of("True", "False"), question.getOptions());
        assertEquals("True", question.getCorrectAnswer());
    }

    @Test
    void convertsMixedQuestionTypes() {
        TriviaAPIAdapter adapter = adapterReturning(List.of(
                new TriviaQuestion("multiple", "Science", "hard", "Question%201", "A", List.of("B", "C", "D")),
                new TriviaQuestion("boolean", "Science", "hard", "Question%202", "False", List.of())));

        List<Question> questions = adapter.getQuestions(2, "Science", Difficulty.HARD);

        assertInstanceOf(MultipleChoiceQuestion.class, questions.get(0));
        assertInstanceOf(TrueFalseQuestion.class, questions.get(1));
    }

    @Test
    void rejectsInsufficientQuestions() {
        TriviaAPIAdapter adapter = adapterReturning(List.of());

        assertThrows(IllegalStateException.class,
                () -> adapter.getQuestions(2, "Science", Difficulty.EASY));
    }

    @Test
    void rejectsUnsupportedQuestionType() {
        TriviaAPIAdapter adapter = adapterReturning(List.of(new TriviaQuestion(
                "unsupported", "Science", "easy", "Question", "A", List.of("B"))));

        assertThrows(IllegalStateException.class,
                () -> adapter.getQuestions(1, "Science", Difficulty.EASY));
    }

    @Test
    void rejectsInvalidRequests() {
        TriviaAPIAdapter adapter = adapterReturning(List.of());

        assertThrows(IllegalArgumentException.class, () -> adapter.getQuestions(0, "Science", Difficulty.EASY));
        assertThrows(IllegalArgumentException.class, () -> adapter.getQuestions(1, " ", Difficulty.EASY));
        assertThrows(IllegalArgumentException.class, () -> adapter.getQuestions(1, "Science", null));
    }

    private TriviaAPIAdapter adapterReturning(List<TriviaQuestion> questions) {
        return new TriviaAPIAdapter(new TriviaAPIClient("https://example.test") {
            @Override
            public List<TriviaQuestion> fetchQuestions(int amount, String category, Difficulty difficulty) {
                return questions;
            }
        });
    }
}
