# Factory Method and Builder contract

**Owner:** quiz-service. **Patterns:** Factory Method and Builder.

## Types and signatures

```text
Question { getText(): String; getOptions(): List<String>; getCorrectAnswer(): String }
MultipleChoiceQuestion(text, options, correctAnswer): Question
TrueFalseQuestion(text, correctAnswer): Question
QuestionFactory { createQuestion(text: String, options: List<String>, correctAnswer: String): Question }
MultipleChoiceFactory extends QuestionFactory
TrueFalseFactory extends QuestionFactory

QuizBuilder
  setNumberOfQuestions(int): QuizBuilder
  setCategory(String): QuizBuilder
  setDifficulty(Difficulty): QuizBuilder
  setQuestions(List<Question>): QuizBuilder
  build(): Quiz

Quiz { id, numberOfQuestions, category, difficulty, questions; createIterator(): QuestionIterator }
Difficulty = EASY | MEDIUM | HARD
```

Factory subclasses create their corresponding product. TrueFalseQuestion exposes fixed options `True`, `False`; its factory validates any external options before construction. Multiple-choice options are four distinct values.

## Preconditions, postconditions, invariants

Question text and options are nonblank; the correct answer exists exactly once. Builder configuration is complete, count is 1–10, category is nonblank, difficulty is nonnull, and the question list has exactly the requested count. `build()` creates a unique ID, defensive copies all lists, and exposes unmodifiable question/options lists. Invalid input throws `IllegalArgumentException`. `Quiz` and questions are immutable after construction.

## Tests

Test factories create the right concrete type, reject invalid text/options/correct answers, reject duplicate options and duplicate correct answers, and enforce true/false validation. Test builder chaining, missing configuration, count range, mismatched count, unique IDs, defensive copies, and unmodifiable lists. Trace to AC-01, AC-02, AC-03, AC-08, AC-09, AC-12, AC-13, AC-14, AC-15.
