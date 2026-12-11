package com.hugomathus.quizservice.application;

import com.hugomathus.quizservice.messaging.QuizSubmitted;
import com.hugomathus.quizservice.provider.QuestionProvider;
import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.quiz.Difficulty;
import com.hugomathus.quizservice.quiz.Quiz;
import com.hugomathus.quizservice.quiz.QuizBuilder;
import com.hugomathus.quizservice.session.CompletedState;
import com.hugomathus.quizservice.session.InProgressState;
import com.hugomathus.quizservice.session.QuizSession;
import com.hugomathus.quizservice.session.SubmittedState;

import java.util.ArrayList;
import java.util.List;

public final class QuizService {

    private final QuestionProvider questionProvider;
    private final QuizSessionStore sessionStore;
    private final QuizPublisher publisher;

    public QuizService(
            QuestionProvider questionProvider,
            QuizSessionStore sessionStore,
            QuizPublisher publisher) {
        if (questionProvider == null || sessionStore == null || publisher == null) {
            throw new IllegalArgumentException("Quiz Service collaborators must not be null");
        }
        this.questionProvider = questionProvider;
        this.sessionStore = sessionStore;
        this.publisher = publisher;
    }

    public String createQuiz(int amount, String category, Difficulty difficulty) {
        List<Question> questions = questionProvider.getQuestions(amount, category, difficulty);
        Quiz quiz = new QuizBuilder()
                .setNumberOfQuestions(amount)
                .setCategory(category)
                .setDifficulty(difficulty)
                .setQuestions(questions)
                .build();

        QuizSession session = new QuizSession(quiz);
        session.start();
        sessionStore.save(session);
        return quiz.getId();
    }

    public QuestionView getCurrentQuestion(String quizId) {
        QuizSession session = findSession(quizId);
        if (!(session.getState() instanceof InProgressState)) {
            throw new IllegalStateException("Quiz is not in progress");
        }
        return toQuestionView(session);
    }

    public boolean submitAnswer(String quizId, int answer) {
        QuizSession session = findSession(quizId);
        session.submitAnswer(answer);
        return session.getState() instanceof CompletedState;
    }

    public void submitQuiz(String quizId) {
        QuizSession session = findSession(quizId);
        synchronized (session) {
            if (session.getState() instanceof SubmittedState) {
                throw new IllegalStateException("Quiz has already been submitted");
            }
            if (!(session.getState() instanceof CompletedState)) {
                throw new IllegalStateException("Quiz is not complete");
            }

            QuizSubmitted submission = createSubmission(session);
            try {
                publisher.publish(submission);
            } catch (RuntimeException exception) {
                throw new QuizPublicationException(exception);
            }
            session.submit();
        }
    }

    private QuizSession findSession(String quizId) {
        QuizSession session = sessionStore.findById(quizId);
        if (session == null) {
            throw new QuizNotFoundException(quizId);
        }
        return session;
    }

    private QuestionView toQuestionView(QuizSession session) {
        Question question = session.getCurrentQuestion();
        return new QuestionView(
                session.getCurrentQuestionNumber(),
                session.getQuiz().getNumberOfQuestions(),
                question.getText(),
                question.getOptions());
    }

    private QuizSubmitted createSubmission(QuizSession session) {
        Quiz quiz = session.getQuiz();
        List<Integer> correctAnswers = new ArrayList<>();
        for (Question question : quiz.getQuestions()) {
            correctAnswers.add(question.getOptions().indexOf(question.getCorrectAnswer()) + 1);
        }
        return new QuizSubmitted(
                quiz.getId(),
                quiz.getCategory(),
                quiz.getDifficulty(),
                quiz.getNumberOfQuestions(),
                session.getAnswers(),
                correctAnswers);
    }
}
