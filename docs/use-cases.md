# Use cases

## UC-01 Configure and create quiz

**Actor:** User. **Supporting actor:** Open Trivia Database. **Precondition:** console and Quiz Service are running. **Postcondition:** a valid session is stored and its first question is ready.

**Main flow:** The user enters amount, category, and difficulty. The console validates input and requests Quiz Service. Quiz Service requests matching questions from the provider, adapts supported types, builds a quiz, creates a session, and returns a quiz ID. The console obtains the first question and begins UC-02.

**Alternates:** Invalid amount, category, or difficulty is rejected and that value is requested again. Any Category omits the category filter. Provider failure or insufficient questions reports an error and saves no session; the user may change configuration.

## UC-02 Answer quiz questions

**Actor:** User. **Precondition:** a valid session exists and is ready. **Postcondition:** every question has one valid recorded answer and the session is Completed, ready for submission.

**Main flow:** The console requests the current question and displays only its number, text, and numbered options. The user enters an option number. Quiz Service validates the number, records it once, advances the iterator, and returns the next view. After the final valid answer, the console automatically starts UC-03.

**Alternates:** Nonnumeric or out-of-range input leaves the question and recorded answers unchanged. There is no skip, backtracking, answer modification, or correctness feedback. An invalid session/state is rejected.

## UC-03 Submit completed quiz

**Actor:** User, initiated automatically by the console. **Precondition:** all questions are answered and the session is not submitted. **Postcondition:** a confirmed `QuizSubmitted` message is accepted and the session is Submitted, or the Completed session and answers remain available after failure.

**Main flow:** Quiz Service verifies completion, constructs the event, publishes it to RabbitMQ, confirms publication and routability, and then transitions the session to Submitted. The console displays that calculation is in progress and begins UC-05.

**Alternates:** Incomplete or already submitted sessions are rejected. A broker failure returns an error, keeps the session Completed, preserves answers, and offers retry or safe exit. A lost confirmation may cause duplicate delivery; Score Service deduplicates by quiz ID.

## UC-04 Calculate quiz score

**Actor:** Internal Score Service. **Precondition:** a `QuizSubmitted` event is received. **Postcondition:** exactly one result for the quiz ID is stored or an invalid event is rejected.

**Main flow:** The listener validates the event, checks for an existing result, compares aligned user and correct answer indices, selects a strategy by difficulty, calculates points and accuracy, and atomically saves the result. It acknowledges only after saving or confirming an existing result.

**Alternates:** Invalid events produce no result and are rejected without requeue. Duplicate events leave one result. Unexpected processing failure is not acknowledged as success. Both question types are evaluated using their option indices.

## UC-05 View quiz results

**Actor:** User. **Precondition:** the quiz was successfully submitted. **Postcondition:** the summary is displayed, or the user chooses retry/exit after timeout or service failure.

**Main flow:** The console polls Score Service through the facade. When the result is available, it displays total, correct, incorrect, points, maximum points, accuracy, and the approved category/difficulty fields. The user chooses another quiz or exits.

**Alternates:** A pending result is requested again. The proposed polling limit is 1 second between requests and 10 seconds total, including bounded HTTP calls. Timeout, service failure, or not-found response offers retry or exit; retrying does not resubmit. No individual answers or quiz history are shown.
