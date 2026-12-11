# QuizApplication final project video guide

Use the **5:00 recording** for your exact time limit. The expanded **8:30 rehearsal** follows the pasted brief and gives you extra explanations to practice. Rehearse against the timecodes and trim or hold the closing frame as needed to export exactly 5:00.

## A. Video timeline

| 5:00 recording | 8:30 rehearsal | Topic | On screen | What to explain |
|---|---|---|---|---|
| 0:00–0:20 | 0:00–0:35 | Introduction | Project title and README | A configurable Java console quiz backed by two Spring Boot services. |
| 0:20–0:50 | 0:35–1:30 | Distributed architecture | [Component diagram](uml/component.puml) | Synchronous REST and asynchronous RabbitMQ. Point to the data owner at each arrow and explain why scoring runs separately. |
| 0:50–1:25 | 1:30–2:25 | Live demo | Console with a fresh quiz | Choose one question, category 0, and Medium. Enter 0 as an invalid answer, then an actual option number. Show automatic submission and the summary. |
| 1:25–3:20 | 2:25–5:55 | Seven patterns | `QuizFacade.getResults`, `TriviaAPIAdapter.convertQuestion`, factory overrides, `QuizBuilder.build`, `InProgressState.submitAnswer`, `QuizIterator.next`, `ScoreService.selectStrategy` | Follow code in quiz order. Show one short highlight for each pattern. |
| 3:20–4:15 | 5:55–7:20 | Communication | `QuizController`, `TriviaAPIClient.fetchQuestions`, `QuizService.submitQuiz`, `RabbitQuizPublisher.publish`, listener, score controller | Trace HTTP creation, JSON submission, confirmation, independent scoring, duplicate protection, and HTTP result retrieval. |
| 4:15–4:45 | 7:20–8:10 | Tests and refactoring | Maven summary, one test, Git diff from `8d117f0` | Contrast session numbering before and after the refactor. Distinguish automated tests from the live smoke run. |
| 4:45–5:00 | 8:10–8:30 | Conclusion | Results or component diagram | Summarize the working flow and what staged development taught you. |

## B. Complete speaking script

Read the main paragraphs for 5:00. Use the marked additions in the corresponding sections for the 8:30 rehearsal. Stage directions and timestamps are silent.

### Introduction

Hi, I'm Hugo. This is QuizApplication, my CS-3560 final project. You choose the number of questions, a category, and a difficulty. The console runs the quiz, then shows points and accuracy. I built it in Java with Maven, Spring Boot, and RabbitMQ.

**Rehearsal addition.** I wanted one short user flow that I could trace through the entire implementation. A quiz starts with data from an outside API, changes as the player answers, and ends with a result calculated in another process. Those three parts gave me concrete places to apply the patterns.

### Distributed architecture

[Point across the component diagram.]

The console handles input and display. Quiz Service owns the questions, correct answers, and session. Score Service owns the result. The console uses HTTP and JSON when it needs an immediate response. When the quiz is complete, Quiz Service sends a RabbitMQ message so Score Service can grade it independently. That keeps the scoring rules separate from the quiz session.

**Rehearsal addition.** Both backends run separately and store their own data in memory. A quiz ID connects the REST request, the broker message, and the result. The console never receives the correct answer. Score Service gets enough information in the submission to calculate a result without asking Quiz Service for its session. The two backends use their own copies of the message shape. JSON is the contract between them.

### Live demo

[Enter one question, category 0, Medium. Enter 0 at the answer prompt, then select a valid option.]

I'll choose one question, Any Category, and Medium. Here's the numbered menu. When I enter zero for the answer, it asks again. Once I enter a valid option, the console submits automatically. The summary comes from Score Service. Medium gives two points for a correct answer, and accuracy is the percentage of questions I got right.

**Rehearsal addition.** The question was fetched by Quiz Service when I created the quiz. My answer is sent as the number beside the displayed option. On the final answer the server sends back a completion flag, which tells the console to submit. A result may take a moment to appear, so the console can ask Score Service again. I'll use this same path to explain where the patterns are in the code.

### Seven patterns

[Follow the prepared tabs. Switch on the pattern names.]

The **Facade** is what the console calls. `QuizFacade` delegates the two HTTP connections and handles result polling, so the console code can focus on the player.

The **Adapter** is `TriviaAPIAdapter`. It implements `QuestionProvider`, decodes text from Open Trivia Database, and turns each response into our own question type.

For **Factory Method**, both factories override `createQuestion`. `MultipleChoiceFactory` creates a multiple-choice question and `TrueFalseFactory` creates a true-or-false question. The service can work with both through `Question`.

The **Builder** collects the count, category, difficulty, and questions. `build` checks that they agree, generates an ID, and returns a quiz whose question list is protected from changes.

With **State**, `QuizSession` delegates to its current state. `InProgressState` validates an answer before recording it. The last valid answer changes the session to Completed.

The **Iterator** keeps track of which question comes next. `Quiz.createIterator` makes a fresh iterator for each traversal, and the session advances it after a valid answer.

Finally, the **Strategy** in `ScoreService` chooses one, two, or three points per correct answer based on difficulty. The result still calculates accuracy from the number correct.

**Rehearsal addition.** The Adapter deals with the outside format, and the factories enforce what valid local questions look like. For multiple choice, the adapter shuffles options while keeping the correct answer value available. Later, Quiz Service finds that value in the displayed order to build a one-based answer index. True-or-false questions instead have a fixed pair of options. The Builder turns the whole configuration into one quiz, while the mutable session keeps the player's progress. That's also the difference between State and Iterator. State decides whether this operation is allowed. Iterator knows the next position. For example, an invalid answer means the state rejects the operation before the iterator moves. In scoring, the Strategy interface gives me the same two operations for every difficulty, earned points and possible points. Both Medium and Hard use `WeightedScoring` with a different weight.

### Communication implementation

[Show controller mappings, publish checks, listener, and result endpoint.]

The console starts with `POST /api/quizzes`. Quiz Service calls the public trivia API, stores the session, and returns its ID. The question response contains the options and leaves out the correct answer.

After the final answer, Quiz Service publishes a JSON submission. It moves to Submitted only after RabbitMQ confirms and the message was routed. Score Service receives the event, compares answer indices, and stores one result per quiz ID. The console reads the summary from `GET /api/results/{quizId}` and polls if the result is still absent.

**Rehearsal addition.** Look at `submitQuiz`. The completed-state check and publication sit inside a lock for that session. If publication fails, the session stays Completed and the console can retry. The event contains the quiz ID, difficulty, and aligned user and correct answer indices. The listener passes the event into `calculateResult`. Before scoring, that method validates the payload and checks for an existing result. The store also uses `putIfAbsent`, so two deliveries cannot overwrite the first stored result. When the score endpoint returns a 404 for the ID the console just submitted, the Facade waits and tries again. The current console exits if retrieval fails or times out, so I'll show submission retry only if I'm specifically demonstrating a broker failure.

### Tests and refactoring

I tested that invalid answers leave the session in place and repeated deliveries keep one result. I also tested the live workflow with both services, RabbitMQ, and the public API. My refactor moved question numbering from Quiz Service into `QuizSession`. Now the session knows the player's position, and the service just builds the question response.

**Rehearsal addition.** This diff is from commit `8d117f0`. The old service counted the session's answers and added one in the middle of constructing a response. The new service asks for the current question number and reads the current question once. The response format stayed the same. For test evidence, the last full suite passed 62 tests. The publisher test uses a fake return from RabbitMQ. The live validation was a separate run with an actual broker.

### Conclusion

This project taught me to follow one piece of data across process boundaries. Building and checking it in stages helped me understand where each pattern fit and explain what each class does.

**Rehearsal addition.** I used AI as a development assistant and reviewed each stage against the contracts, UML, and tests. The live demo helped me catch problems the isolated tests missed, especially at startup and in broker configuration.

## C. Code walkthrough guide

Use the seven pattern highlights for the five-minute recording. The supporting rows are extra tabs for rehearsal and questions. Time estimates below apply when a row is used in the expanded walkthrough. Lines refer to the working tree reviewed for this guide.

| File and location | Method | Highlight from the code | What to say | Time |
|---|---|---|---|---|
| [ConsoleApplication.java](../console-app/src/main/java/com/hugomathus/quizconsole/ConsoleApplication.java) `console-app/src/main/java/com/hugomathus/quizconsole/ConsoleApplication.java`, line 66 | `playQuiz, readCategory (101)` | `complete = facade.submitAnswer(quizId, answer); → submitWithRetry(quizId);` | Follow the demo from menu to automatic submission. The label is shown in the menu and the selected number goes to the service. | 10 s |
| [QuizFacade.java](../console-app/src/main/java/com/hugomathus/quizconsole/QuizFacade.java) `console-app/src/main/java/com/hugomathus/quizconsole/QuizFacade.java`, line 29 | `createQuiz, getResults (45)` | `return quizClient.createQuiz(amount, category, difficulty);` | Facade gives the console one entry point. The first client writes quiz operations and the second fetches results. Match the two arrows in facade.puml. | 20 s |
| [QuizClient.java](../console-app/src/main/java/com/hugomathus/quizconsole/QuizClient.java) `console-app/src/main/java/com/hugomathus/quizconsole/QuizClient.java`, line 32 | `createQuiz, getCurrentQuestion (42), submitAnswer (51), submitQuiz (61)` | `send("POST", "/api/quizzes", body, 201)` | Point out the JSON crossing the process boundary. | 8 s |
| [QuizController.java](../quiz-service/src/main/java/com/hugomathus/quizservice/application/QuizController.java) `quiz-service/src/main/java/com/hugomathus/quizservice/application/QuizController.java`, line 28 | `createQuiz, submitAnswer (39), submitQuiz (46), handlePublicationFailure` | `return ResponseEntity.accepted().build();` | Circle the route annotations. HTTP 202 means accepted for scoring. Failure to publish maps to 503. | 12 s |
| [TriviaAPIClient.java](../quiz-service/src/main/java/com/hugomathus/quizservice/provider/TriviaAPIClient.java) `quiz-service/src/main/java/com/hugomathus/quizservice/provider/TriviaAPIClient.java`, line 36 | `fetchQuestions, buildRequestUrl (58), parseResponse (72)` | `&encode=url3986` | Show the actual public GET, numeric category when selected, and response_code checks. Any Category omits the category filter. | 12 s |
| [TriviaAPIAdapter.java](../quiz-service/src/main/java/com/hugomathus/quizservice/provider/TriviaAPIAdapter.java) `quiz-service/src/main/java/com/hugomathus/quizservice/provider/TriviaAPIAdapter.java`, line 54 | `convertQuestion, getQuestions (31)` | `return multipleChoiceFactory.createQuestion(text, options, correctAnswer);` | Adapter implements QuestionProvider and translates TriviaQuestion into Question. Match the interface implementation and client composition in adapter.puml. | 18 s |
| [QuestionFactory.java](../quiz-service/src/main/java/com/hugomathus/quizservice/question/QuestionFactory.java) `quiz-service/src/main/java/com/hugomathus/quizservice/question/QuestionFactory.java`, line 7 | `createQuestion` | `public abstract Question createQuestion(...)` | Factory Method gives both concrete creators the same creation operation. Match the inheritance in factory-method.puml. | 8 s |
| [MultipleChoiceFactory.java](../quiz-service/src/main/java/com/hugomathus/quizservice/question/MultipleChoiceFactory.java) `quiz-service/src/main/java/com/hugomathus/quizservice/question/MultipleChoiceFactory.java`, line 8 | `createQuestion` | `return new MultipleChoiceQuestion(text, options, correctAnswer);` | The override picks a concrete product. Its constructor enforces the four-option invariant. | 7 s |
| [TrueFalseFactory.java](../quiz-service/src/main/java/com/hugomathus/quizservice/question/TrueFalseFactory.java) `quiz-service/src/main/java/com/hugomathus/quizservice/question/TrueFalseFactory.java`, line 10 | `createQuestion` | `return new TrueFalseQuestion(text, correctAnswer);` | This override validates the options and creates the true/false product. Both products implement Question. | 7 s |
| [QuizService.java](../quiz-service/src/main/java/com/hugomathus/quizservice/application/QuizService.java) `quiz-service/src/main/java/com/hugomathus/quizservice/application/QuizService.java`, line 35 | `createQuiz, submitAnswer (58), submitQuiz (64), toQuestionView (92), createSubmission (101)` | `new QuizBuilder() and publisher.publish(submission); followed by session.submit();` | Show the order of creation, per-session submission lock, and 1-based indices. Return here for the RabbitMQ segment and the refactoring comparison. | 25 s across visits |
| [QuizBuilder.java](../quiz-service/src/main/java/com/hugomathus/quizservice/quiz/QuizBuilder.java) `quiz-service/src/main/java/com/hugomathus/quizservice/quiz/QuizBuilder.java`, line 35 | `build, validateConfiguration` | `UUID.randomUUID().toString()` | Builder validates the complete configuration before constructing Quiz. Match the builds arrow in builder.puml. Quiz copies the list so later changes to the input list cannot alter it. | 17 s |
| [QuizSession.java](../quiz-service/src/main/java/com/hugomathus/quizservice/session/QuizSession.java) `quiz-service/src/main/java/com/hugomathus/quizservice/session/QuizSession.java`, line 31 | `submitAnswer, getCurrentQuestionNumber (61), initialize (65)` | `state.submitAnswer(this, answer);` | State delegates to QuizState. CreatedState initializes navigation and enters InProgressState. CompletedState and SubmittedState restrict operations. Match state.puml. | 12 s |
| [InProgressState.java](../quiz-service/src/main/java/com/hugomathus/quizservice/session/InProgressState.java) `quiz-service/src/main/java/com/hugomathus/quizservice/session/InProgressState.java`, line 11 | `submitAnswer` | `session.validateAnswer(answer); then if (session.hasNextQuestion())` | Validation comes before mutation. Show the branch to CompletedState after the last accepted answer. | 13 s |
| [Quiz.java](../quiz-service/src/main/java/com/hugomathus/quizservice/quiz/Quiz.java) `quiz-service/src/main/java/com/hugomathus/quizservice/quiz/Quiz.java`, line 47 | `createIterator` | `return new QuizIterator(questions);` | Quiz implements QuestionCollection. Each call starts a fresh traversal. Match the creates arrow in iterator.puml. | 8 s |
| [QuizIterator.java](../quiz-service/src/main/java/com/hugomathus/quizservice/iterator/QuizIterator.java) `quiz-service/src/main/java/com/hugomathus/quizservice/iterator/QuizIterator.java`, line 24 | `hasNext, next (29)` | `return questions.get(position++);` | The iterator owns the traversal position. The session owns when to advance. Exhaustion throws NoSuchElementException. | 8 s |
| [RabbitQuizPublisher.java](../quiz-service/src/main/java/com/hugomathus/quizservice/messaging/RabbitQuizPublisher.java) `quiz-service/src/main/java/com/hugomathus/quizservice/messaging/RabbitQuizPublisher.java`, line 24 | `publish` | `confirm.isAck() and correlationData.getReturned()` | Point to the JSON publish and confirmation checks. An acknowledgement alone does not prove routing. Timeout, negative confirm, or a returned message fails submission. | 20 s |
| [QuizSubmissionListener.java](../score-service/src/main/java/com/hugomathus/scoreservice/messaging/QuizSubmissionListener.java) `score-service/src/main/java/com/hugomathus/scoreservice/messaging/QuizSubmissionListener.java`, line 17 | `receive` | `@RabbitListener(queues = RabbitScoreConfiguration.QUEUE_NAME)` | Show the independent consumer and its call into ScoreService. The listener uses Score Service's local event DTO. | 10 s |
| [ScoreService.java](../score-service/src/main/java/com/hugomathus/scoreservice/application/ScoreService.java) `score-service/src/main/java/com/hugomathus/scoreservice/application/ScoreService.java`, line 20 | `calculateResult, selectStrategy (51), countCorrectAnswers (63)` | `case EASY -> new StandardScoring(); case MEDIUM -> new WeightedScoring(2); case HARD -> new WeightedScoring(3);` | Compare answer indices, choose the policy, and calculate accuracy from the count. Match strategy.puml. Each calculation chooses its own strategy. | 22 s |
| [StandardScoring.java](../score-service/src/main/java/com/hugomathus/scoreservice/scoring/StandardScoring.java) `score-service/src/main/java/com/hugomathus/scoreservice/scoring/StandardScoring.java`, line 6 | `calculateScore` | `return correctAnswers;` | Easy awards one point for each correct answer. | 5 s |
| [WeightedScoring.java](../score-service/src/main/java/com/hugomathus/scoreservice/scoring/WeightedScoring.java) `score-service/src/main/java/com/hugomathus/scoreservice/scoring/WeightedScoring.java`, line 15 | `calculateScore, calculateMaxScore (21)` | `return correctAnswers * weight;` | Medium and Hard share the same algorithm and differ in the weight. | 6 s |
| [QuizResultStore.java](../score-service/src/main/java/com/hugomathus/scoreservice/application/QuizResultStore.java) `score-service/src/main/java/com/hugomathus/scoreservice/application/QuizResultStore.java`, line 10 | `saveIfAbsent` | `results.putIfAbsent(result.quizId(), result)` | A repeated ID keeps the stored result. This guarantee applies to the current in-memory store. | 8 s |
| [ScoreController.java](../score-service/src/main/java/com/hugomathus/scoreservice/application/ScoreController.java) `score-service/src/main/java/com/hugomathus/scoreservice/application/ScoreController.java`, line 24 | `getResult` | `scoreService.findResult(quizId)` | The endpoint returns 200 with a result or 404 when absent. The controller calls ScoreService, which owns access to the store. | 8 s |
| [ScoreClient.java](../console-app/src/main/java/com/hugomathus/quizconsole/ScoreClient.java) `console-app/src/main/java/com/hugomathus/quizconsole/ScoreClient.java`, line 31 | `getResults` | `if (response.statusCode() == 404)` | For the ID just submitted, the Facade interprets 404 as pending and polls. Return to QuizFacade.java line 45 if needed. | 8 s |
| [QuizSessionTest.java](../quiz-service/src/test/java/com/hugomathus/quizservice/session/QuizSessionTest.java) `quiz-service/src/test/java/com/hugomathus/quizservice/session/QuizSessionTest.java`, line 50 | `invalidAnswerDoesNotAdvanceOrRecord` | `assertThrows(IllegalArgumentException.class, () -> session.submitAnswer(5));` | Show the unchanged current question and empty answers after rejection. | 9 s |
| [RabbitQuizPublisherTest.java](../quiz-service/src/test/java/com/hugomathus/quizservice/messaging/RabbitQuizPublisherTest.java) `quiz-service/src/test/java/com/hugomathus/quizservice/messaging/RabbitQuizPublisherTest.java`, line 33 | `rejectsUnroutablePublication` | `assertThrows(IllegalStateException.class, () -> publisher.publish(submission));` | This is a fake broker outcome. The separate live smoke run exercised the actual broker. | 8 s |
| [ScoreServiceTest.java](../score-service/src/test/java/com/hugomathus/scoreservice/application/ScoreServiceTest.java) `score-service/src/test/java/com/hugomathus/scoreservice/application/ScoreServiceTest.java`, line 45 | `storesDuplicateDeliveryOnlyOnce` | `QuizResult second = service.calculateResult(submission);` | Show the repeated invocation returning the stored result. | 8 s |

**Diagram checks.** Use the seven diagrams under [patterns](uml/patterns/) as relationship maps. [View results](uml/sequences/view-results.puml) still draws the controller calling the store directly and shows a retrieval retry choice. In Java, the controller calls `ScoreService.findResult`, and the console exits on retrieval failure or timeout. The dedicated state-machine and deployment files are placeholders. Use [the State pattern diagram](uml/patterns/state.puml) and [component diagram](uml/component.puml) on camera. The answer JSON currently carries `answer` only. `questionNumber` in the REST contract is a proposed safeguard.

**Refactoring evidence.** Open [the refactoring record](refactoring.md) and run the command below ahead of time. Highlight `session.getAnswers().size() + 1` in the old code, then `session.getCurrentQuestionNumber()` and the single question read inside `toQuestionView` in the new code.

~~~sh
git show 8d117f0 -- \
  quiz-service/src/main/java/com/hugomathus/quizservice/application/QuizService.java \
  quiz-service/src/main/java/com/hugomathus/quizservice/session/QuizSession.java
~~~

## D. Recording checklist

- [ ] Start in the QuizApplication repository root in four terminals. Use JDK 22 or later and have internet access for the demo.
- [ ] Start the installed RabbitMQ broker on port 5672. Start Score Service on 8081 and Quiz Service on 8080. Wait for both Spring Boot startup messages before starting the console.
- [ ] Open the component diagram and stage the Adapter, Factory Method, Builder, Facade, State, Iterator, and Strategy diagrams for reference. Keep source tabs in the order above. For the short cut, open the seven core highlights, publisher, score controller, and refactoring diff.
- [ ] Run a practice quiz. Enter `1`, `0` (Any Category), `MEDIUM`, then `0` at the answer prompt and a valid displayed option. The actual question and score vary. Leave time for the summary, then enter `n` to exit.
- [ ] Stage the last `mvn -B test` result and one test file. Use the invalid-answer test or the duplicate-result test on camera. Keep the unroutable publication and failed-publication tests ready as backup.
- [ ] Check that the broker and both HTTP ports are reachable if results never appear. Allow space between demo attempts for trivia API rate limiting. If quiz creation fails during a take, reset the console and repeat one rehearsal before recording again.
- [ ] Check terminal and editor font sizes, dismiss notifications, and export exactly **5:00**, including title and closing. Verify duration in the exported file.

Run one command block per terminal. The launch commands follow the [README](../README.md).

~~~sh
# Terminal 1
RABBITMQ_NODE_IP_ADDRESS=127.0.0.1 rabbitmq-server

# Terminal 2
mvn -pl score-service org.springframework.boot:spring-boot-maven-plugin:3.5.16:run \
  -Dspring-boot.run.arguments=--server.address=127.0.0.1

# Terminal 3
mvn -pl quiz-service org.springframework.boot:spring-boot-maven-plugin:3.5.16:run \
  -Dspring-boot.run.arguments=--server.address=127.0.0.1

# Terminal 4
mvn -pl console-app compile dependency:build-classpath -Dmdep.outputFile=target/runtime-classpath
java -cp "console-app/target/classes:$(cat console-app/target/runtime-classpath)" com.hugomathus.quizconsole.Main

# Before recording, in a separate terminal
mvn -B test
~~~

## E. Professor requirements verification

| Requirement | Actual implementation or evidence | Supporting source | Diagram or document | Video section |
|---|---|---|---|---|
| PR-01 Distributed application | Three separately launched Java processes completed a live quiz. | `Main`, `QuizServiceApplication`, `ScoreServiceApplication` | [Live validation](validation.md) | Architecture, demo |
| PR-02 At least seven patterns | Factory Method, Builder, Adapter, Facade, Strategy, State, Iterator. | Seven highlights in section C | [Pattern diagrams](uml/patterns/) | Patterns |
| PR-03 Show boundaries | Console, Quiz Service, and Score Service have separate modules and entry points. | Root `pom.xml`, module main classes | [Component diagram](uml/component.puml) | Architecture |
| PR-04 Explain communication | Console uses synchronous REST. RabbitMQ delivers completed submissions for asynchronous scoring. | `QuizClient`, `ScoreClient`, `RabbitQuizPublisher`, `QuizSubmissionListener` | [Submit sequence](uml/sequences/submit-quiz.puml) | Architecture, communication |
| PR-05 Explain data responsibilities | Quiz Service owns in-memory sessions and correct answers. Score Service owns results. Console holds view data and the current ID. | `QuizSessionStore`, `QuestionView`, `QuizResultStore` | [Requirements](requirements.md) | Architecture |
| PR-06 Justify architecture | Separates interaction, session control, and independent grading. The queue lets grading happen after submission is accepted. | `QuizService.submitQuiz`, `ScoreService.calculateResult` | [Architecture rationale](requirements.md#why-this-architecture) | Architecture |
| PR-07 Consume an open public API | Quiz Service fetched live trivia from Open Trivia Database. | `TriviaAPIClient.fetchQuestions`, `TriviaAPIAdapter.getQuestions` | [Create sequence](uml/sequences/create-quiz.puml), [live validation](validation.md) | Demo, communication |
| PR-08 Implement REST | Quiz creation, question, answer, submission, and result endpoints. | `QuizController`, `ScoreController` | [REST contract](contracts/rest-api.md) | Communication |
| PR-09 Use a message broker | RabbitMQ routes the JSON event to `quiz.submissions`. Live submission produced a matching score. | `RabbitQuizConfiguration`, `RabbitQuizPublisher`, `QuizSubmissionListener` | [Messaging contract](contracts/messaging.md), [live validation](validation.md) | Communication |
| PR-10 Demonstrate refactoring | Moved numbering into the session and extracted the view conversion. | `QuizSession.getCurrentQuestionNumber`, `QuizService.toQuestionView`, commit `8d117f0` | [Refactoring record](refactoring.md) | Tests and refactoring |
| PR-11 Explain the code in a 5–10 minute video | The recording script targets 5:00. Recording and export verification are pending. | Section C source tabs | This guide | Entire video |

The last full suite ran **62 tests** with zero failures, errors, or skips after the category menu change. The earlier Stage 14 live check was a separate three-process run. Its 60-test count refers to that baseline. All 61 acceptance criteria are documented. The live check and automated tests cover different parts of the workflow, and the [validation report](validation.md) records the remaining gaps in timeout and retry behavior, stale answer requests, and message validation. Keep those limitations separate from the eleven course requirements. The outstanding course deliverable is the recording itself.
