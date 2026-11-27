# Viva questions (with short answers about THIS project)

## Overview

### 1. What does the project do?
It is a maths game for grade 6–7 students with attention difficulties. Each round has 10 multiple-choice questions with lives, a timer, XP, ranks, badges and power-ups. While the child plays, the game measures attention signals. A parent dashboard turns them into a focus score, an attention profile, a trend chart and plain-language insights.

### 2. Does it detect ADHD?
**No, and no app can.** ADHD is diagnosed by professionals using interviews, rating scales and history. Our app measures *behaviour patterns during practice* (idle time, impulsive answers, inconsistent speed, accuracy dropping) that are similar to what clinical attention tests measure. We call them "possible distraction" or "attention patterns". The dashboard says clearly that it is not a diagnosis and suggests talking to a doctor if concerns persist.

### 3. Why two projects?
Client–server architecture. The backend (Spring Boot) holds the data and the business rules (focus score, badges, ranks) and exposes a REST API. The frontend (JavaFX) is the game UI. They talk over HTTP with JSON, so another client (e.g. a website) could reuse the same API.

## Spring Boot and JPA

### 4. What do `@RestController`, `@Service`, `@Repository` and `@Entity` do?
- `@RestController`: the class handles HTTP requests, and its return values become JSON.
- `@Service`: a business-logic bean (`AttentionService`, `ProgressService`, `SessionService`...).
- `@Repository`: a data-access bean. Our repositories are interfaces, and Spring generates the code.
- `@Entity`: the class is mapped to a table (`User` → `app_users`, `SessionResult` → `session_result`).

### 5. Explain the layers using "save a round".
`SessionController.save()` receives the JSON and calls `SessionService.saveSession()`. The service validates the data, asks `AttentionService` for the focus score, saves the round with `SessionResultRepository`, and asks `ProgressService` to add XP and unlock badges (saved with `UserRepository`). It then returns a `SessionSaveResponse` DTO. The controller does no logic itself.

### 6. What is dependency injection, and why constructor injection?
Spring creates the objects (beans) and *passes them in* instead of the class calling `new`. `SessionService` gets four dependencies through its constructor. Constructor injection lets the fields be `final`, makes the dependencies obvious, makes testing easy (pass fakes), and needs no `@Autowired` when there is only one constructor.

### 7. How does JPA turn a method name into a query?
Spring Data parses the name: `findByStudentIdOrderByDateDesc` → `SELECT ... WHERE student_id = ? ORDER BY date DESC`, and `countByStudentId` → `SELECT COUNT(*) ... WHERE student_id = ?`. With `spring.jpa.show-sql=true` the SQL appears in the console.

### 8. How are badges stored?
`User.badges` is a `Set<Badge>` marked `@ElementCollection`. JPA stores it in a separate table, `user_badges` (user id + badge name). We use a `Set` because a badge can't be earned twice. `@Enumerated(STRING)` stores the enum name as text.

### 9. Why H2?
It is a database written in Java and added as a Maven dependency, so nothing needs installing. In file mode the data survives restarts. Moving to MySQL/PostgreSQL would only need a change to `application.properties`.

### 10. What does `@RestControllerAdvice` do?
It is a global error handler. `InvalidLoginException` → 401, and `IllegalArgumentException` (bad round data, impossible XP, unknown student) → 400, both with a JSON `{"error": ...}` body.

## OOP

### 11. Where is polymorphism used?
`QuestionService.generateQuestion()` returns the type `Question`, but the object is one of 7 subclasses. `QuestionResponse` calls `question.getText()`, `getOptions()` and `getHint()` without knowing the real type, and Java runs the subclass's version at runtime (dynamic dispatch).

### 12. Explain `Question.getOptions()`.
It is a concrete method in the abstract class (the "template method" idea). It takes the correct answer, adds wrong answers from the subclass's `getWrongAnswerIdeas()` while skipping duplicates, stops at 4, and shuffles. Each subclass only has to provide its mistake ideas. For fractions the main distractor is "adding the tops and the bottoms"; for BODMAS it is "working left to right".

### 13. How do you avoid wrong maths with decimals?
`DecimalQuestion` stores numbers as whole **hundredths** (2.5 → 250) and uses `int` arithmetic, because `double` gives rounding errors (0.1 + 0.2 = 0.30000000000000004). `format()` converts back to text. Fractions are always simplified with `gcd()`. We also tested 750 generated questions with a script: all had 4 different options and a correct answer key.

### 14. Why are `Rank` and `Badge` enums with fields?
They are fixed sets of values that also carry data (title, minimum XP, description). Java enums are classes, so they can have constructors and methods like `Rank.fromXp()` and `Rank.next()`.

### 15. Checked vs unchecked exceptions in this project?
`InvalidLoginException extends RuntimeException` is **unchecked**: it is thrown in `AuthService` and handled globally. `PowerUpUnavailableException extends Exception` is **checked**: `useHint()` declares `throws`, so the compiler forces `QuizScreen.useHint()` to catch it. There, `catch` shows "No hints left!" and `finally` always refreshes the power-up counters.

## Attention tracking

### 16. Which attention signals do you measure, and how?
- **Look-aways (optional):** the MediaPipe webcam helper (Q32–35).
- **Idle:** a 12 s `PauseTransition` restarted by an event filter on every input event.
- **Window switching:** a `ChangeListener` on `stage.focusedProperty()`.
- **Response time:** `System.currentTimeMillis()` when the question appears and when it is answered.
- **Impulsive:** wrong and under 2 s (`Attempt` constructor).
- **Slow / possible distraction:** more than 2× the child's own average so far.
- **Time-outs:** the 30 s timer ran out.
- **Variability:** standard deviation ÷ mean of response times (the coefficient of variation).
- **Accuracy drop:** first half vs second half of the round.

### 17. Why these signals? Are they meaningful?
They follow the ideas behind continuous performance tests used in attention research:
- **Impulsive answers** are "commission errors", i.e. responding without thinking.
- **High variability in reaction time** is one of the most consistent findings in ADHD research.
- An **accuracy drop over time** reflects sustained attention.
- **Idling and switching away** reflect engagement.

They are still only proxies from a game, which is why we show trends, not a verdict.

### 18. How is the focus score calculated?
`AttentionService.calculateFocusScore()` starts at 100 and subtracts:
- 6 per idle event, window switch or impulsive answer;
- 5 per time-out;
- 4 per slow answer;
- half of the variability above 50%;
- a quarter of the accuracy drop.

It is clamped to 0–100. These are fixed, explainable rules.

### 19. How is the attention profile built?
`buildProfile()` averages the last 5 rounds into 5 scores (0–100): focus, sustained attention (accuracy drop, slow answers and time-outs), impulse control (impulsive rate), consistency (variability) and engagement (idle + switches). The dashboard colours each one Strong (75+), Developing (50–74) or Needs support (<50). `buildInsights()` turns low scores and trends into sentences for the parent.

### 20. Why is the attention scoring rule-based and not machine learning?
ML needs a large labelled dataset (children with known diagnoses), which we don't have, and its decisions are hard to explain. Fixed rules are transparent: every point lost can be explained to a parent or examiner, the results are predictable, and the rules are easy to change. The same goes for the adaptive difficulty (3 right → level up, 2 wrong → level down). The two "smart" parts are clearly separated: **BKT** is a probabilistic model for maths knowledge (Q28–31), and **MediaPipe** is a pre-trained vision model we only use, not train (Q32).

### 21. How does the game itself help children with attention difficulties?
- One question per screen with big text, a calm background and no clutter.
- Instant feedback (green/red, sound) and short-term rewards (XP, streaks, badges), which help with motivation.
- A visible timer and only 10 questions per round, so each round stays short.
- A gentle nudge instead of a punishment when idle.
- A 10-second stretch break with a stick figure to copy after every round (movement helps restless children reset).
- Adaptive difficulty that avoids both boredom and frustration.

## JavaFX, threads, HTTP

### 22. How does the frontend talk to the backend? What if the backend is down?
`ApiClient` uses `java.net.http.HttpClient` for GET/POST, and Jackson's `ObjectMapper` converts JSON ↔ objects. If the server is down, `send()` throws an `IOException`. We catch it, show an Alert, and return `null`, which the screens handle, so the app never crashes.

### 23. Why `Platform.runLater`?
JavaFX controls may only be changed on the JavaFX Application Thread. Saving a round and loading the dashboard run on **background threads** so the UI never freezes. When they finish, `Platform.runLater(...)` hands the UI update (show the result screen, fill the table and chart) back to the JavaFX thread. `SoundPlayer` also plays on its own daemon thread.

### 24. How does the timer bar work?
`timeLeft` is a `DoubleProperty`. A `Timeline` with a `KeyValue` animates it from 1.0 to 0.0 over 30 s, and the progress bar is **bound** to it (`progressProperty().bind(timeLeft)`). A listener on `timeLeft` swaps the CSS class (`timer-ok` / `timer-warn` / `timer-danger`) to change the colour. When the Timeline finishes, `onTimeUp()` counts a time-out and costs a life.

### 25. How do the animations and sounds work?
`Effects` contains static helpers built from JavaFX transitions:
- pop = `ScaleTransition`;
- shake = `TranslateTransition`;
- confetti = 70 `Rectangle`s, each with a parallel translate + rotate;
- banners = zoom → pause → fade, in a `SequentialTransition`.

The effects are drawn on a transparent `effectsLayer` above the screen, with `setMouseTransparent(true)` so clicks pass through. `SoundPlayer` generates sine-wave beeps with `javax.sound.sampled` (no sound files) inside a try-with-resources block.

## Accounts, BKT and MediaPipe

### 26. Is this a real backend, or local storage?
It is a real backend. The JavaFX app stores nothing; every login, sign-up, round, badge and mastery value goes through the REST API to Spring Boot, which saves it in the H2 database file `backend/data/mathverse.mv.db`. You can open `http://localhost:8080/h2-console` and see the tables (`app_users`, `session_result`, `topic_mastery`, `user_badges`).

### 27. How does sign-up work, and how is a parent linked to a child?
`POST /api/register` → `AuthService.register()`:
- checks the username (3–20 characters, letters/numbers/-/_), the password length, and that the name is free;
- for a parent, it looks up the child's username, checks that it is a STUDENT, and stores its id in `linkedStudentId`.

Any problem throws `IllegalArgumentException`, which becomes a 400 with a message. On the client, `ApiClient.register()` turns that message into a `RegistrationFailedException`, and `SignUpScreen` shows it.

### 28. What is BKT, and why use it?
Bayesian Knowledge Tracing models whether a student has *learned* a skill, not just whether they got the last answer right. It keeps P(known) per topic and updates it with Bayes' rule after every answer. Its slip and guess parameters stop one lucky guess or one careless mistake from swinging the estimate too much. With 4 options a random guess is right 25% of the time, so P(guess) = 0.25. It is widely used in intelligent tutoring systems.

### 29. Walk through one BKT update.
Start with P(L) = 0.20 and a correct answer:
1. Probability of knowing it, given the correct answer: `0.20 × 0.9 / (0.20 × 0.9 + 0.80 × 0.25) = 0.18 / 0.38 = 0.47`.
2. Add the chance of learning from this practice: `0.47 + 0.53 × 0.10 = 0.53`.

A wrong answer from 0.53 gives `0.53 × 0.1 / (0.053 + 0.47 × 0.75) ≈ 0.13`, then `+ learning ≈ 0.22`. The topic counts as mastered at 0.95.

### 30. Is BKT machine learning?
BKT is a *probabilistic model*. In research its four parameters are usually fitted from many students' data (for example with expectation-maximisation), which is the "learning" part. We use fixed textbook-style values because we have no dataset. So the model is real Bayesian inference, but the parameters are set by hand and not trained.

### 31. How does BKT change the game?
`BktService.chooseTopic()` does a weighted random pick. Each topic's weight is `(1 − P(known)) + 0.15`, so weak topics come up much more often, while mastered ones still appear for review. In testing, an unstarted topic came up about 10 times more often than a mastered one. The child sees a skill map; the parent sees mastery bars and a "Maths focus" suggestion. The answers are sent with the round (`SessionResult.answers`, marked `@Transient`), and the server updates mastery one answer at a time.

### 32. What is MediaPipe and how is it used?
MediaPipe is Google's library for on-device machine-learning vision models. We use its **Face Landmarker**, a pre-trained neural network that finds 478 points on a face in each webcam frame. We did not train it; we only use its output. It runs in Python, because MediaPipe has no Java desktop version, as a small helper program (`attention-tracker/tracker.py`).

### 33. How do you decide "looking" vs "away"?
We compare the nose tip with the middle of the face. **Yaw** (left/right) is `(nose.x − middle of the cheeks) / face width`; **pitch** (up/down) uses the forehead and chin the same way. The first 30 frames set the child's normal "looking at the screen" position (calibration). If the head turns more than 0.16 of the face width sideways or 0.13 of the face height up/down, the state is AWAY. With no face at all it is NO_FACE. The values are smoothed so the state doesn't flicker.

### 34. How does the Java game get data from Python?
Inter-process communication over HTTP. The Python helper runs a tiny web server on `localhost:5050` that returns `{"state":"LOOKING"}`. `WebcamTracker.java` asks for it every 0.4 s on a daemon thread and stores the answer in `volatile` fields, which the JavaFX thread reads twice a second through a `Timeline`. An AWAY/NO_FACE period of 2+ s counts as one look-away; the game shows "Eyes on the question!" and the count goes into the focus score.

### 35. What about privacy, and what if there is no webcam?
Frames are processed in memory and immediately discarded: nothing is recorded, saved or sent, and the helper only listens on `127.0.0.1`. The parent sees a number (look-aways), never images. If the helper isn't running or there is no camera, `WebcamTracker` simply reports "OFF", `cameraUsed` is false, the dashboard shows "-" and the focus score ignores the camera. The tracker is entirely optional.

### 36. Is webcam head-pose real eye tracking?
No. It estimates **head direction**, not eye gaze. A child can look away with their eyes without turning their head, and lighting or glasses can affect detection. It is a reasonable, low-cost proxy that adds one more signal. That is another reason we never present the results as a diagnosis.

### Bonus: Is the login secure? Can the XP be cheated?
Passwords are plain text only for simplicity (a comment says so); a real app would hash them with BCrypt and use Spring Security with tokens. XP is calculated on the client, so the server checks it is between 0 and 100 per question. A real app would calculate the XP on the server from the individual answers.
