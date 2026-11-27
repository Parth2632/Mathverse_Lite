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
After that, `start-mathverse.bat` also starts the tracker, and the game shows "● Camera: focused / look here!".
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

## Demo login

| Username | Password | Role    | What you see                                              |
|----------|----------|---------|-----------------------------------------------------------|
| `alex`   | `1234`   | Student | Home screen (rank, XP, badges) → game → results + break   |
| `parent` | `1234`   | Parent  | Dashboard: attention profile, chart, insights, all rounds |

On first start the database is seeded with alex (560 XP, 3 badges, 6 past rounds showing improving focus, practice history for the skill map) and the parent.
**New accounts:** on the login screen click *"New here? Create an account"*. Students sign up with a username and password; parents also enter their child's username to link the accounts (so create the child's account first).
**To reset everything**, stop the backend and delete the `backend/data` folder.

## The game

- **10 multiple-choice questions** per round across 7 grade 6–7 topics: integers, fractions, decimals, percentages, BODMAS, simple equations, HCF/LCM. Each topic has 3 difficulty levels.
- The wrong options are **common mistakes** (e.g. adding both the tops and the bottoms of fractions, or working BODMAS left to right).
- **3 lives** (hearts) and a **30-second timer bar** per question that turns green → orange → red.
- **Adaptive difficulty (a rule, not ML):** 3 correct in a row → level up; 2 wrong in a row → level down.
- **XP:** 10/15/20 per correct answer at level 1/2/3, multiplied by the streak (×2 from 3 in a row, ×3 from 6). +5 if answered in under 10 s, half if a hint was used.
- **Ranks:** Rookie → Explorer (150 XP) → Problem Solver (500) → Math Ninja (1200) → Math Wizard (2500).
- **8 badges**, e.g. Hot Streak, Perfect Round, Laser Focus.
- **Power-ups:** one 50-50 (removes two wrong answers) and two Hints per round.
- **Effects:** confetti, floating "+XP", shake on a wrong answer, "LEVEL UP!" banners and simple sound effects (can be muted on the home screen).
- **Keys 1–4 / A–D** answer too.
- After each round there's a **10-second stretch break**: a stick figure shows three moves to copy.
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
| Look-aways (optional webcam) | MediaPipe finds the face; if the head turns away or the face is missing for 2+ s, that's one look-away |

The server combines these signals into a **focus score (0–100)** and a 5-part **attention profile**: focus, sustained attention, impulse control, consistency and engagement. It also writes plain-language insights for the parent.

> **MathVerse does not diagnose ADHD.** No app can. It shows patterns a parent can watch over time and discuss with a doctor or teacher.

**How the webcam helper works:** `attention-tracker/tracker.py` reads the webcam with OpenCV and runs Google **MediaPipe Face Landmarker**, which finds 478 points on the face. From the nose tip and the edges of the face it estimates where the head is pointing (left/right and up/down). The first frames set the "looking at the screen" position. It then serves `{"state": "LOOKING" | "AWAY" | "NO_FACE"}` at `http://localhost:5050/status`. The Java class `WebcamTracker` asks for that state on a background thread every 0.4 s.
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

Passwords are stored as plain text **only to keep the project simple**. A real app would hash them (BCrypt) and use Spring Security.
XP is calculated on the client, so the server only checks that it is within a sensible range.

See **CONCEPTS.md** for where each Java concept is used, and **VIVA.md** for likely examiner questions.
