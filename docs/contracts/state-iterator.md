# State and Iterator contract

**Owner:** quiz-service. **Patterns:** State and Iterator.

## Types and signatures

```text
QuizSession
  start(): void
  submitAnswer(answer: int): void
  submit(): void
  setState(QuizState): void
  getState(): QuizState
  getCurrentQuestion(): Question
  advanceQuestion(): void

QuizState { start(session); submitAnswer(session, answer); submit(session) }
CreatedState | InProgressState | CompletedState | SubmittedState
QuestionIterator { hasNext(): boolean; next(): Question }
QuizIterator(list: List<Question>, position: int)
QuestionCollection { createIterator(): QuestionIterator }
```

`Quiz` is the aggregate implementing `QuestionCollection`. A session owns its iterator, answers, current question, and state. `start` transitions Created → InProgress and initializes the current question. A valid answer records once and advances; the final valid answer transitions to Completed. Successful confirmed publication transitions Completed → Submitted. Publication failure leaves Completed. Disallowed operations are rejected. Submission is coordinated per session; duplicate successful submissions are rejected.

The iterator is forward-only and has no reset, previous, or skip. It retains current-question behavior through the session. Proposed exhaustion behavior is `NoSuchElementException`; confirm before implementation.

## Invariants and tests

Answer count never exceeds question count; invalid answer indices do not mutate state or position; recorded answers cannot change. Test transitions, invalid operations, final-answer completion, failed publication preservation, duplicate submit, iterator order, `hasNext`, and exhaustion. Map to AC-16–AC-35.
