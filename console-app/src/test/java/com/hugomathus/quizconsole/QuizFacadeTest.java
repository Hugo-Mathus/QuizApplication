package com.hugomathus.quizconsole;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizFacadeTest {

    @Test
    void delegatesQuizOperationsAndPollsUntilResultIsReady() {
        FakeQuizClient quizClient = new FakeQuizClient();
        FakeScoreClient scoreClient = new FakeScoreClient();
        QuizFacade facade = new QuizFacade(quizClient, scoreClient, Duration.ZERO, Duration.ofMillis(100));

        String quizId = facade.createQuiz(1, "Science", Difficulty.EASY);
        assertEquals("quiz-1", quizId);
        assertEquals(1, facade.getCurrentQuestion(quizId).questionNumber());
        assertTrue(facade.submitAnswer(quizId, 2));
        facade.submitQuiz(quizId);
        QuizResult result = facade.getResults(quizId);

        assertEquals("quiz-1", result.quizId());
        assertEquals(2, scoreClient.pollCount);
        assertTrue(quizClient.submitted);
    }

    @Test
    void stopsPollingAtTimeout() {
        FakeScoreClient scoreClient = new FakeScoreClient();
        scoreClient.alwaysPending = true;
        QuizFacade facade = new QuizFacade(
                new FakeQuizClient(), scoreClient, Duration.ZERO, Duration.ofMillis(2));

        assertThrows(ResultTimeoutException.class, () -> facade.getResults("quiz-1"));
    }

    private static final class FakeQuizClient extends QuizClient {
        private boolean submitted;

        private FakeQuizClient() {
            super("http://fake");
        }

        @Override
        public String createQuiz(int amount, String category, Difficulty difficulty) {
            return "quiz-1";
        }

        @Override
        public QuestionView getCurrentQuestion(String quizId) {
            return new QuestionView(1, 1, "Question", List.of("A", "B"));
        }

        @Override
        public boolean submitAnswer(String quizId, int answer) {
            return true;
        }

        @Override
        public void submitQuiz(String quizId) {
            submitted = true;
        }
    }

    private static final class FakeScoreClient extends ScoreClient {
        private int pollCount;
        private boolean alwaysPending;

        private FakeScoreClient() {
            super("http://fake");
        }

        @Override
        public QuizResult getResults(String quizId) {
            pollCount++;
            if (alwaysPending || pollCount == 1) {
                throw new ResultNotReadyException();
            }
            return new QuizResult(quizId, "Science", Difficulty.EASY, 1, 1, 0, 1, 1, 100.0, "StandardScoring");
        }
    }
}
