# QuizApplication

Documentation-first design for the CS-3560 Object-Oriented Programming final project.

## Status

The approved scope, UML inventory, requirements, use cases, acceptance criteria, contracts, staged implementation prompts, and refactoring template are documented. Java implementation has not started. No build or run command is claimed because the workspace currently contains no application source or build files.

## Documentation

- [Requirements](docs/requirements.md)
- [Use cases](docs/use-cases.md)
- [Acceptance criteria](docs/acceptance-criteria.md)
- [Contracts](docs/contracts/)
- [Staged prompt plan](docs/prompts/README.md)
- [Refactoring record/template](docs/refactoring.md)
- [Validation report](docs/validation.md)

## Architecture

The planned system has three components: `console-app`, `quiz-service`, and `score-service`. Quiz Service calls Open Trivia Database; Console and the services communicate over HTTP/JSON; Quiz Service publishes `QuizSubmitted` through RabbitMQ to Score Service. Storage is in memory.

## Video outline (after implementation)

Plan 5–10 minutes: problem and flow; component boundaries and data ownership; a short implementation walkthrough; the seven GoF patterns; REST and RabbitMQ communication; tests and refactoring evidence.

## Review status

The handoff names expected UML files, but this checkout contains no `docs/uml/` directory. Contracts therefore follow the handoff’s approved design and identify any provisional decisions for review before implementation.
