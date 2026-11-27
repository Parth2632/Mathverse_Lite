# Viva questions (with short answers about THIS project)

## Overview

### 1. What does the project do?
It is a maths game for grade 6–7 students with attention difficulties. Each round has 5, 10 or 15 multiple-choice questions (parent setting) with lives, an optional timer, XP, ranks, badges and power-ups. While the child plays, the game measures attention signals. A parent dashboard turns them into a focus score, an attention profile, a trend chart and plain-language insights.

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
`AttentionService.calculateFocusScore()` builds it from **five measured parts**, each 0–100:
- **on task** (30%): webcam eyes-on-screen %, or idle moments, window switches and time-outs per question;
- **steady speed** (25%): coefficient of variation of answer times;
- **careful answers** (20%): impulsive and slow answers per question;
- **stamina** (15%): accuracy drop from the first half to the second half;
- **alertness** (10%, webcam only): drowsy moments, yawns, too close, fidgeting.

The weighted average is then adjusted for how much evidence there is: `(answers × measured + 4 × 70) / (answers + 4)`. Parts that can't be measured yet (e.g. fewer than 3 timed answers) count as a neutral 70. The parts and a confidence label (Low / Medium / High) are saved with the round and shown to the child and parent. See Q50 for why it was changed.

### 19. How is the attention profile built?
`buildProfile()` averages the last 5 rounds into 5 scores (0–100): focus, sustained attention (accuracy drop, slow answers and time-outs), impulse control (impulsive rate), consistency (variability) and engagement (idle + switches). The dashboard colours each one Strong (75+), Developing (50–74) or Needs support (<50). `buildInsights()` turns low scores and trends into sentences for the parent.

### 20. Why is the attention scoring rule-based and not machine learning?
ML needs a large labelled dataset (children with known diagnoses), which we don't have, and its decisions are hard to explain. Fixed rules are transparent: every point lost can be explained to a parent or examiner, the results are predictable, and the rules are easy to change. The same goes for the adaptive difficulty (3 right → level up, 2 wrong → level down). The two "smart" parts are clearly separated: **BKT** is a probabilistic model for maths knowledge (Q28–31), and **MediaPipe** is a pre-trained vision model we only use, not train (Q32).

### 21. How does the game itself help children with attention difficulties?
- One question per screen with big text, a calm background and no clutter.
- Instant feedback (green/red, sound) and short-term rewards (XP, streaks, badges), which help with motivation.
- A visible timer and only 10 questions per round, so each round stays short.
- A gentle nudge instead of a punishment when idle.
- A short 7-second breathing break after every round (one deep breath: in 2 s, hold 2 s, out 3 s). A long out-breath is a simple, widely used way to calm down.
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

### 33. Which webcam signals do you measure, and how?
The Face Landmarker gives 478 face points and 52 **blendshapes** (0–1 scores for facial movements). All rules are in `tracker.py`, checked in this order:
- **EYES_CLOSED:** `eyeBlink` (average of both eyes) above 0.45 *and* 0.3 above the child's normal value. Under 0.4 s it counts as a **blink**; over 1.5 s it counts as a **drowsy event**.
- **HEAD_TURNED:** the nose tip compared with the middle of the face. Yaw = `(nose.x − middle) / face width` more than 0.16, or pitch (with forehead and chin) more than 0.13.
- **EYES_AWAY:** the head faces the screen but the eye-look blendshapes (`eyeLookOut/In`, `eyeLookUp`, `eyeLookDown`) are clearly above normal. This is real eye-gaze direction.
- **NO_FACE:** nobody in front of the camera.
- **Yawn:** `jawOpen` above 0.55 for 0.8 s.
- **Restlessness:** every 0.5 s, how far the nose moved (as a share of face width), averaged and scaled to 0–100.
- **Too close:** the face is wider than half the image.

The first 40 frames set **this child's normal values** (calibration), because resting eye and head values differ between people. Values are smoothed so the state doesn't flicker.

### 34. How does the Java game get data from Python?
Inter-process communication over HTTP. The Python helper runs a tiny web server on `localhost:5050` that returns JSON with the state and running counters (blinks, yawns, drowsy events, movement). `WebcamTracker.java` asks every 0.4 s on a daemon thread and keeps `volatile` fields. It also remembers the counters at the start of the round, so the round's values are "now minus start". The JavaFX thread reads them twice a second through a `Timeline` and nudges the child:
- "Eyes on the question!" after a 2+ s look-away;
- "Sleepy? Quick stretch!" after a drowsy event;
- "sit back a little" after being too close for 3 s.

At the end of the round the values go to the server, which uses them in the focus score and in three extra profile scores: **Eyes on screen**, **Alertness** and **Calmness**.

### 35. What about privacy, and what if there is no webcam?
Frames are processed in memory and immediately discarded: nothing is recorded, saved or sent, and the helper only listens on `127.0.0.1`. The parent sees numbers, never images. If the helper isn't running or there is no camera, `WebcamTracker` reports "OFF", `cameraUsed` is false, the dashboard shows "-", and the focus score ignores the camera. The tracker is entirely optional.

### 36. How accurate is the webcam tracking?
It is a **proxy**. MediaPipe's blendshapes estimate eye direction from the eye-region shape, which is not a calibrated eye tracker: it can't say exactly *where* on the screen the child looks. Lighting, glasses and camera position affect it, and looking down at the keyboard is partly allowed on purpose. Restlessness also counts normal movement. That's why the thresholds are relative to each child's own calibration, and why the results are shown as patterns, never a diagnosis.

### 37. Which dataset does the project use?
**None.** Nothing in MathVerse is trained on a dataset:
- **Questions** are generated by code (random numbers per topic and level), not taken from a question bank.
- **BKT** uses four fixed, textbook-style parameters (P(init) 0.2, P(learn) 0.1, P(slip) 0.1, P(guess) 0.25). Only the Bayesian update formula runs. In research these values are usually fitted from many students' answers (e.g. public datasets like ASSISTments); we chose not to, to keep the project explainable.
- **The attention rules** (focus score, profile, insights) are hand-written thresholds.
- **MediaPipe's face model** *was* trained, but by Google on their own data. We download and use the ready-made model file without training it.

The only data in the project is what the students create while playing, stored in the H2 database.

### 38. How are usernames kept unique, and why does it matter?
Parents link to a child by typing the child's username, so two accounts with the same name would make the link ambiguous. Uniqueness is enforced in three places:
1. **The database:** `@Column(unique = true, nullable = false)` on `User.username`.
2. **The service:** `AuthService.register()` checks `findByUsername()` first and gives a friendly "That username is already taken." (400).
3. **Normalisation:** usernames are trimmed and stored in lower case, so `Alex`, `alex ` and `ALEX` are the same account, at both sign-up and login.

### 39. How is a student connected to the parent dashboard?
When a parent signs up, the server looks up the child's username, checks that it is a STUDENT, and stores the child's id in the parent's `linkedStudentId` column. When the parent logs in, `DashboardScreen` calls `GET /api/students/{linkedStudentId}/dashboard`. Limitations: one child per parent, and anyone who knows a child's username could link to it. A real app would use an invite code or the child's approval, plus proper authentication on every request.

### Bonus: Is the login secure? Can the XP be cheated?
Passwords are now **hashed with BCrypt** (see Q45). What is still simplified: there are no login tokens, so the server doesn't check who is calling each endpoint. A real app would add Spring Security with sessions or JWT. XP is calculated on the client, so the server only checks it is between 0 and 100 per question; a real app would calculate it on the server from the individual answers.

## Plausibility: what BKT and MediaPipe really calculate

### 40. What exactly does BKT calculate, and how believable is it?
For each student and topic it calculates **one number: P(known)**, the probability that the topic is learned, updated after every answer with Bayes' rule. BKT itself is a well-established model (Corbett & Anderson, 1994) used in real tutoring systems. In our version:
- **Fine:** the update maths is the standard formula, and it reacts sensibly to right and wrong answers. Slip and guess stop single lucky or careless answers from dominating.
- **Weak:**
  - The four parameters are hand-set, not fitted to data.
  - Topics are coarse (one "Fractions" covers all three levels).
  - Classic BKT assumes no forgetting.
  - With only a few answers per topic, the estimate moves quickly (e.g. 6 right answers already show about 100%).

So it is a reasonable *estimate*, best read as a trend ("getting stronger at Fractions"), not an exact percentage.

### 41. What exactly does MediaPipe calculate, and how believable is it?
MediaPipe itself only outputs **face points and blendshape scores**. It is a strong, widely used model, and finding the face and its landmarks is very reliable. Everything after that is **our rules**:
- head direction from the nose position;
- eye direction from the eye-look blendshapes;
- eyes closed from blink scores;
- yawns from jaw-open;
- restlessness from head movement;
- distance from face size.

How believable each one is:
- **Face present / head turned away / eyes closed:** fairly reliable.
- **Drowsiness (eyes closed for a long time):** based on a known fatigue measure (similar to PERCLOS), but our thresholds are simple.
- **Eye gaze:** approximate. It can say "eyes clearly to the side", not *where* on the screen the child is looking.
- **Restlessness:** a rough proxy, since normal movement also counts.

That is why we calibrate to each child, use 2-second rules instead of single frames, and present patterns, not a diagnosis.

### 42. How does the summary combine MediaPipe and BKT?
`ParentSummaryService` builds the summary from the attention profile, the webcam scores, BKT mastery and the latest round's questions. The most useful part is **explaining dips**. A question is a dip if it timed out, the eyes were on the screen less than 60% of it, or it took more than twice the median time. BKT then says *why it probably happened*:
- **low mastery** on that topic → "probably just hard";
- **high mastery** → "more likely a moment of lost focus", because the child knows this.

Neither model can tell these apart alone. Together they separate *difficulty* from *attention*.

### 43. What is the overall attention score?
The average of all available profile scores (0–100). That is the 5 behaviour scores (focus, sustained attention, impulse control, consistency, engagement), plus the 3 webcam scores (eyes on screen, alertness, calmness) if the camera was used. It is labelled Strong (75+), Developing (50–74) or Needs support (<50). It is a simple, explainable average, not a clinical scale.

### 44. Could we use only MediaPipe and BKT and drop the other signals?
We could, but it would make the app weaker:
- The webcam is **optional and fragile** (no camera, bad lighting, glasses, a child out of frame). Without the other signals there would be no attention data at all in those cases.
- Response-time variability and fast wrong answers are among the **best-supported** attention measures in research, and they need no camera.
- BKT measures **knowledge**, not attention, so on its own it can't say anything about focus.

The better design is the one we have: keep all signals, but give the parent **one score and one summary** instead of many separate numbers.

## Security, consent and testing

### 45. How are passwords stored?
As **BCrypt hashes**. `PasswordConfig` creates one `BCryptPasswordEncoder` bean (`@Configuration` + `@Bean`), and `AuthService` gets it by constructor injection:
- `register()` saves `passwordEncoder.encode(password)`;
- `login()` uses `passwordEncoder.matches(typed, storedHash)`.

BCrypt is **one-way** (the password can't be calculated back from the hash). It adds a random **salt**, so the same password gives different hashes, and it is deliberately **slow**, which makes guessing millions of passwords impractical. Accounts created before hashing still had plain text, so `login()` checks for that and replaces it with a hash after a successful login ("upgrade on login"), and nobody lost their account. We added only the small `spring-security-crypto` library, not full Spring Security.

### 46. How do you get consent for the webcam?
Two levels:
1. **The parent:** `cameraAllowed` is a setting that is **on by default**; the parent can switch it off in the dashboard (`PUT /api/students/{id}/settings`).
2. **The child:** before each round, `MainApp.startRound()` asks *"Can the focus camera watch this round?"*, and the child can choose *"Play without camera"*.

Only if both say yes does `WebcamTracker` send `POST /start` to the Python helper. The helper keeps the **camera physically off** (light off, state PAUSED) until then. It switches off on `POST /stop` at the end of the round, or after 10 seconds without requests (if the game crashes). The home screen tells the child whether the camera is allowed. This matters because the users are children and the data is about their behaviour.

### 47. What settings can the parent change, and why these?
Camera on/off, questions per round (5/10/15) and time per question (off/20/30/45/60 s). Shorter rounds and no time pressure are common adjustments for children with attention difficulties. `SettingsService` only accepts these values (anything else gives 400). The student gets the settings with their login, and `startRound()` fetches the newest ones before each round. New `User` columns use wrapper types (`Boolean`, `Integer`) because existing rows contain NULL; the getters turn NULL into the default.

### 48. How did you test the project?
28 automated **JUnit 5** tests (`mvnw test`):
- **Unit tests:** BKT formula, question generators (4,200 random questions), focus score, summary, game rules.
- **Integration tests** (`@SpringBootTest`): sign-up, login, hashing, settings. These use a temporary in-memory H2 database (`src/test/resources/application.properties`), so real data is never touched.

Tests use `assertEquals`, `assertTrue` and `assertThrows` (for example the checked `PowerUpUnavailableException`). We also checked all the screens and the REST endpoints with curl. In tests, `@Autowired` on fields is normal; the application itself uses constructor injection.

### 49. What is the difference between a unit test and an integration test here?
A **unit test** checks one class alone, quickly and without Spring or a database: `BktServiceTest`, `QuizSessionTest`, `QuestionTest`, `AttentionAndSummaryTest`. An **integration test** starts the real Spring application and database and checks that the pieces work together: `AuthServiceTest` goes service → repository → H2 database → BCrypt.

### 50. Why can't the focus score be 100? Isn't that unfair?
Our first version started at 100 and only subtracted points for problems it caught. So "no problem detected" became "perfect focus", which nothing actually proved. We changed it for two reasons:
1. **It is now built from measured parts.** Each part (on task, steady speed, careful answers, stamina, alertness) is calculated from real measurements and shown on screen. Every number can be explained.
2. **Evidence matters.** Ten questions are a small sample: a child could be lucky, or the camera could miss something. So the score is pulled towards a typical value of 70 in proportion to how little evidence there is. With 10 flawless answers this gives about 90, and more practice moves it higher. This is the same idea as shrinkage in statistics, where extreme results from small samples are not taken at face value. A confidence label tells the parent how much to trust each score.

It isn't unfair, because the same rule applies to everyone and a better round still always scores higher. It just stops the app claiming certainty it doesn't have.

### 51. What happens if a player leaves in the middle of a round?
The answers so far are saved. `BaseScreen` has an empty method `saveBeforeLeaving()`, and `QuizScreen` **overrides** it to send the unfinished round to the server. It is called from three places:
- the **Save & quit** button;
- `MainApp.logout()`, so the top-right **Log out** button saves first;
- `stage.setOnCloseRequest(...)`, when the window is closed.

`QuizSession.toResult()` sets `completed = isFinished()`, so the server stores it as "Left early". XP, BKT and attention data still count; the focus score has less evidence because there are fewer answers. A `saved` flag stops a round from being saved twice: for example, if the player logs out while a finished round is still being saved, it is not saved again, and the results screen is not shown on top of the login screen. This is overriding and polymorphism in action: `MainApp` calls `currentScreen.saveBeforeLeaving()` without knowing which screen it is.
