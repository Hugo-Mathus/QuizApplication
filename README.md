# QuizApplication

Distributed console quiz for the CS-3560 Object-Oriented Programming final project.

## Status

The three-process quiz workflow has been exercised with a local RabbitMQ broker and the public Open Trivia Database API. See the [validation report](docs/validation.md) for verified behavior and remaining gaps.

## Run locally

Use JDK 22 or later, Maven, a local RabbitMQ installation, and internet access for Open Trivia Database. Run the commands from the repository root in separate terminals.

1. Start RabbitMQ on localhost port 5672. The commands below assume the broker allows the default local development login.

   ```sh
   RABBITMQ_NODE_IP_ADDRESS=127.0.0.1 rabbitmq-server
   ```

2. Start Score Service on port 8081.

   ```sh
   mvn -pl score-service org.springframework.boot:spring-boot-maven-plugin:3.5.16:run -Dspring-boot.run.arguments=--server.address=127.0.0.1
   ```

3. Start Quiz Service on port 8080.

   ```sh
   mvn -pl quiz-service org.springframework.boot:spring-boot-maven-plugin:3.5.16:run -Dspring-boot.run.arguments=--server.address=127.0.0.1
   ```

4. Once both backends have started, launch the console.

   ```sh
   mvn -pl console-app compile dependency:build-classpath -Dmdep.outputFile=target/runtime-classpath
   java -cp "console-app/target/classes:$(cat console-app/target/runtime-classpath)" com.hugomathus.quizconsole.Main
   ```

   For a short demo, enter `1`, choose category `0` (Any Category), and enter `MEDIUM`. The console lists every category in the [Open Trivia Database catalog](https://opentdb.com/api_category.php), including `17` for Science & Nature. The classpath command above uses macOS/Linux syntax.

Run `mvn verify` to build all modules and run the automated suite. The test suite uses local fixtures and test doubles for external dependencies.

## Documentation

- [Requirements](docs/requirements.md)
- [Use cases](docs/use-cases.md)
- [Acceptance criteria](docs/acceptance-criteria.md)
- [Contracts](docs/contracts/)
- [Staged prompt plan](docs/prompts/README.md)
- [Refactoring record/template](docs/refactoring.md)
- [Validation report](docs/validation.md)
- [Video presentation guide](docs/video-presentation.md)

## Architecture

The console uses HTTP/JSON to create and answer quizzes in Quiz Service and retrieve results from Score Service. Quiz Service owns questions and sessions and fetches questions from Open Trivia Database. RabbitMQ carries the completed submission so Score Service can calculate and own the result independently. Sessions and results are stored in memory.
