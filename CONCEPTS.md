# Java concepts → where to find them

Paths are shortened: `backend/.../` = `backend/src/main/java/com/mathverse/`, `frontend/.../` = `frontend/src/main/java/com/mathverse/client/`.

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Abstract class** | `backend/.../model/Question.java` | class `Question`, `getAnswer()`, `getSymbol()` | Cannot be created with `new`; it forces subclasses to give the answer and the symbol. |
| **Abstract class (client)** | `frontend/.../ui/BaseScreen.java` | `buildContent()` | Every screen must provide its own content. |
| **Inheritance** | `AdditionQuestion`, `SubtractionQuestion`, `MultiplicationQuestion` | `extends Question` | They reuse `getText()` and the two number fields. |
| **Inheritance (client)** | `LoginScreen`, `QuizScreen`, `BreakScreen`, `DashboardScreen` | `extends BaseScreen` | Same title, background and fonts on every screen. |
| **Inheritance (framework)** | `frontend/.../MainApp.java` | `extends Application`, `start()` | JavaFX calls our overridden `start()`. |
| **Constructors / super()** | `SubtractionQuestion.java` | constructor | `super(max, min)` calls the `Question` constructor, so the answer is never negative. |
| **Constructors / super() (client)** | `QuizScreen.java` | `super(app, "Practice time")` | Passes the title up to `BaseScreen`. |
| **Method overriding** | all Question subclasses | `getAnswer()`, `getSymbol()` with `@Override` | Each subclass gives its own version. |
| **Overriding (client)** | `QuizScreen`, `BreakScreen` | `onLeave()` | Stops the idle timer or the countdown when leaving the screen. |
| **Polymorphism** | `backend/.../service/QuestionService.java` | `generateQuestion(int level)` | Return type is `Question`, but the object is an Addition/Subtraction/Multiplication question. |
| **Polymorphism (call site)** | `backend/.../controller/QuestionController.java` | `next()` | `question.getAnswer()` runs the right subclass method at runtime. |
| **Interfaces** | `UserRepository.java`, `SessionResultRepository.java` | `extends JpaRepository<..., Long>` | We write only the interface; Spring creates the implementation. |
| **Interfaces (2)** | `backend/.../config/DataSeeder.java` | `implements CommandLineRunner`, `run()` | Spring calls `run()` after startup. |
| **Encapsulation** | `User.java`, `SessionResult.java`, `Attempt.java` | private fields + getters/setters | `Attempt` has only getters and `final` fields, so it can't change after it is created. |
| **Encapsulation (DTO)** | `backend/.../dto/UserResponse.java` | class | It has no password field, so the password is never sent to the client. |
| **Enum** | `backend/.../entity/Role.java` | `STUDENT`, `PARENT` | A fixed set of values. |
| **Collections** | `frontend/.../logic/QuizSession.java` | `List<Attempt> attempts = new ArrayList<>()` | Stores every answer and loops over it for score, average and rushed count. |
| **Collections (2)** | `SessionService.java` | `buildDashboardNote(List<SessionResult>)` | for-each loop over the sessions. |
| **Collections (3)** | `ApiClient.java` `login()`, `GlobalExceptionHandler.java` `buildError()` | `HashMap` | Builds the JSON body / error body. |
| **Custom unchecked exception** | `backend/.../exception/InvalidLoginException.java` | `extends RuntimeException` | Thrown in `AuthService.login()`. |
| **Custom checked exception** | `frontend/.../logic/InvalidAnswerException.java` | `extends Exception` | Thrown by `QuizSession.parseAnswer()`; the compiler forces a try/catch. |
| **try / catch / finally** | `frontend/.../ui/QuizScreen.java` | `submitAnswer()` | catch shows "numbers only"; finally always puts the cursor back. |
| **try / catch (wrapping)** | `QuizSession.java` | `parseAnswer()` | Turns `NumberFormatException` into our own exception. |
| **try / catch (network)** | `frontend/.../ApiClient.java` | every public method | Catches `IOException` when the server is down and shows an Alert. |
| **Global exception handling** | `backend/.../exception/GlobalExceptionHandler.java` | `@RestControllerAdvice`, `@ExceptionHandler` | Exception → 401/400 JSON response. |
| **Layered architecture** | backend packages `controller → service → repository → entity` | e.g. `SessionController.getSessions()` → `SessionService` → `SessionResultRepository` | Each layer has one job. |
| **Dependency injection (constructor)** | `AuthService`, `SessionService`, all controllers, `DataSeeder` | constructors | Spring passes in the dependencies; fields are `final`; no `@Autowired` on fields. |
| **REST / HTTP / JSON (server)** | `AuthController`, `QuestionController`, `SessionController` | `@PostMapping`, `@GetMapping`, `@RequestBody`, `@PathVariable`, `@RequestParam` | Java objects ↔ JSON automatically (Jackson). |
| **REST / HTTP / JSON (client)** | `frontend/.../ApiClient.java` | `get()`, `post()`, `ObjectMapper` | `java.net.http.HttpClient` sends requests; Jackson converts JSON. |
| **ORM with JPA** | `User.java`, `SessionResult.java` | `@Entity`, `@Id`, `@GeneratedValue` | A class = a table, an object = a row. |
| **Derived query** | `SessionResultRepository.java` | `findByStudentIdOrderByDateDesc()` | SQL generated from the method name. |
| **Event handling** | `LoginScreen.buildContent()`, `QuizScreen.buildContent()` | `setOnAction(event -> ...)` | Lambdas run when a button is clicked or Enter is pressed. |
| **Event filter** | `QuizScreen.java` | `setUpIdleDetection()` → `root.addEventFilter(InputEvent.ANY, ...)` | Any key or mouse input resets the idle timer. |
| **Timers** | `QuizScreen.java` | `PauseTransition` in `setUpIdleDetection()` and `goToNextAfterPause()` | 15 s idle timer; 1.5 s feedback pause. |
| **Timers (2)** | `BreakScreen.java` | `Timeline` + `KeyFrame` in `buildContent()` | Ticks once a second for 10 s. |
| **Threads** | `QuizScreen.finishSession()`, `DashboardScreen.loadSessions()` | `new Thread(...)`, `setDaemon(true)` | Network calls off the UI thread, so the window doesn't freeze. |
| **Platform.runLater** | `DashboardScreen.loadSessions()`, `QuizScreen.finishSession()`, `ApiClient.showServerDownAlert()`, `QuizScreen.loadNextQuestion()` | `Platform.runLater(() -> ...)` | Runs UI updates on the JavaFX Application Thread. |
| **Rule-based logic (not ML)** | `QuizSession.recordAnswer()`, `SessionService.buildDashboardNote()` | if/else rules | Fixed, explainable rules with no training data. |
| **Static members / constants** | `QuizSession.QUESTIONS_PER_SESSION`, `Attempt.RUSHED_LIMIT_MS`, `QuizSession.parseAnswer()` | `static final`, `static` method | Shared by the class, not per object. |
