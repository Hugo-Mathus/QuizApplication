# Stage 12 validation report

**Date:** 2026-12-11  
**Stage:** System validation

## Automated results

Command executed:

```text
mvn test
```

Result:

```text
BUILD SUCCESS
console-app:   3 tests passed
quiz-service: 44 tests passed
score-service: 13 tests passed
Total:         60 tests passed
Failures:      0
Errors:        0
Skipped:       0
```

`git diff --check` also passed for the Stage 12 changes.

## Coverage status

All 61 acceptance-criteria IDs are present in [acceptance-criteria.md](acceptance-criteria.md). The current automated tests cover the implemented domain, adapter, session, scoring, messaging-boundary, service, client, and facade behavior. The criteria are not all claimed as end-to-end verified.

## Distributed validation limitations

- At the Stage 12 baseline, neither backend had a Spring Boot entry point.
- No live RabbitMQ broker was available or contacted. RabbitMQ publisher tests use mocked confirmation and routability outcomes.
- No live Open Trivia Database request was made during automated validation. Adapter tests use deterministic local responses.
- No complete console → Quiz Service → RabbitMQ → Score Service → console workflow has been executed.
- REST controller mappings and client JSON shapes are unit-tested, but no live HTTP integration test connects the separate services.

## Warnings

Maven reports the Java compiler warning that `--release 22` is preferable to separate `-source 22` and `-target 22` options. This does not currently fail the build. RabbitMQ unit tests also report a no-operation SLF4J binding; this does not affect test results.

## Stage 14 live validation

On 2026-12-11, `mvn -B verify` built all three modules and passed 60 tests (3 console, 44 quiz, 13 score) with zero failures, errors, or skips. Both Spring Boot services ran independently against local RabbitMQ 4.4.1. Starting them revealed missing Spring component wiring, a logging dependency conflict, and a queue declaration rejected by the broker. The startup fixes register the application objects, align dependencies using the Spring Boot BOM, and declare `quiz.submissions` durable on both sides. Quiz sessions and results still live only in process memory.

| Check | Observed result |
|---|---|
| Create a one-question Medium quiz with Any Category | Quiz Service fetched a live Open Trivia Database question and returned HTTP 201. |
| Fetch the current question | The response contained exactly the question number, total, text, and options. |
| Submit before answering | Quiz Service returned HTTP 409. |
| Fetch a result before submission | Score Service returned HTTP 404. |
| Send answer 0 | Quiz Service returned HTTP 400 and the same question remained current. |
| Answer correctly and submit | The answer response reported completion. Submission returned HTTP 202. |
| Retrieve the result after RabbitMQ delivery | Score Service returned HTTP 200 with the same quiz ID, 2/2 points, and 100% accuracy. |
| Resubmit that quiz | Quiz Service returned HTTP 409. |
| Play through the real console | The console rejected 0, accepted a valid option, submitted automatically, displayed the score summary, and exited on request. The selected answer scored 0/2 in this run. |

## Course requirement cross-check

| Requirement | Evidence |
|---|---|
| PR-01, PR-07, PR-08, PR-09 | The live workflow exercised three processes, the public API, the project's REST endpoints, and RabbitMQ. |
| PR-02 | Factory Method, Builder, Adapter, State, and Iterator are implemented in Quiz Service. Strategy is in Score Service. Facade is in the console. |
| PR-03, PR-04, PR-05, PR-06 | The [component diagram](uml/component.puml), [requirements](requirements.md), and [contracts](contracts/) describe boundaries, flow, ownership, and rationale. |
| PR-10 | The [refactoring record](refactoring.md) documents the before/after change to question numbering. |
| PR-11 | The [five-minute recording guide](video-presentation.md) is ready. The recording and duration check are pending. |

## Remaining acceptance and design gaps

- All 61 criteria are documented. This run exercised a one-question Medium flow and the failure paths listed above. Live tests still need broader input, broker outage and recovery, duplicate broker delivery, malformed messages, and slow or unavailable Score Service.
- AC-04, AC-06, AC-07, and AC-11. Any Category worked in the live check. Console tests verify that unlisted choices reprompt and that menu option 0 sends Any Category. The planned distinct upstream failure and insufficient-question responses remain open.
- AC-25. The current answer request carries only `answer`. The proposed `questionNumber` check needs a contract decision because an old request can otherwise apply to the next question.
- AC-42. Full per-question bounds validation would require the event to carry additional information. Score Service currently checks positive indices and answer array lengths.
- AC-53, AC-57, AC-59. The facade stops starting new polls at its deadline, but an in-flight Score Service request can exceed it. The console currently exits on retrieval failure or timeout. Category and difficulty are present in the result payload and omitted from the console summary.
- The overall class diagram routes retrieval through Score Service, matching the code. The view-results sequence still shows direct controller-to-store access. Update that sequence and replace the state and deployment placeholders with QuizApplication diagrams after student approval.
