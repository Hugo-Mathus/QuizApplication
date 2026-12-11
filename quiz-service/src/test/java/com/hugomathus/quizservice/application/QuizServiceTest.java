package com.hugomathus.quizservice.application;

import com.hugomathus.quizservice.messaging.QuizSubmitted;
import com.hugomathus.quizservice.provider.QuestionProvider;
import com.hugomathus.quizservice.question.MultipleChoiceFactory;
import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.quiz.Difficulty;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizServiceTest {

    @Test
    void createsQuizAndReturnsRedactedCurrentQuestion() {
        Question question = question("Question");
        QuizSessionStore store = new QuizSessionStore();
        QuizService service = new QuizService(
                providerReturning(List.of(question)), store, submission -> { });

        String quizId = service.createQuiz(1, "Science", Difficulty.EASY);
        QuestionView view = service.getCurrentQuestion(quizId);

        assertEquals(1, view.questionNumber());
        assertEquals(1, view.totalQuestions());
        assertEquals("Question", view.text());
        assertEquals(List.of("A", "B", "C", "D"), view.options());
    }

    @Test
    void returnsFalseUntilFinalAnswerThenTrue() {
        QuizService service = serviceWithQuestions(question("First"), question("Second"));
        String quizId = service.createQuiz(2, "Science", Difficulty.EASY);

        assertFalse(service.submitAnswer(quizId, 2));
        assertTrue(service.submitAnswer(quizId, 3));
    }

    @Test
    void publishesSubmissionWithAlignedAnswerIndices() {
        RecordingPublisher publisher = new RecordingPublisher();
        QuizService service = new QuizService(
                providerReturning(List.of(question("First"))), new QuizSessionStore(), publisher);
        String quizId = service.createQuiz(1, "Science", Difficulty.MEDIUM);

        service.submitAnswer(quizId, 3);
        service.submitQuiz(quizId);

        assertEquals(3, publisher.submission.userAnswers().get(0));
        assertEquals(1, publisher.submission.correctAnswers().get(0));
        assertEquals(Difficulty.MEDIUM, publisher.submission.difficulty());
    }

    @Test
    void failedPublicationPreservesCompletedSession() {
        QuizService service = new QuizService(
                providerReturning(List.of(question("Question"))),
                new QuizSessionStore(),
                submission -> { throw new RuntimeException("broker unavailable"); });
        String quizId = service.createQuiz(1, "Science", Difficulty.EASY);
        service.submitAnswer(quizId, 1);

        assertThrows(QuizPublicationException.class, () -> service.submitQuiz(quizId));
        assertThrows(QuizPublicationException.class, () -> service.submitQuiz(quizId));
    }

    @Test
    void rejectsIncompleteSubmissionWithoutPublishing() {
        RecordingPublisher publisher = new RecordingPublisher();
        QuizService service = new QuizService(
                providerReturning(List.of(question("Question"))), new QuizSessionStore(), publisher);
        String quizId = service.createQuiz(1, "Science", Difficulty.EASY);

        assertThrows(IllegalStateException.class, () -> service.submitQuiz(quizId));
        org.junit.jupiter.api.Assertions.assertNull(publisher.submission);
    }

    @Test
    void controllerUsesApprovedStatuses() {
        QuizService service = serviceWithQuestions(question("Question"));
        QuizController controller = new QuizController(service);

        var created = controller.createQuiz(new QuizController.CreateQuizRequest(1, "Science", Difficulty.EASY));

        assertEquals(201, created.getStatusCode().value());
        assertEquals(200, controller.getCurrentQuestion(created.getBody().quizId()).getStatusCode().value());
        assertEquals(404, controller.handleNotFound().getStatusCode().value());
    }

    private QuizService serviceWithQuestions(Question... questions) {
        return new QuizService(providerReturning(List.of(questions)), new QuizSessionStore(), submission -> { });
    }

    private QuestionProvider providerReturning(List<Question> questions) {
        return (amount, category, difficulty) -> questions;
    }

    private Question question(String text) {
        return new MultipleChoiceFactory().createQuestion(text, List.of("A", "B", "C", "D"), "A");
    }

    private static final class RecordingPublisher implements QuizPublisher {
        private QuizSubmitted submission;

        @Override
        public void publish(QuizSubmitted submission) {
            this.submission = submission;
        }
    }
}
