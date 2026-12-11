package com.hugomathus.quizservice.session;

import com.hugomathus.quizservice.iterator.QuestionIterator;
import com.hugomathus.quizservice.question.Question;
import com.hugomathus.quizservice.quiz.Quiz;

import java.util.ArrayList;
import java.util.List;

public final class QuizSession {

    private final Quiz quiz;
    private QuizState state;
    private final List<Integer> answers;
    private QuestionIterator iterator;
    private Question currentQuestion;

    public QuizSession(Quiz quiz) {
        if (quiz == null) {
            throw new IllegalArgumentException("Quiz must not be null");
        }
        this.quiz = quiz;
        this.state = new CreatedState();
        this.answers = new ArrayList<>();
    }

    public void start() {
        state.start(this);
    }

    public void submitAnswer(int answer) {
        state.submitAnswer(this, answer);
    }

    public void submit() {
        state.submit(this);
    }

    public void setState(QuizState state) {
        if (state == null) {
            throw new IllegalArgumentException("State must not be null");
        }
        this.state = state;
    }

    public QuizState getState() {
        return state;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public Question getCurrentQuestion() {
        if (currentQuestion == null) {
            throw new IllegalStateException("Quiz has not started");
        }
        return currentQuestion;
    }

    public int getCurrentQuestionNumber() {
        return answers.size() + 1;
    }

    void initialize() {
        iterator = quiz.createIterator();
        if (!iterator.hasNext()) {
            throw new IllegalStateException("Quiz has no questions");
        }
        currentQuestion = iterator.next();
    }

    void validateAnswer(int answer) {
        if (answer < 1 || answer > currentQuestion.getOptions().size()) {
            throw new IllegalArgumentException("Answer must identify a displayed option");
        }
    }

    void recordAnswer(int answer) {
        answers.add(answer);
    }

    boolean hasNextQuestion() {
        return iterator.hasNext();
    }

    void advanceQuestion() {
        currentQuestion = iterator.next();
    }

    public List<Integer> getAnswers() {
        return List.copyOf(answers);
    }
}
