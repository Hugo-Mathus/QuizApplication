package com.hugomathus.quizservice.application;

import com.hugomathus.quizservice.quiz.Difficulty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quizzes")
public final class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        if (quizService == null) {
            throw new IllegalArgumentException("Quiz Service must not be null");
        }
        this.quizService = quizService;
    }

    @PostMapping
    public ResponseEntity<QuizCreatedResponse> createQuiz(@RequestBody CreateQuizRequest request) {
        String quizId = quizService.createQuiz(request.amount(), request.category(), request.difficulty());
        return ResponseEntity.status(HttpStatus.CREATED).body(new QuizCreatedResponse(quizId));
    }

    @GetMapping("/{quizId}/question")
    public ResponseEntity<QuestionView> getCurrentQuestion(@PathVariable String quizId) {
        return ResponseEntity.ok(quizService.getCurrentQuestion(quizId));
    }

    @PostMapping("/{quizId}/answers")
    public ResponseEntity<AnswerResponse> submitAnswer(
            @PathVariable String quizId,
            @RequestBody AnswerRequest request) {
        return ResponseEntity.ok(new AnswerResponse(quizService.submitAnswer(quizId, request.answer())));
    }

    @PostMapping("/{quizId}/submit")
    public ResponseEntity<Void> submitQuiz(@PathVariable String quizId) {
        quizService.submitQuiz(quizId);
        return ResponseEntity.accepted().build();
    }

    @ExceptionHandler(QuizNotFoundException.class)
    ResponseEntity<Void> handleNotFound() {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(QuizPublicationException.class)
    ResponseEntity<Void> handlePublicationFailure() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Void> handleInvalidRequest() {
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<Void> handleInvalidState() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    public record CreateQuizRequest(int amount, String category, Difficulty difficulty) {
    }

    public record QuizCreatedResponse(String quizId) {
    }

    public record AnswerRequest(int answer) {
    }

    public record AnswerResponse(boolean complete) {
    }
}
