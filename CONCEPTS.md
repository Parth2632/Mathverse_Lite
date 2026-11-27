# Java concepts → where to find them

Paths are shortened: `backend/.../` = `backend/src/main/java/com/mathverse/`, `frontend/.../` = `frontend/src/main/java/com/mathverse/client/`.

## Object-oriented programming

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Abstract class** | `backend/.../model/Question.java` | `getTopic()`, `getText()`, `getCorrectAnswer()`, `getHint()`, `getWrongAnswerIdeas()` | A general "question" has no answer, so every subclass must provide these. |
| **Template method** | `Question.java` | `getOptions()` | One shared method that calls the subclasses' overridden methods to build the 4 shuffled options. |
| **Inheritance** | `IntegerQuestion`, `FractionQuestion`, `DecimalQuestion`, `PercentageQuestion`, `BodmasQuestion`, `EquationQuestion`, `LcmHcfQuestion` | `extends Question` | 7 subclasses reuse the helpers `gcd()`, `fraction()`, `numberIdeas()`. |
| **Abstract class (client)** | `frontend/.../ui/BaseScreen.java` | `buildContent()` | Every screen gets the same theme, starry sky and effects layer. |
| **Inheritance (client)** | `LoginScreen`, `HomeScreen`, `QuizScreen`, `ResultScreen`, `DashboardScreen` | `extends BaseScreen` | |
| **Constructors / super()** | every Question subclass and every screen | `super(level)`, `super(app, "Parent dashboard")` | Runs the parent constructor first. |
| **Overriding** | Question subclasses | `getText()` etc. with `@Override` | |
| **Overriding (client)** | `DashboardScreen.isKidTheme()`, `QuizScreen.onLeave()`, `HomeScreen.onLeave()`, `ResultScreen.onLeave()` | | The dashboard switches to the light theme; screens stop their own timers. |
| **Polymorphism** | `backend/.../service/QuestionService.java` | `generateQuestion()` | Returns `Question`; the object is one of 7 subclasses. |
| **Polymorphism (call site)** | `backend/.../dto/QuestionResponse.java` | constructor | `question.getText()` runs the right subclass method at runtime. |
| **Encapsulation** | entities, DTOs, `Attempt.java`, `QuizSession.java` | private fields + getters | `Attempt` is immutable (final fields, no setters). |
| **Enums with fields** | `backend/.../model/Rank.java`, `Badge.java` | `Rank.fromXp()`, `Rank.next()` | Enums can have constructors, fields and methods. |
| **Static members** | `Question.RANDOM`, `Question.gcd()`, `QuizSession.QUESTIONS_PER_ROUND`, `SoundPlayer`, `Effects` | | Shared by the class, not per object. Utility classes have a private constructor. |
| **Varargs** | `Question.numberIdeas(int correct, int... mistakes)`, `SoundPlayer.play(int noteMs, int... notes)` | | Pass any number of arguments. |

## Interfaces, collections, exceptions

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Interfaces** | `UserRepository`, `SessionResultRepository` | `extends JpaRepository` | Spring writes the implementation. |
| **Interface implementation** | `DataSeeder` | `implements CommandLineRunner` → `run()` | |
| **Functional interface / listener** | `QuizScreen.setUpWindowFocusTracking()` | `ChangeListener<Boolean>` | Runs every time the window gains or loses focus. |
| **List / ArrayList** | `QuizSession.attempts`, `Question.getOptions()` | | Store answers; build and shuffle options. |
| **Set / HashSet** | `User.badges` | `Set<Badge>` | No duplicates: a badge is earned once. |
| **Map / HashMap** | `ApiClient.login()`, `GlobalExceptionHandler.buildError()` | | JSON bodies. |
| **Collections.shuffle** | `Question.getOptions()`, `QuizScreen.useFiftyFifty()` | | Random option order; random wrong answers removed. |
| **Custom unchecked exception** | `InvalidLoginException` | `extends RuntimeException` | Becomes HTTP 401. |
| **Custom checked exception** | `PowerUpUnavailableException` | `extends Exception` | Thrown by `QuizSession.useHint()` / `useFiftyFifty()`; the compiler forces a try/catch. |
| **try / catch / finally** | `QuizScreen.useFiftyFifty()`, `useHint()` | | `catch` shows "No hints left!" and shakes the button; `finally` always refreshes the counters. |
| **try / catch (network)** | `ApiClient` (every public method) | | `IOException` = server down → Alert, return null. |
| **try-with-resources** | `SoundPlayer.play()` | `try (SourceDataLine line = ...)` | The audio line is closed automatically. |
| **Global exception handler** | `GlobalExceptionHandler` | `@RestControllerAdvice` | Exceptions → 400/401 JSON. |
| **Validation with exceptions** | `SessionService.saveSession()`, `findStudent()` | `IllegalArgumentException` | Rejects bad totals, impossible XP, unknown student. |

## Spring Boot, JPA, REST

| Concept | File | What to say |
|---|---|---|
| **Layered architecture** | `controller → service → repository → entity` | e.g. `SessionController.save()` → `SessionService.saveSession()` → `AttentionService` + `ProgressService` → repositories. |
| **Dependency injection (constructor)** | `SessionService` (4 dependencies), all controllers, `DataSeeder` | Spring passes the beans into the constructor; fields are `final`. |
| **Single responsibility** | `AttentionService` (attention maths), `ProgressService` (XP/badges), `SessionService` (coordinates) | Each service does one job. |
| **ORM / JPA** | `User`, `SessionResult` | `@Entity`, `@Id`, `@GeneratedValue`, `@Enumerated`. |
| **@ElementCollection** | `User.badges` | A collection stored in its own table (`user_badges`). |
| **Derived queries** | `SessionResultRepository` | `findByStudentIdOrderByDateDesc`, `countByStudentId`. |
| **REST / JSON (server)** | controllers | `@GetMapping`, `@PostMapping`, `@RequestBody`, `@PathVariable`, `@RequestParam`. |
| **REST / JSON (client)** | `ApiClient` | `HttpClient` + Jackson `ObjectMapper`. |
| **DTOs** | `backend/.../dto/*` | Control exactly what is sent; e.g. `UserResponse` has no password. |

## JavaFX: events, timers, threads, UI

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Event handling** | all screens | `setOnAction(event -> ...)` | Buttons, Enter key. |
| **Keyboard events** | `QuizScreen.handleKey()` | `addEventHandler(KeyEvent.KEY_PRESSED, ...)` | Keys 1–4 / A–D answer. |
| **Event filter** | `QuizScreen.setUpIdleDetection()` | `addEventFilter(InputEvent.ANY, ...)` | Any input resets the idle timer. |
| **Properties + binding** | `QuizScreen` | `timerBar.progressProperty().bind(timeLeft)` | The bar follows the property automatically. |
| **Timeline + KeyValue** | `QuizScreen.startQuestionTimer()`, `ResultScreen.buildBreakCard()` | | Animates a value over time: 30 s timer, breathing bubble. |
| **Timeline as a ticker** | `ResultScreen` countdown | `KeyFrame` every 1 s, `setCycleCount(10)` | |
| **PauseTransition** | idle timer, 1.8 s pause after each answer | | |
| **Transitions** | `Effects.java` | `ScaleTransition`, `TranslateTransition`, `FadeTransition`, `RotateTransition`, `Parallel/SequentialTransition` | pop, shake, confetti, banners. |
| **Threads** | `QuizScreen.finishRound()`, `DashboardScreen.loadDashboard()`, `SoundPlayer.play()` | `new Thread(...)`, `setDaemon(true)` | Network and sound never freeze the UI. |
| **Platform.runLater** | `finishRound()`, `loadDashboard()`, `ApiClient.showServerDownAlert()` | | UI updates must run on the JavaFX Application Thread. |
| **CSS styling** | `frontend/src/main/resources/styles.css` | style classes like `option`, `correct`, `timer-danger` | Look and logic are kept separate. |
| **Charts and tables** | `DashboardScreen` | `LineChart`, `TableView`, `PropertyValueFactory` | |

## Rule-based logic (not machine learning)

| Rule | File |
|---|---|
| Adaptive difficulty, XP, lives | `QuizSession.record()`, `calculateXp()` |
| Impulsive / slow answers, variability, early vs late accuracy | `Attempt` constructor, `QuizSession.isMuchSlowerThanUsual()`, `getResponseVariability()`, `toResult()` |
| Focus score, attention profile, insights | `AttentionService.calculateFocusScore()`, `buildProfile()`, `buildInsights()` |
| Badge rules | `ProgressService.applyRewards()` |
