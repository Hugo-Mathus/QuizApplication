# Acceptance criteria

All criteria use Given–When–Then form. IDs are preserved from the approved handoff.

## UC-01 Configure and create quiz

| ID | Given | When | Then |
|---|---|---|---|
| AC-01 | The API has enough matching questions | the user requests 5 medium questions in a valid category | exactly 5 matching questions are created |
| AC-02 | The configuration menu is shown | the user enters 0 | the amount is rejected and requested again |
| AC-03 | The configuration menu is shown | the user enters a negative count | the amount is rejected and requested again |
| AC-04 | A category is requested | the user enters an invalid category | the category is rejected and requested again |
| AC-05 | A difficulty is requested | the user enters an invalid difficulty | the difficulty is rejected and requested again |
| AC-06 | The API is unavailable | the user submits valid configuration | an error is shown and no quiz is created |
| AC-07 | Fewer matching questions are returned than requested | creation is attempted | the user is informed and can change configuration |
| AC-08 | The API returns a supported question type | adaptation runs | the appropriate internal question object is created |
| AC-09 | The configuration menu is shown | the user enters 11 | the amount is rejected and requested again |
| AC-10 | The configuration menu is shown | the user enters nonnumeric text for count | the amount is rejected and requested again |
| AC-11 | Any Category is selected | questions are requested | no category restriction is sent |
| AC-12 | The API returns both supported types | a quiz is created | both types can appear in one quiz |
| AC-13 | The API has enough questions | the user requests 10 | exactly 10 questions are created |

## UC-02 Answer quiz questions

| ID | Given | When | Then |
|---|---|---|---|
| AC-14 | The current question is multiple choice | it is displayed | four numbered options are shown |
| AC-15 | The current question is true/false | it is displayed | two numbered options are shown |
| AC-16 | Four options are shown | the user enters 3 | option 3 is recorded |
| AC-17 | Four options are shown | the user enters 5 | input is rejected and the question does not advance |
| AC-18 | Two options are shown | the user enters 3 | input is rejected and the question does not advance |
| AC-19 | A question is shown | the user enters nonnumeric text | input is rejected and requested again |
| AC-20 | A valid answer is recorded and questions remain | processing completes | the next question is shown |
| AC-21 | The final question is shown | a valid answer is entered | the session is ready for submission |
| AC-22 | An answer is recorded | the user continues | no correctness or score feedback is shown |
| AC-23 | A question was answered | the user attempts to revisit it | revisiting is unavailable |
| AC-24 | A question is current | the user attempts to skip | a valid answer is required |
| AC-25 | An answer was recorded | the user attempts to modify it | the original answer remains unchanged |

## UC-03 Submit completed quiz

| ID | Given | When | Then |
|---|---|---|---|
| AC-26 | All questions are answered | submission starts | a submission message is published |
| AC-27 | The quiz is incomplete | submission is requested | it is rejected and nothing is published |
| AC-28 | The quiz is already Submitted | submission is requested again | it is rejected as a duplicate |
| AC-29 | Broker publication is confirmed and routable | submission finishes | the session enters Submitted |
| AC-30 | The broker is unavailable | submission is attempted | an error appears and answers remain |
| AC-31 | A submission failed and the broker recovered | the user retries | the quiz submits without re-answering |
| AC-32 | The quiz is Submitted | an answer is attempted | the answer is rejected |
| AC-33 | The final valid answer is entered | the console processes it | submission starts automatically |
| AC-34 | Submission failed | the user chooses Retry | publication is attempted again |
| AC-35 | Submission failed | the user chooses Exit | the console terminates safely |

## UC-04 Calculate quiz score

| ID | Given | When | Then |
|---|---|---|---|
| AC-36 | A valid event is received | the listener processes it | scoring begins |
| AC-37 | Difficulty is EASY and 4 of 5 are correct | scoring runs | points are 4/5 and accuracy is 80% |
| AC-38 | Difficulty is MEDIUM and 4 of 5 are correct | scoring runs | points are 8/10 and accuracy is 80% |
| AC-39 | All answers are incorrect | scoring runs | points are zero and accuracy is 0% |
| AC-40 | All answers are correct | scoring runs | maximum points and 100% accuracy are stored |
| AC-41 | The same event is delivered twice | both deliveries are processed | one result is stored |
| AC-42 | An event is invalid | it is received | no result is stored |
| AC-43 | Calculation succeeds | processing finishes | the result is stored in memory |
| AC-44 | An event includes both supported types | scoring runs | both are evaluated correctly |
| AC-45 | Difficulty is EASY | strategy selection runs | StandardScoring is selected |
| AC-46 | Difficulty is MEDIUM | strategy selection runs | WeightedScoring weight 2 is selected |
| AC-47 | Difficulty is HARD | strategy selection runs | WeightedScoring weight 3 is selected |
| AC-48 | A valid submission is received | scoring runs | strategy selection needs no user input |

## UC-05 View quiz results

| ID | Given | When | Then |
|---|---|---|---|
| AC-49 | A submitted quiz is graded | the console requests its result | the correct result is returned |
| AC-50 | Calculation is pending | the console requests the result | it is treated as not ready |
| AC-51 | A result becomes available during polling | the next request runs | the result is retrieved and displayed |
| AC-52 | A result is available | the summary is displayed | total, correct, incorrect, points, and accuracy appear |
| AC-53 | Score Service is unavailable | retrieval is attempted | an error and retry/exit choice appear |
| AC-54 | The quiz ID is invalid | retrieval is attempted | a result-not-found error appears |
| AC-55 | A result was displayed | the user chooses another quiz | a new independent session starts |
| AC-56 | The result screen is shown | the user chooses Exit | the console terminates safely |
| AC-57 | The waiting limit is exceeded | no result is available | automatic requests stop and retry/exit appears |
| AC-58 | The quiz is submitted but result is not ready | polling continues | the console requests again automatically |
| AC-59 | The deadline passes with no result | polling ends | retry/exit appears without resubmission |
| AC-60 | A result is displayed | the user views the summary | no individual answers are shown |
| AC-61 | The result screen is shown | the user chooses another quiz | control returns to configuration |
