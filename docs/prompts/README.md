# Staged implementation prompt plan

This is a plan, not an execution log. No implementation prompt has been run. Each stage must use only the relevant approved UML, contract, and acceptance criteria, keep changes reviewable, and stop for a student checkpoint.

Every prompt should repeat these restrictions: Java/Maven/Spring Boot/RabbitMQ only as already approved; no new patterns, services, frameworks, dependencies, shared Java service model, database, gateway, discovery, outbox, relay, monitoring, authentication, GUI, history, or old implementation; preserve UML unless approval is given; keep data ownership at the service boundary; write tests first or alongside the smallest change; do not claim unrun tests.

## Stages

1. **Domain Factory/Builder.** Use the Factory/Builder contract and class UML. Implement immutable questions, `Quiz`, `QuizBuilder`, validation, factories, and unit tests. Review object invariants and AC-01–AC-13.
2. **Iterator/State.** Use the State/Iterator contract and relevant sequence UML. Implement session transitions, forward-only iteration, answer validation, and unit tests. Review AC-16–AC-25 and AC-27–AC-32.
3. **Adapter.** Use the Adapter contract and external API evidence. Implement the HTTP client boundary, response conversion, decoding, and failure handling. Verify actual Open Trivia Database semantics before coding. Review AC-01, AC-06–AC-08, AC-11–AC-13.
4. **Quiz service/store/REST.** Use component, class, create-quiz, answer-question, and submit-quiz UML plus Factory/Builder, Adapter, and State/Iterator contracts. Implement session storage, controllers, DTOs, and endpoint behavior. Review REST status codes and AC-01–AC-35.
5. **Scoring Strategy/store.** Use the Strategy contract and class/sequence UML. Implement scoring, result DTO/store, duplicate-safe save, and result REST endpoint. Review AC-36–AC-52.
6. **RabbitMQ integration.** Use component, submit-quiz, calculate-score UML and messaging contract. Implement publisher/listener, confirmation/routability behavior, validation, acknowledgement, and duplicate handling. Review AC-26–AC-48 and broker failure tests.
7. **Console Facade/client.** Use Facade contract and view-results UML. Implement HTTP clients, facade, console input/display, automatic submission, bounded polling, and retry/exit. Review AC-14–AC-35 and AC-49–AC-61.
8. **End-to-end validation.** Run only tests and local checks that the project actually provides. Validate service boundaries, JSON examples, mixed question types, broker flow, duplicate delivery, and failure paths. Update prompt/context for observed failures; do not broaden scope.
9. **Refactor.** Use [refactoring.md](../refactoring.md). Make only evidence-based changes that improve clarity, responsibility separation, duplication, or testability without adding patterns or behavior. Record before/after, rationale, tests, and UML impact; review with the student.

## Checkpoint rule

After each stage, report files changed, tests actually run and their results, acceptance criteria covered, unresolved decisions, and whether the next stage is approved. If UML conflicts with a contract, stop and ask for approval instead of silently rewriting either artifact.

## Unapproved prompt fragments

No individual implementation prompt is approved in this document. The numbered stage descriptions are planning notes only and must be expanded into a stage-specific prompt after the preceding checkpoint.
