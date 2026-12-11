# Console Facade contract

**Owner:** console-app. **Pattern:** Facade.

## Types and signatures

```text
ConsoleApplication.run(): void
QuizFacade
  createQuiz(amount: int, category: String, difficulty: Difficulty): String
  getCurrentQuestion(quizId: String): QuestionView
  submitAnswer(quizId: String, answer: int): boolean
  submitQuiz(quizId: String): void
  getResults(quizId: String): QuizResult
QuizClient  // owns Quiz Service HTTP/JSON
ScoreClient // owns Score Service HTTP/JSON
QuestionView { questionNumber, totalQuestions, text, options }
```

The facade delegates to clients and handles polling; clients handle HTTP/JSON. `submitAnswer` returns `true` when complete and `false` when more questions remain. `QuestionView` never contains a correct answer. The console owns menus, input parsing, display, automatic final submission, and retry/exit choices; it does not score or store answers/correct answers.

Errors are translated into user-actionable outcomes without silently retrying submission. Result polling uses the approved provisional 1-second interval and 10-second total deadline. Retrieval retry never resubmits.

## Tests

Mock both clients to test delegation, view redaction, completion boolean, automatic final submit, invalid input reprompt, submit retry/exit, polling success/pending/timeout, and service failure. Map to AC-14–AC-15, AC-19–AC-22, AC-26, AC-30–AC-35, AC-49–AC-61.
