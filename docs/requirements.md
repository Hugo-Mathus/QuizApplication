# Requirements and approved design decisions

## Source and status

This document records the requirements supplied in the Codex handoff. A requirement describes what the project must demonstrate or do. An approved decision records the currently selected design. Provisional items and conflicts remain visible for student approval.

## Professor requirements

| ID | Requirement | Documentation evidence |
|---|---|---|
| PR-01 | Build a distributed application. | Three-process architecture and service contracts. |
| PR-02 | Use at least seven design patterns. | Factory Method, Builder, Adapter, Facade, Strategy, State, Iterator. |
| PR-03 | Show service/component boundaries. | Component/data ownership sections and REST/messaging contracts. |
| PR-04 | Explain communication flow. | Use cases, sequence references, REST and RabbitMQ contracts. |
| PR-05 | Explain data responsibilities. | Requirements architecture section and messaging contract. |
| PR-06 | Explain why the architecture was selected. | Rationale below. |
| PR-07 | Call an open public API. | Quiz Service calls Open Trivia Database. |
| PR-08 | Create at least one REST API. | Quiz Service and Score Service REST endpoints. |
| PR-09 | Use Apache Kafka or RabbitMQ. | RabbitMQ queue `quiz.submissions`. |
| PR-10 | Refactor and explain cleaner separation and maintainability. | [Refactoring template](refactoring.md), to be completed after implementation. |
| PR-11 | Create a 5–10 minute video focused on the code implementation. | Video outline in [README](../README.md); evidence is future work. |

## Approved functional scope

The console user chooses 1–10 questions, a category (including Any Category), and Easy, Medium, or Hard difficulty. Questions may be multiple choice or true/false; both are supported but neither is guaranteed in every quiz. Multiple-choice questions have four distinct numbered options. True/false questions have two numbered options.

The quiz is forward-only. Every question requires a valid answer. Invalid input leaves the current question unchanged. Recorded answers cannot be changed, no correctness feedback is shown during the quiz, and submission starts automatically after the final valid answer. A submission failure offers retry or exit without losing answers while the service remains running. Scoring is asynchronous; the console retrieves the result with a bounded timeout and displays only the summary. The user may start another quiz or exit.

There is no quiz history, authentication, GUI, or persistent database. In-memory sessions and results disappear when their service restarts.

## Architecture and ownership

- `console-app`: menu/input, display, retry/exit behavior, `QuizFacade`, `QuizClient`, `ScoreClient`; never owns correct answers or performs scoring.
- `quiz-service`: quiz IDs, configuration, questions/options/correct answers, recorded answers, session state, session store, external API adapter, and submission publisher.
- `score-service`: RabbitMQ listener, duplicate-safe result store, scoring strategies, and result REST endpoint; never reads Quiz Service storage directly.
- Open Trivia Database: external question source called only by Quiz Service.
- RabbitMQ: asynchronous transport for `QuizSubmitted` on `quiz.submissions`.

REST is synchronous HTTP/JSON. Broker processing is asynchronous. Publishing is reported successful only after confirmation and routability are confirmed. Duplicate delivery is possible; in-memory storage does not promise crash recovery.

## Why this architecture

The three components make the distributed boundary, synchronous request flow, and asynchronous scoring flow visible for the course requirements. Keeping question ownership in Quiz Service prevents the console from seeing answers. Keeping scoring ownership in Score Service demonstrates an independent consumer and isolates scoring policy. RabbitMQ decouples submission from calculation, while REST keeps interactive console operations simple. In-memory stores and a small number of classes keep the student-authored implementation explainable and aligned with the approved scope.

## Approved pattern traceability

| Pattern | Component | Responsibility |
|---|---|---|
| Factory Method | quiz-service | Create multiple-choice and true/false `Question` products. |
| Builder | quiz-service | Validate and construct immutable `Quiz` objects. |
| Adapter | quiz-service | Convert Open Trivia Database responses to internal questions. |
| Facade | console-app | Present one console-facing operation boundary over clients. |
| Strategy | score-service | Select scoring rules by difficulty. |
| State | quiz-service | Control legal session transitions and operations. |
| Iterator | quiz-service | Traverse questions without exposing collection representation. |

These are the seven approved GoF patterns. Supporting classes are not additional patterns.

## Constraints

Do not add patterns, frameworks, dependencies, gateways, discovery, outbox/relay infrastructure, monitoring, shared databases, authentication, GUI, history, or production crash-recovery behavior. Do not reuse the prior distributed implementation. Do not alter UML without approval. Keep local DTO/wire representations minimally duplicated and avoid a shared Java dependency between services.

## Traceability

Use cases and acceptance criteria are in [use-cases.md](use-cases.md) and [acceptance-criteria.md](acceptance-criteria.md). Contract-level traceability appears in each file under [contracts](contracts/). The staged implementation plan is [prompts/README.md](prompts/README.md).

## Open items and evidence limits

1. The checkout contains no `docs/uml/` files, so consistency with actual PlantUML could not be verified. Before implementation, restore or attach the expected UML and compare signatures.
2. `QuizResult` must explicitly include category and difficulty because the displayed example requires them; this documentation treats them as required result fields pending UML confirmation.
3. The answer request should include `questionNumber` to prevent a stale repeated request from being applied to the next question. This is a proposed contract safeguard, not an approved UML change.
4. Score Service’s `404` cannot distinguish pending from unknown using only its result store. The console therefore polls only for a known submitted ID and uses a proposed 1-second interval with a 10-second total deadline.
5. Message validation needs enough information to validate answer bounds. The preferred proposal is to include aligned option counts, but this is pending approval and is not silently treated as a new approved scope item.
6. Iterator exhaustion is proposed to throw `NoSuchElementException`.
