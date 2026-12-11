# REST/HTTP contract

HTTP/JSON is synchronous. DTOs are local to each process; no shared Java model is required.

## Quiz Service

`POST /api/quizzes` accepts `{ "amount": 5, "category": "Science", "difficulty": "MEDIUM" }`. On success: `201 Created`, `{ "quizId": "..." }`. Invalid configuration: `400`. Provider failure: proposed `502 Bad Gateway`. Insufficient questions: distinct error response (status to confirm before implementation). No invalid session is stored.

`GET /api/quizzes/{quizId}/question` returns `200` with `{ "questionNumber": 1, "totalQuestions": 5, "text": "...", "options": ["...", "..."] }`. It never returns the correct answer. Unknown ID: `404`; wrong state: `409`.

`POST /api/quizzes/{quizId}/answers` accepts `{ "answer": 3, "questionNumber": 1 }` and returns `200 { "complete": false }` or `true`. `400` means invalid answer; `409` means wrong state. `questionNumber` is a proposed safeguard against stale repeated requests and requires approval/diagram alignment.

`POST /api/quizzes/{quizId}/submit` returns `202 Accepted` only after confirmed and routable broker publication. Incomplete/already submitted: `409`; broker failure: `503`. Failure preserves Completed state and answers. Per-session coordination prevents duplicate successful submissions; ambiguous delivery is deduplicated downstream by quiz ID. No outbox is introduced.

## Score Service

`GET /api/results/{quizId}` returns `200` with a result or `404` when absent. It accepts no correct-answer or scoring input. For a known submitted ID, the console interprets `404` as pending while polling; an unknown ID produces the same wire status. Other failures offer retry/exit.

## Result example

```json
{
  "quizId":"q-123", "category":"Science", "difficulty":"MEDIUM",
  "totalQuestions":5, "correctAnswers":4, "incorrectAnswers":1,
  "pointsEarned":8, "maxPoints":10, "accuracy":80.0,
  "scoringMethod":"WeightedScoring(2)"
}
```

## Cross-cutting rules and tests

Validate IDs, enum values, counts, answer ranges, and state before mutation. Test status codes, redaction, malformed JSON, unknown IDs, concurrent submit, broker failure preservation, polling deadline, and retry behavior. Map to AC-01–AC-13, AC-17–AC-21, AC-26–AC-35, AC-49–AC-61.
