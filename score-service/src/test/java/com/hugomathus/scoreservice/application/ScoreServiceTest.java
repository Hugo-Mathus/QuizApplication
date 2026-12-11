package com.hugomathus.scoreservice.application;

import com.hugomathus.scoreservice.messaging.QuizSubmitted;
import com.hugomathus.scoreservice.messaging.QuizSubmissionListener;
import com.hugomathus.scoreservice.scoring.Difficulty;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoreServiceTest {

    @Test
    void calculatesEasyResult() {
        ScoreService service = new ScoreService(new QuizResultStore());

        QuizResult result = service.calculateResult(submission(Difficulty.EASY, List.of(1, 2, 4, 1, 3), List.of(1, 2, 3, 4, 3)));

        assertEquals(3, result.correctAnswers());
        assertEquals(2, result.incorrectAnswers());
        assertEquals(3, result.pointsEarned());
        assertEquals(5, result.maxPoints());
        assertEquals(60.0, result.accuracy());
        assertEquals("StandardScoring", result.scoringMethod());
    }

    @Test
    void calculatesMediumAndHardWeightedResults() {
        ScoreService service = new ScoreService(new QuizResultStore());

        QuizResult medium = service.calculateResult(submission(Difficulty.MEDIUM, List.of(1, 2, 3, 4, 5), List.of(1, 2, 3, 9, 9)));
        QuizResult hard = service.calculateResult(submission("hard-quiz", Difficulty.HARD, List.of(1, 1, 1), List.of(1, 2, 3)));

        assertEquals(6, medium.pointsEarned());
        assertEquals(10, medium.maxPoints());
        assertEquals(3, hard.pointsEarned());
        assertEquals(9, hard.maxPoints());
    }

    @Test
    void storesDuplicateDeliveryOnlyOnce() {
        QuizResultStore store = new QuizResultStore();
        ScoreService service = new ScoreService(store);
        QuizSubmitted submission = submission(Difficulty.EASY, List.of(1, 2), List.of(1, 3));

        QuizResult first = service.calculateResult(submission);
        QuizResult second = service.calculateResult(submission);

        assertEquals(first, second);
        assertEquals(first, store.findById("quiz-1"));
    }

    @Test
    void listenerDelegatesToScoreService() {
        QuizResultStore store = new QuizResultStore();
        QuizSubmissionListener listener = new QuizSubmissionListener(new ScoreService(store));

        listener.receive(submission(Difficulty.EASY, List.of(1), List.of(1)));

        assertEquals(1, store.findById("quiz-1").correctAnswers());
    }

    @Test
    void rejectsInvalidSubmissions() {
        ScoreService service = new ScoreService(new QuizResultStore());

        assertThrows(IllegalArgumentException.class, () -> service.calculateResult(null));
        assertThrows(IllegalArgumentException.class, () -> service.calculateResult(
                new QuizSubmitted("", "Science", Difficulty.EASY, 1, List.of(1), List.of(1))));
        assertThrows(IllegalArgumentException.class, () -> service.calculateResult(
                new QuizSubmitted("quiz", "Science", Difficulty.EASY, 2, List.of(1), List.of(1))));
        assertThrows(IllegalArgumentException.class, () -> service.calculateResult(
                new QuizSubmitted("quiz", "Science", Difficulty.EASY, 1, List.of(0), List.of(1))));
    }

    @Test
    void controllerReturnsResultOrNotFound() {
        QuizResultStore store = new QuizResultStore();
        ScoreService service = new ScoreService(store);
        ScoreController controller = new ScoreController(service);

        assertEquals(404, controller.getResult("missing").getStatusCode().value());
        service.calculateResult(submission(Difficulty.EASY, List.of(1), List.of(1)));
        assertEquals(200, controller.getResult("quiz-1").getStatusCode().value());
    }

    private QuizSubmitted submission(Difficulty difficulty, List<Integer> userAnswers, List<Integer> correctAnswers) {
        return submission("quiz-1", difficulty, userAnswers, correctAnswers);
    }

    private QuizSubmitted submission(
            String quizId,
            Difficulty difficulty,
            List<Integer> userAnswers,
            List<Integer> correctAnswers) {
        return new QuizSubmitted(quizId, "Science", difficulty, userAnswers.size(), userAnswers, correctAnswers);
    }
}
