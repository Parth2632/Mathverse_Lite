# MathVerse Lite

A maths game for **grade 6–7** students with attention difficulties (such as ADHD), plus a parent dashboard that shows **attention patterns**.
It is a college Java project with two parts: a **Spring Boot REST API** (the backend) and a **JavaFX desktop game** (the frontend).

```
MathVerse Lite
├── backend/            Spring Boot 3 + Spring Data JPA + H2 database   (port 8080)
├── frontend/           JavaFX 21 desktop game, talks to the backend over HTTP + JSON
├── attention-tracker/  OPTIONAL Python + Google MediaPipe webcam helper   (port 5050)
├── start-mathverse.bat one-click launcher for Windows
└── setup-tracker.bat   one-time setup for the webcam helper
```

**Is it a real backend?** Yes. All accounts, rounds, XP, badges and topic mastery are stored by the Spring Boot server in an H2 database file (`backend/data/mathverse.mv.db`). The JavaFX app keeps nothing locally; it only talks to the REST API. Anyone can create a new student or parent account from the login screen.

## Screenshots

**Login and sign-up**

<p>
  <img src="docs/screenshots/01-login.png" width="49%" alt="Login screen">
  <img src="docs/screenshots/02-signup.png" width="49%" alt="Sign-up screen">
</p>

**Student home:** rank, XP progress, badges and the BKT skill map.

<img src="docs/screenshots/03-home.png" width="80%" alt="Student home screen">

**The game:** one question at a time, lives, a timer bar, streak and XP, power-ups, and instant feedback.

<p>
  <img src="docs/screenshots/04a-quiz-question.png" width="49%" alt="Quiz question">
  <img src="docs/screenshots/04b-quiz-correct-answer.png" width="49%" alt="Correct answer feedback">
</p>

**End of a round:** stars, XP, badges, the focus score with its five parts and confidence, and a 7-second breathing break.

<img src="docs/screenshots/05-result-and-breathing-break.png" width="80%" alt="Round results and breathing break">

**Parent dashboard:** overall attention score and a summary that combines gameplay, webcam and BKT, plus the settings.

<img src="docs/screenshots/06-parent-dashboard-summary.png" width="80%" alt="Parent dashboard summary and settings">

**Question by question:** seconds per question (green = correct, red = wrong), with eyes on screen % and BKT mastery %. In this round, attention dipped on Q4 and Q7.

<img src="docs/screenshots/07-parent-dashboard-question-charts.png" width="80%" alt="Question-by-question charts">

**Attention profile** (behaviour + webcam) and the focus/accuracy trend across rounds.

<img src="docs/screenshots/08-parent-dashboard-profile-and-skills.png" width="80%" alt="Attention profile and trend chart">

<sub>The screenshots were taken with a test account (`riya`) on a temporary database, with simulated rounds.</sub>

## Prerequisites

- **JDK 17 or newer** (`java -version`)
- **Maven is optional.** Each project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`), which downloads Maven automatically the first time.
- An internet connection the **first** time only, so Maven can download the libraries.
- **No database to install.** H2 runs inside the backend and saves its data to `backend/data/`.

## Quick start on Windows (one click)

Double-click **`start-mathverse.bat`**. It opens the backend, starts the webcam helper (if it has been set up), waits until the backend is ready, then opens the game.
To stop, close the "MathVerse App", "MathVerse Backend" and webcam windows (press Q in the webcam window).

### Optional: webcam attention tracker (MediaPipe)

Needs **Python 3.10+**. Run **`setup-tracker.bat`** once: it creates `attention-tracker/.venv` and installs MediaPipe and OpenCV.
After that, `start-mathverse.bat` also starts the tracker. **The camera stays OFF** (light off) until a round starts **and** both of these are true:
1. the parent has not switched off *"Allow the focus camera"* in the dashboard's Settings card (it is on by default);
2. the child clicked *"OK, use the camera"* when asked before the round.

The camera switches off again when the round ends, or on its own if the game stops asking for 10 seconds. During a round the game shows "● Focused / Eyes wandering / ...".
Without it the game works exactly the same; the camera indicator just says "Camera: off".

Manual start: `cd attention-tracker` then `.venv\Scripts\python tracker.py` (add `--no-preview` to hide the camera window).

## How to run manually (backend FIRST, then frontend)

```powershell
cd backend
.\mvnw spring-boot:run
```

Wait for `Started MathVerseApplication`, then in a second terminal:

```powershell
cd frontend
.\mvnw javafx:run
```

(On macOS/Linux use `./mvnw`. With Maven installed, `mvn spring-boot:run` and `mvn javafx:run` also work.)

## Accounts

The database starts **empty**. On the login screen click *"New here? Create an account"*:

1. **Create the student first:** choose a username (3–20 letters, numbers, `-` or `_`) and a password (4+ characters).
2. **Then the parent:** choose a username and password, and type the **child's username** to link the two accounts.

**Usernames are unique.** The database has a unique constraint on the column, sign-up checks for duplicates, and names are stored in lower case, so `Alex` and `alex` are the same account. This matters because parents link to a child by username.
A student plays and sees their own rank, badges and skill map. A parent sees the linked child's dashboard (one child per parent).

**Optional demo data:** set `mathverse.demo-data=true` in `backend/src/main/resources/application.properties` and delete `backend/data`. The next start then creates `alex / 1234` (student, with 6 example rounds) and `parent / 1234`.
**To reset everything**, stop the backend and delete the `backend/data` folder.

## The game

- **Dark comic-book style:** a dark background with a red glow and halftone dots, "Bangers" comic lettering for headings (a free font, SIL Open Font License, in `frontend/src/main/resources/fonts`), a white speech-bubble question card, and tilted "POW"-style banners. Numbers use the clear Impact font, because Bangers' "7" looks like a "1".
- **5, 10 or 15 multiple-choice questions** per round (parent setting, default 10) across 7 grade 6–7 topics: integers, fractions, decimals, percentages, BODMAS, simple equations, HCF/LCM. Each topic has 3 difficulty levels.
- The wrong options are **common mistakes** (e.g. adding both the tops and the bottoms of fractions, or working BODMAS left to right).
- **3 lives** (hearts) and a **timer bar** per question that turns green → orange → red. The parent picks 20/30/45/60 seconds or **no timer** (default 30).
- **Adaptive difficulty (a rule, not ML):** 3 correct in a row → level up; 2 wrong in a row → level down.
- **XP:** 10/15/20 per correct answer at level 1/2/3, multiplied by the streak (×2 from 3 in a row, ×3 from 6). +5 if answered in under 10 s, half if a hint was used.
- **Ranks:** Rookie → Explorer (150 XP) → Problem Solver (500) → Math Ninja (1200) → Math Wizard (2500).
- **8 badges**, e.g. Hot Streak, Perfect Round, Laser Focus.
- **Power-ups:** one 50-50 (removes two wrong answers) and two Hints per round.
- **Effects:** confetti, floating "+XP", shake on a wrong answer, "LEVEL UP!" banners and simple sound effects (can be muted on the home screen).
- **Keys 1–4 / A–D** answer too.
- After each round there's a short **7-second breathing break**: one deep breath (in for 2 s, hold for 2 s, out for 3 s), with the steps and a countdown on screen. A breathing buddy grows a little while you breathe in and shrinks while you breathe out.
  - **The buddy picture:** the game first looks for a personal picture in `frontend/custom-images/` (`breathe-buddy.gif`, then `breathe-buddy.png`). That folder is **not uploaded to GitHub**, so it can hold characters you are allowed to use privately but not publish. Without it, the game uses the stretching picture in `src/main/resources/images/`.
- A **skill map** on the home screen shows how well each topic is known (see BKT below).

## Topic mastery: Bayesian Knowledge Tracing (BKT)

BKT is a well-known student model used in intelligent tutoring systems. For every student and topic it keeps **P(known)**, the probability that the topic has been learned. After each answer it is updated with Bayes' rule using 4 parameters:

| Parameter | Value | Meaning |
|---|---|---|
| P(init)  | 0.20 | Already knows the topic before practising |
| P(learn) | 0.10 | Learns it after one practice opportunity |
| P(slip)  | 0.10 | Knows it but makes a careless mistake |
| P(guess) | 0.25 | Doesn't know it but guesses right (1 in 4 options) |

```
correct:  P(known | correct) = P(L)(1 - S) / [ P(L)(1 - S) + (1 - P(L)) G ]
wrong:    P(known | wrong)   = P(L) S       / [ P(L) S       + (1 - P(L)) (1 - G) ]
then:     P(L) = P(known | answer) + (1 - P(known | answer)) T
```

A topic counts as **mastered at 95%**. BKT also picks the next question's topic with a **weighted random choice**: weaker topics come up more often, while mastered ones still appear now and then for review. Parents see the same mastery bars and a "Maths focus" suggestion. Code: `backend/.../service/BktService.java`.

## Attention tracking (what it does and does not do)

While the child plays, the game measures **behaviour signals** inspired by clinical attention tests (continuous performance tests):

| Signal | How it is measured |
|---|---|
| Idle | No mouse or keyboard input for 12 s → gentle "Still with me?" nudge |
| Window switching | The game window lost focus (the child went to another app) |
| Impulsive answers | Wrong **and** answered in under 2 s |
| Slow answers | More than 2× the child's own average time ("possible distraction") |
| Time-outs | The 30 s timer ran out |
| Speed variability | Standard deviation ÷ average of response times (big swings = attention coming and going) |
| Accuracy drop | Accuracy in the first half vs the second half of the round |
| Look-aways (webcam) | Eyes looking away, head turned, or no face for 2+ s = one look-away |
| Eyes on screen (webcam) | % of the time the state was LOOKING |
| Drowsiness and yawns (webcam) | Eyes closed 1.5+ s = drowsy event; mouth wide open 0.8+ s = yawn; blinks per minute |
| Restlessness (webcam) | How far the head moves every half second (fidgeting), 0–100 |
| Too close (webcam) | Face wider than half the camera image for 3+ s |

The server combines these signals into a **focus score (0–100)** and a 5-part **attention profile**: focus, sustained attention, impulse control, consistency and engagement. It also writes plain-language insights for the parent.

> **MathVerse does not diagnose ADHD.** No app can. It shows patterns a parent can watch over time and discuss with a doctor or teacher.

**How the webcam helper works:** `attention-tracker/tracker.py` reads the webcam with OpenCV and runs Google **MediaPipe Face Landmarker**. For each frame this gives 478 face points and 52 "blendshapes" (0–1 scores such as `eyeLookOutLeft`, `eyeBlinkRight`, `jawOpen`).
- **Head direction:** the nose tip compared with the middle of the face → HEAD_TURNED.
- **Eye gaze:** the eye-look blendshapes → EYES_AWAY, even when the head faces the screen.
- **Blinks, drowsiness, yawns:** the eye-blink and jaw-open blendshapes, timed.
- **Restlessness:** how far the nose moves every half second.
- **Too close:** the face width compared with the image width.

The first 40 frames set **this child's normal position** (calibration), because resting eye values differ from person to person. The helper serves everything at `http://localhost:5050/status`, and the Java class `WebcamTracker` reads it every 0.4 s on a background thread.
**Privacy:** frames are analysed in memory and thrown away. No video or image is ever saved or sent anywhere, and the parent only sees a count of look-aways.

## REST endpoints

| Method | URL                             | Purpose                                                  |
|--------|---------------------------------|----------------------------------------------------------|
| POST   | `/api/register`                 | Create a student, or a parent linked to a student (400 + message if invalid) |
| POST   | `/api/login`                    | Log in → user, XP, rank and badges (401 if wrong)        |
| GET    | `/api/questions/next?level=N&studentId=X` | Multiple-choice question; BKT picks the topic   |
| POST   | `/api/sessions`                 | Save a round (+ each answer's topic) → XP, focus score, badges; updates BKT |
| GET    | `/api/students/{id}/dashboard`  | Rounds + attention profile + insights + BKT mastery      |
| GET    | `/api/students/{id}/mastery`    | BKT mastery of each topic (skill map)                    |

```bash
curl -X POST http://localhost:8080/api/login -H "Content-Type: application/json" -d "{\"username\":\"alex\",\"password\":\"1234\"}"
curl "http://localhost:8080/api/questions/next?level=2"
curl http://localhost:8080/api/students/1/dashboard
```

You can look inside the database at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/mathverse`, user `sa`, empty password).

## Security note

Passwords are stored as **BCrypt hashes** (Spring's `spring-security-crypto` library; see `PasswordConfig` and `AuthService`). The database never contains a real password. Accounts created before hashing was added still work: their plain-text password is replaced with a hash the first time they log in.
Still simplified (a real app would add these): there are no login tokens or sessions, so the server does not check *who* is calling each endpoint.
XP is calculated on the client, so the server only checks that it is within a sensible range.

See **CONCEPTS.md** for where each Java concept is used, and **VIVA.md** for likely examiner questions.

## Parent dashboard: summary and question-by-question view

- **Overall attention score (0–100):** the average of every attention-profile score available. That's 5 behaviour scores, plus 3 webcam scores (eyes on screen, alertness, calmness) when the camera was used.
- **Attention summary:** a short report written by `ParentSummaryService`. It combines the behaviour in the game, the webcam (MediaPipe) and maths knowledge (BKT).
- **How a dip is explained:** a question counts as an *attention dip* if the timer ran out, the eyes were on the screen less than 60% of that question, or it took more than twice the child's usual time. **BKT then explains each dip.** If the topic's mastery is low, the question was probably just hard. If the child already knows the topic well, it looks more like a moment of lost focus.
- **Question-by-question charts** for the latest round, or any round you click in the table:
  - seconds per question, with green bars for correct and red for wrong;
  - eyes on screen % (webcam);
  - BKT mastery % of that question's topic straight after the answer.

  Each question is stored as a `QuestionResult` row (`GET /api/sessions/{id}/questions`).

## Parent settings and camera consent

The Settings card on the parent dashboard (`GET/PUT /api/students/{id}/settings`) controls:
- **Focus camera allowed?** **On by default**; the parent can switch it off. The child is still asked before each round and can choose *"Play without camera"*.
- **Questions per round:** 5, 10 or 15.
- **Time per question:** off, 20, 30, 45 or 60 s.

The child's home screen states honestly whether the camera is allowed.

## Unit tests

```powershell
cd backend
.\mvnw test
```

```powershell
cd frontend
.\mvnw test
```

That runs 28 tests: 19 backend and 9 frontend. The backend tests use a temporary in-memory database, so your real data in `backend/data` is never touched.

| Test class | What it checks |
|---|---|
| `BktServiceTest` | The BKT formula gives the worked-example values (0.20 → 0.526 after a correct answer), stays between 0 and 1, and reaches mastery after 6 correct answers in a row |
| `QuestionTest` | Every topic and level (4,200 random questions) gives 4 different options including the right answer; equations really solve; gcd/lcm/fraction helpers |
| `AuthServiceTest` | Passwords are hashed; wrong passwords are rejected; usernames are unique ignoring case; parent linking; old plain-text passwords are upgraded; settings default to camera OFF and are validated |
| `AttentionAndSummaryTest` | Focus score rules; webcam values only count when the camera was used; overall score; BKT explains dips (hard topic vs lost focus) |
| `QuizSessionTest` (frontend) | Level up/down, lives, round length, XP with streak and speed bonus, impulsive and slow answers, power-ups throwing the checked exception, answers sent in order |

## How the focus score is calculated (and why it is never a "free" 100)

The focus score for a round is a weighted average of **five measured parts** (each 0–100), not "100 minus problems":

| Part | Weight | Measured from |
|---|---|---|
| On task | 30% | Webcam: % of time looking at the screen. Without webcam: idle moments, window switches and time-outs per question |
| Steady speed | 25% | How much answer times vary (coefficient of variation; about 25% is normal for people) |
| Careful answers | 20% | Impulsive (fast and wrong) and very slow answers per question |
| Stamina | 15% | Whether accuracy drops in the second half of the round |
| Alertness | 10% | Webcam only: drowsy moments, yawns, sitting too close, fidgeting |

**Evidence adjustment:** `score = (answers × measured + 4 × 70) / (answers + 4)`. With few answers we can't be sure, so the score stays near a typical value of 70. A flawless 10-question round gives about **90**, and a flawless 15-question round about 93. The round's result shows the five parts and a **confidence** label:
- **Low:** fewer than 5 answers;
- **Medium:** no webcam, or fewer than 10 answers;
- **High:** webcam used and 10 or more answers.

## Logging out and leaving a round early

- **Log out** is always in the **top-right corner** of every screen after login, with "Signed in as …" on the left.
- A player can leave a round at any time, and **what they answered is saved**, not lost:
  - **Save & quit** (under the answers) saves and goes back to the home screen;
  - **Log out** in the middle of a round saves first;
  - **closing the window** in the middle of a round saves first.
- The round is stored with `completed = false` and shows as **"Left early"** in the parent's table. Its XP, BKT mastery and attention data still count. Because it has fewer answers, its focus score has less evidence (see the focus score section), and the parent summary says the round was left early. The *Perfect Round* badge needs a **full** round with every answer right.
