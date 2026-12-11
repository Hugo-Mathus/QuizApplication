package com.hugomathus.scoreservice.application;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/results")
public final class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        if (scoreService == null) {
            throw new IllegalArgumentException("Score Service must not be null");
        }
        this.scoreService = scoreService;
    }

    @GetMapping("/{quizId}")
    public ResponseEntity<QuizResult> getResult(@PathVariable String quizId) {
        QuizResult result = scoreService.findResult(quizId);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Void> handleInvalidRequest() {
        return ResponseEntity.badRequest().build();
    }
}
