# Java concepts → where to find them

Paths are shortened: `backend/.../` = `backend/src/main/java/com/mathverse/`, `frontend/.../` = `frontend/src/main/java/com/mathverse/client/`.

## Object-oriented programming

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Abstract class** | `backend/.../model/Question.java` | `getTopic()`, `getText()`, `getCorrectAnswer()`, `getHint()`, `getWrongAnswerIdeas()` | A general "question" has no answer, so every subclass must provide these. |
| **Template method** | `Question.java` | `getOptions()` | One shared method that calls the subclasses' overridden methods to build the 4 shuffled options. |
| **Inheritance** | `IntegerQuestion`, `FractionQuestion`, `DecimalQuestion`, `PercentageQuestion`, `BodmasQuestion`, `EquationQuestion`, `LcmHcfQuestion` | `extends Question` | 7 subclasses reuse the helpers `gcd()`, `fraction()`, `numberIdeas()`. |
| **Abstract class (client)** | `frontend/.../ui/BaseScreen.java` | `buildContent()` | Every screen gets the same theme, sky background and effects layer. |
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
| **Dependency injection (constructor)** | `SessionService` (5 dependencies), all controllers, `DataSeeder` | Spring passes the beans into the constructor; fields are `final`. |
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
| **Timeline + KeyValue** | `QuizScreen.startQuestionTimer()` | | Animates a value over time: the 30 s timer bar. |
| **Timeline as a ticker** | `ResultScreen` countdown | `KeyFrame` every 1 s, `setCycleCount(10)` | |
| **PauseTransition** | idle timer, 1.8 s pause after each answer | | |
| **Transitions** | `Effects.java` | `ScaleTransition`, `TranslateTransition`, `FadeTransition`, `RotateTransition`, `Parallel/SequentialTransition` | pop, shake, confetti, banners. |
| **Threads** | `QuizScreen.finishRound()`, `DashboardScreen.loadDashboard()`, `SoundPlayer.play()` | `new Thread(...)`, `setDaemon(true)` | Network and sound never freeze the UI. |
| **Platform.runLater** | `finishRound()`, `loadDashboard()`, `ApiClient.showServerDownAlert()` | | UI updates must run on the JavaFX Application Thread. |
| **CSS styling** | `frontend/src/main/resources/styles.css` | style classes like `option`, `correct`, `timer-danger` | Look and logic are kept separate. |
| **Charts and tables** | `DashboardScreen` | `LineChart`, `TableView`, `PropertyValueFactory` | |

## New: accounts, BKT and the webcam helper

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Validation + exceptions** | `backend/.../service/AuthService.java` | `register()` | Checks length, allowed characters (regex), duplicates and the child link; each problem throws `IllegalArgumentException` → 400 with a clear message. |
| **Custom checked exception across layers** | `frontend/.../RegistrationFailedException.java`, `ApiClient.register()`, `SignUpScreen.handleSignUp()` | | The server's error message travels into the exception and is shown on screen. |
| **ToggleGroup + listener** | `SignUpScreen.buildContent()` | `selectedToggleProperty().addListener(...)` | Shows the child-username field only for parents. |
| **Probabilistic model (BKT)** | `backend/.../service/BktService.java` | `updateKnowledge()` | Bayes' rule with slip/guess/learn; a pure function, easy to test by hand. |
| **Weighted random choice** | `BktService.chooseTopic()` | | Weak topics get bigger "slices of the wheel". |
| **Derived query with two conditions** | `TopicMasteryRepository` | `findByStudentIdAndTopic` | `WHERE student_id = ? AND topic = ?` |
| **@Transient** | `SessionResult.answers` | | Received as JSON and used for BKT, but not stored as a column. |
| **Immutable list** | `QuestionService.TOPICS` | `List.of(...)` | A fixed list that cannot be changed. |
| **TypeReference (generics)** | `ApiClient.getMastery()` | `new TypeReference<List<TopicMasteryData>>() { }` | Tells Jackson the item type of a JSON array. |
| **Inter-process communication** | `attention-tracker/tracker.py` ↔ `frontend/.../WebcamTracker.java` | HTTP on localhost:5050 | Python (MediaPipe) and Java are separate programs talking through a tiny local REST endpoint. |
| **volatile + polling thread** | `WebcamTracker` | `start()`, `updateState()` | The background thread writes the state; the JavaFX thread reads it safely. |
| **Shared method in the parent class** | `BaseScreen.makeMasteryRow()` | | Used by both `HomeScreen` and `DashboardScreen` (code reuse through inheritance). |
| **Drawing with shapes** | `ResultScreen.makeStickFigure()` | `Circle`, `Line`, `Group` | Stretch-break figure built from simple shapes. |

## Newest: theme, demo data, webcam signals

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Conditional bean** | `DataSeeder` | `@ConditionalOnProperty(name = "mathverse.demo-data", havingValue = "true")` | Spring only creates the seeder when the setting is on; the database starts empty by default. |
| **External configuration** | `application.properties` | `mathverse.demo-data=false` | Behaviour changes without changing code. |
| **Database constraint** | `User.username` | `@Column(unique = true, nullable = false)` | The database itself refuses duplicates (a second safety net after the service check). |
| **Wrapper types for "missing" values** | `AttentionProfile` | `Integer screenAttention` etc. | `null` = no webcam data, which an `int` can't express. |
| **Canvas drawing** | `BaseScreen.makeHalftone()` | `GraphicsContext.fillOval()` | Thousands of dots drawn once onto one node, which is fast. |
| **Loading resources** | `MainApp.start()` | `Font.loadFont(getResourceAsStream("/fonts/Bangers-Regular.ttf"))` | Files inside the jar are read from the classpath. |
| **Delta of running counters** | `WebcamTracker.sinceStart()` | | Per-round value = counter now − counter at the start of the round. |
| **State machine with timers** | `tracker.py` main loop | `closed_since`, `jaw_since` | A blink, drowsy event or yawn is decided by how long a state lasts. |

## Rule-based logic (not machine learning)

| Rule | File |
|---|---|
| Adaptive difficulty, XP, lives | `QuizSession.record()`, `calculateXp()` |
| Impulsive / slow answers, variability, early vs late accuracy | `Attempt` constructor, `QuizSession.isMuchSlowerThanUsual()`, `getResponseVariability()`, `toResult()` |
| Focus score, attention profile, insights | `AttentionService.calculateFocusScore()`, `buildProfile()`, `buildInsights()` |
| Badge rules | `ProgressService.applyRewards()` |

## Question-by-question data and the parent summary

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **One-to-many relationship** | `QuestionResult.sessionId` → `SessionResult.id` | `QuestionResultRepository.findBySessionIdOrderByQuestionNumber` | Many question rows belong to one round, linked by a foreign-key column. |
| **Combining models in one service** | `backend/.../service/ParentSummaryService.java` | `overallAttentionScore()`, `buildSummary()`, `describeDips()` | Uses behaviour + webcam + BKT together; StringBuilder builds the text. |
| **Median** | `ParentSummaryService.describeDips()` | `Collections.sort` + middle element | "Usual time" that one very slow answer can't pull up (unlike the average). |
| **Method returning a value used later** | `BktService.recordAnswer()` | returns the new mastery % | Stored as `masteryAfter` for each question. |
| **StackedBarChart** | `DashboardScreen.showQuestions()` | two series: correct / wrong | Each question is put in one series, so the colour shows right or wrong. |
| **Selection listener** | `DashboardScreen` | `table.getSelectionModel().selectedItemProperty().addListener(...)` | Clicking a round loads its questions on a background thread. |
| **Images** | `ResultScreen.makeStretchImage()` | `ImageView`, `getResource("/images/...")` | Uses a GIF if one is present, otherwise the PNG with a `RotateTransition` + `ScaleTransition` sway. |

## Security, settings and tests

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **@Configuration + @Bean** | `backend/.../config/PasswordConfig.java` | `passwordEncoder()` | We tell Spring how to build a shared object. |
| **Password hashing** | `AuthService` | `register()`, `passwordMatches()` | BCrypt: one-way, salted, slow. Plain-text passwords are upgraded on login. |
| **Programming to an interface** | `AuthService` | field `PasswordEncoder` (interface), BCrypt behind it | The hashing algorithm could be swapped without changing the service. |
| **HTTP PUT** | `SettingsController.update()` | `@PutMapping` | PUT replaces the settings resource. |
| **Validation with allowed values** | `SettingsService` | `ALLOWED_ROUND_LENGTHS`, `ALLOWED_TIMERS` (`List.of`) | Anything else gives 400. |
| **Wrapper types for new columns** | `User.cameraAllowed` etc. | `Boolean` / `Integer` + defaulting getters | Existing rows hold NULL after the column is added. |
| **Consent with a dialog** | `MainApp.startRound()` | `Alert` with two `ButtonType`s, `Optional<ButtonType>` | The child's yes/no. |
| **Constructor overloading** | `QuizSession()` / `QuizSession(int)` | `this(DEFAULT_QUESTIONS)` | One constructor calls the other. |
| **Unit tests** | `backend/src/test/...`, `frontend/src/test/...` | `@Test`, `assertEquals`, `assertThrows` | Run with `mvnw test`. |
| **Integration test** | `AuthServiceTest` | `@SpringBootTest` + in-memory H2 | Real services and database working together. |
| **Method reference** | `QuizSessionTest` | `assertThrows(..., s::useHint)` | A short way to pass a method as a lambda. |

## Focus score and breathing break

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Weighted average** | `AttentionService.calculateFocusScore()` | five parts × weights / total weight | A score built from measured parts; weights are re-balanced when the webcam part is missing. |
| **Shrinkage towards a prior** | same method | `(n × measured + 4 × 70) / (n + 4)` | Small samples can't prove extreme scores. |
| **Method that also fills in an object** | same method | `r.setFocusOnTask(...)` etc. | Stores the breakdown and confidence for explaining the score. |
| **Timeline with several KeyFrames** | `ResultScreen.buildBreakCard()` | in 4 s → hold 7 s → out 8 s | Animates the buddy's size between the KeyFrames. |
| **Loading a file outside the jar** | `ResultScreen.makeBuddyImage()` | `new File("custom-images", ...)`, `toURI()` | Personal pictures that are not in the public repo. |

## Leaving early and the top bar

| Concept | File | Method / place | What to say |
|---|---|---|---|
| **Overriding a "hook" method** | `BaseScreen.saveBeforeLeaving()` → `QuizScreen.saveBeforeLeaving()` | | Empty by default; only the quiz has something to save. |
| **Polymorphism** | `MainApp.logout()`, `stage.setOnCloseRequest(...)` | `currentScreen.saveBeforeLeaving()` | Works for any screen without knowing its type. |
| **Window event** | `MainApp.start()` | `setOnCloseRequest` | Runs before the window closes. |
| **Guard flag** | `QuizScreen.saved` | | Prevents saving one round twice. |
| **Shared UI in the parent class** | `BaseScreen.createView()` | top bar with Log out | Every screen gets the same button in the same place. |
