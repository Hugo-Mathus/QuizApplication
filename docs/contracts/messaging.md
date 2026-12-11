# RabbitMQ messaging contract

**Owner:** Quiz Service publishes; Score Service consumes. **Broker:** RabbitMQ. **Queue:** `quiz.submissions`.

## Event

The logical event is `QuizSubmitted`. JSON is used; consumers do not depend on Java serialization.

```json
{
  "quizId":"q-123", "category":"Science", "difficulty":"MEDIUM",
  "totalQuestions":5,
  "userAnswers":[2,1,4,3,1],
  "correctAnswers":[2,3,4,3,2]
}
```

Arrays are aligned, 1-based option indices, and have exactly `totalQuestions` entries. Quiz Service derives correct indices from immutable option order; the console never supplies them. Including per-question option counts to validate bounds is proposed if the current event shape cannot validate them; this requires approval.

## Publish and consume behavior

Quiz Service publishes only after completion. A publish is successful only after broker confirmation and routability; only then may the session become Submitted. A lost confirmation may result in duplicate events. Score Service validates the event, checks `saveIfAbsent` by quiz ID, calculates using the selected Strategy, stores the result atomically, and acknowledges after storage or an existing result is confirmed. Invalid messages are rejected without requeue. Unexpected failures are not acknowledged as success; bounded/no automatic requeue is a documented operational tradeoff, not new infrastructure.

## Validation and tests

Reject missing/blank ID, invalid difficulty, nonpositive or mismatched counts, invalid array lengths, and invalid answer indices. Test publish confirmation/routability, broker failure preserving Completed state, duplicate events, invalid-event rejection, acknowledgement timing, both question types, and result retrieval. Map to AC-26–AC-48 and AC-49–AC-59.
