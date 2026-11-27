# Viva questions (with short answers about THIS project)

### 1. What does the project do?
It is a maths practice app for children with ADHD. A student answers 8 questions per session, the difficulty adapts, attention signals (idle, rushed, slow answers) are collected, and a parent sees the results in a dashboard.

### 2. Why two separate projects?
The backend (Spring Boot) holds the data and business rules and exposes a REST API. The frontend (JavaFX) is only the user interface. They talk over HTTP with JSON. This is a client–server architecture: you could replace the frontend (e.g. with a website) without changing the backend.

### 3. What does `@RestController` do?
It marks a class whose methods handle HTTP requests, and their return values are converted straight into JSON (not HTML pages). Example: `QuestionController.next()` returns a `QuestionResponse`, which becomes `{"text":"3 + 4 = ?","answer":7}`.

### 4. What do `@Service`, `@Repository` and `@Entity` do?
- `@Service` marks business-logic classes (`AuthService`, `SessionService`, `QuestionService`). Spring creates one object of each and injects it where it is needed.
- `@Repository` marks data-access components. Our repositories are interfaces, and Spring generates the implementation.
- `@Entity` maps a class to a database table (`User` → `app_users`, `SessionResult` → `session_result`). Each object is one row.

### 5. Explain the layered architecture.
**Controller → Service → Repository → Entity.** The controller handles HTTP only. The service holds the rules (e.g. calculating accuracy, building the dashboard note). The repository talks to the database. The entity is the data. Each layer only calls the one below it, which makes the code easier to read, test and change.

### 6. What is dependency injection, and why constructor injection?
Dependency injection means a class does not create its own dependencies with `new`; Spring creates them and *passes them in*. We use the constructor, e.g. `public AuthService(UserRepository userRepository)`. Constructor injection:
- lets the fields be `final`, so they can't be changed later;
- makes dependencies obvious, and the object can't exist without them;
- makes testing easy (just pass a fake repository);
- needs no `@Autowired` when there is only one constructor.

### 7. How does JPA turn a method name into a query?
Spring Data parses the name `findByStudentIdOrderByDateDesc`: `findBy` → SELECT, `StudentId` → `WHERE student_id = ?`, `OrderByDateDesc` → `ORDER BY date DESC`. It builds the query when the app starts. With `spring.jpa.show-sql=true` you can see the SQL in the console.

### 8. What is ORM / JPA / Hibernate?
ORM (Object-Relational Mapping) lets us work with Java objects instead of writing SQL by hand. JPA is the standard (annotations like `@Entity` and `@Id`). Hibernate is the library that implements it. `ddl-auto=update` lets Hibernate create the tables from our classes.

### 9. Why H2?
It is a small database written in Java and added as a Maven dependency, so nothing needs to be installed. We use **file mode** (`jdbc:h2:file:./data/mathverse`), so data survives restarts. For production we would switch to MySQL or PostgreSQL by changing only `application.properties`.

### 10. How does the frontend talk to the backend?
All calls are in `ApiClient`. It uses `java.net.http.HttpClient` to send GET/POST requests to `http://localhost:8080/api/...`. Jackson's `ObjectMapper` converts Java objects to JSON (`writeValueAsString`) and JSON back to Java objects (`readValue`).

### 11. What happens if the backend is down?
`HttpClient.send()` throws an `IOException` (connection refused). `ApiClient` catches it, shows an error Alert ("Please start the backend first") and returns `null`/`false`. The screens check for `null` (e.g. the login screen shows "Login failed"), so the app never crashes.

### 12. Why `Platform.runLater`?
JavaFX controls may only be changed on the **JavaFX Application Thread**. In `DashboardScreen.loadSessions()` and `QuizScreen.finishSession()` we call the server on a **background thread** so the window doesn't freeze. When the data arrives, we are still on that background thread, so `Platform.runLater(...)` hands the UI update to the JavaFX thread. Changing the UI directly from the background thread could throw `IllegalStateException` or cause random glitches.

### 13. How does idle detection work?
In `QuizScreen.setUpIdleDetection()` a `PauseTransition` of 15 seconds is started. An **event filter** on the root (`InputEvent.ANY`) restarts it with `playFromStart()` on every key press or mouse move/click. If 15 s pass with no input, `onFinished` runs `onIdle()`: it counts an idle event and shows a gentle "Still with me?" alert. When the alert closes, the timer starts again.

### 14. Why `alert.show()` and not `showAndWait()` in `onIdle()`?
`onIdle()` runs inside an animation callback, and JavaFX does not allow a blocking `showAndWait()` there (it throws `IllegalStateException`). `show()` does not block.

### 15. How are "rushed" and "possible distraction" calculated?
- **Rushed** (`Attempt` constructor): response time under 1500 ms **and** the answer is wrong.
- **Possible distraction** (`QuizSession.recordAnswer()`): response time is more than **2×** the average of the earlier answers.

Response time is `System.currentTimeMillis()` at submit minus the time the question was shown.

### 16. Is the adaptive difficulty machine learning?
No. It is a **fixed rule** in `QuizSession.recordAnswer()`: 3 correct in a row → level up (max 3), 2 wrong in a row → level down (min 1). ML would need training data and a model that *learns* its parameters. Ours never learns, it always applies the same thresholds. That makes it simple, predictable and easy to explain, which suits a child-facing app.

### 17. Does the app detect ADHD?
No. It only collects behaviour signals (idle, rushed, slow answers) and uses the wording "possible distraction". These are rough stand-ins for attention tracking, not a medical tool.

### 18. Where is polymorphism used?
`QuestionService.generateQuestion()` returns the type `Question`, but the actual object is an `AdditionQuestion`, `SubtractionQuestion` or `MultiplicationQuestion`. When the controller calls `question.getAnswer()` or `getText()`, Java runs the right subclass method **at runtime** (dynamic method dispatch).

### 19. Why is `Question` abstract, and why isn't it an entity?
Abstract because a "general question" has no answer by itself; each subclass must define `getAnswer()` and `getSymbol()`. It is not an entity because questions are generated on the fly and never stored. Only the session results are saved.

### 20. What is the difference between your two custom exceptions?
`InvalidLoginException` extends `RuntimeException` (**unchecked**). It is thrown in `AuthService` and turned into HTTP 401 by `GlobalExceptionHandler`. `InvalidAnswerException` extends `Exception` (**checked**). `parseAnswer()` declares `throws`, and the compiler forces `QuizScreen.submitAnswer()` to catch it.

### 21. Explain the try/catch/finally in `submitAnswer()`.
`try` parses the answer and records it. `catch (InvalidAnswerException e)` shows "Please type numbers only." in orange. `finally` runs in **both** cases and puts the cursor back in the answer box.

### 22. What does `@RestControllerAdvice` do?
It is a global error handler for all controllers. Each `@ExceptionHandler` method catches one exception type and returns a proper HTTP status with a JSON body, e.g. 401 `{"error":"Wrong username or password"}`. This keeps the controllers free of try/catch.

### 23. How are passwords handled? Is it secure?
They are stored and compared as plain text **only for simplicity** (there is a comment saying so). A real app would hash them with BCrypt and use Spring Security with sessions or JWT tokens. We never send the password back: `UserResponse` has no password field.

### 24. How does the `TableView` in the dashboard get its values?
Each `TableColumn` uses `PropertyValueFactory("score")`, which calls the getter `getScore()` on each `SessionResultData` object. Helper getters such as `getShortDate()` and `getAccuracyText()` format the values. They are marked `@JsonIgnore` so they are not sent to the server.

### 25. How is the demo data created?
`DataSeeder` implements `CommandLineRunner`, so Spring calls its `run()` method after startup. If the user table is empty, it saves the student `alex`, the parent `parent` (linked to alex's id) and two example sessions. Because H2 is in file mode, this only happens on the very first start.

### Bonus: Where are encapsulation, collections and constructors used?
- **Encapsulation:** private fields with getters/setters in every entity and DTO. `Attempt` has `final` fields and no setters, so it can't change after it is created.
- **Collections:** `ArrayList<Attempt>` in `QuizSession`, `List<SessionResult>` from the repository, `HashMap` for JSON bodies.
- **Constructors:** `super(...)` in every Question subclass and every screen. Empty constructors are needed by JPA and Jackson to create objects.
