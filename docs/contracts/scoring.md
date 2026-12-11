# Scoring Strategy contract

**Owner:** score-service. **Pattern:** Strategy.

## Types and signatures

```text
ScoringStrategy
  calculateScore(correctAnswers: int, totalQuestions: int): int
  calculateMaxScore(totalQuestions: int): int
StandardScoring implements ScoringStrategy
WeightedScoring(weight: int) implements ScoringStrategy
ScoreService
  calculateResult(submission: QuizSubmitted): QuizResult
  selectStrategy(difficulty: Difficulty): ScoringStrategy
QuizResult { quizId, category, difficulty, totalQuestions, correctAnswers,
  incorrectAnswers, pointsEarned, maxPoints, accuracy, scoringMethod }
```

EASY selects StandardScoring with one point per correct answer. MEDIUM and HARD select WeightedScoring with weights 2 and 3. Accuracy is `correct / total * 100`; points do not affect accuracy. Strategy selection is per operation; no mutable shared strategy field. Inputs are nonnegative, total is positive, correct is within total, and difficulty is valid. Invalid submissions are rejected.

`QuizResultStore.saveIfAbsent` is atomic by quiz ID. Duplicate events may calculate more than once concurrently, but only one result persists. Listener acknowledgement occurs after save or an existing result is confirmed.

## Tests

Test all strategies, weights, zero/all-correct cases, accuracy independent of weight, difficulty selection, malformed and duplicate submissions, atomic save, and both question types. Map to AC-36–AC-48 and AC-49–AC-52.
