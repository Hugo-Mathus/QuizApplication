# Trivia API Adapter contract

**Owner:** quiz-service. **Pattern:** Adapter.

## Types and signatures

```text
QuestionProvider
  getQuestions(amount: int, category: String, difficulty: Difficulty): List<Question>
TriviaAPIClient
  fetchQuestions(amount: int, category: String, difficulty: Difficulty): List<TriviaQuestion>
TriviaAPIAdapter implements QuestionProvider
TriviaQuestion { type, category, difficulty, question, correctAnswer, incorrectAnswers }
```

The client owns HTTPS/JSON transport. The adapter owns conversion, decoding text and answers, choosing `MultipleChoiceFactory` or `TrueFalseFactory`, and preserving correct-answer alignment with displayed options. Any Category sends no category filter. Type filtering is omitted so both supported types may appear. Actual Open Trivia Database category IDs and response semantics must be verified before implementation; no category mapping is invented here.

## Contract behavior

Inputs must request 1–10 questions and use a valid category/difficulty. The returned list must contain exactly the requested count, or the operation fails; no session may be created on failure. Unsupported types, malformed responses, transport failures, decoding failures, or insufficient results are errors. The adapter returns internal immutable question objects and never exposes external DTOs to other components.

## Tests

Mock the client for successful mixed types, decoding, correct-answer alignment, Any Category, insufficient results, unsupported type, malformed response, and provider failure. Map to AC-01, AC-06, AC-07, AC-08, AC-11, AC-12, AC-13, AC-14, AC-15.
