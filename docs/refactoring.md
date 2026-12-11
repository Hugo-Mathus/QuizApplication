# Refactoring record and future template

This document records actual refactoring evidence after implementation. The entry below is limited to a behavior-preserving responsibility clarification.

## 2026-12-11 — Clarify current-question view construction

- **Stage/baseline:** Stage 13, after the Stage 12 validation baseline.
- **Files/classes changed:** `QuizSession`, `QuizService`.
- **Before:** `QuizService` calculated the current question number from the session’s answer list and assembled the `QuestionView` inline while retrieving the current question multiple times.
- **After:** `QuizSession` exposes `getCurrentQuestionNumber()`, and `QuizService.toQuestionView()` owns the conversion from a session’s current question to the redacted view.
- **Reason:** The session owns answer position; the service owns the REST-facing view. The change removes repeated access and makes each responsibility easier to explain and test.
- **Pattern impact:** Factory Method, Builder, Adapter, Facade, Strategy, State, and Iterator remain unchanged and identifiable.
- **Architecture impact:** No change to the three components, service boundaries, data ownership, REST flow, or RabbitMQ flow.
- **Behavior impact:** None intended. Question numbering, redaction, and answer progression remain unchanged.
- **Tests run:** `mvn test`; `mvn package -DskipTests` on 2026-12-11.
- **Acceptance criteria checked:** AC-14–AC-21, AC-23–AC-25, with the full automated suite passing.
- **UML/contracts impact:** None.
- **Follow-up:** Perform final live-process validation when RabbitMQ is available.

## Refactoring entry

### [Date] — [Short title]

- **Stage/baseline:**
- **Files/classes changed:**
- **Before:** What was difficult to read, test, maintain, or explain?
- **After:** What responsibility or dependency became clearer?
- **Reason:** Which requirement, acceptance criterion, defect, or review finding justified the change?
- **Pattern impact:** Confirm that the seven approved patterns remain identifiable; note any pattern whose role changed.
- **Architecture impact:** Confirm the three components, service boundaries, data ownership, REST flow, and RabbitMQ flow remain unchanged unless separately approved.
- **Behavior impact:** List behavior intentionally unchanged and any approved behavior change.
- **Tests run:** Exact commands and date; never record tests that were not run.
- **Acceptance criteria checked:** IDs and evidence.
- **UML/contracts impact:** None, or identify the artifact and obtain approval before changing it.
- **Follow-up:**

## Refactoring checklist

- [ ] The change removes duplication or clarifies responsibility.
- [ ] No unnecessary class, framework, dependency, or design pattern was added.
- [ ] Public behavior and wire contracts remain compatible, or approval is recorded.
- [ ] Service ownership and process boundaries remain explicit.
- [ ] Tests were run and results recorded accurately.
- [ ] Clean Code rationale is understandable to a student reviewer.
- [ ] No crash-recovery guarantees were implied for in-memory storage.
