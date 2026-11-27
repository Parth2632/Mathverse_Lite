# MathVerse Lite

A maths game for **grade 6–7** students with attention difficulties (such as ADHD), plus a parent dashboard that shows **attention patterns**.
It is a college Java project with two parts: a **Spring Boot REST API** (the backend) and a **JavaFX desktop game** (the frontend).

```
MathVerse Lite
├── backend/   Spring Boot 3 + Spring Data JPA + H2 database   (port 8080)
├── frontend/  JavaFX 21 desktop game, talks to the backend over HTTP + JSON
└── start-mathverse.bat   one-click launcher for Windows
```

## Prerequisites

- **JDK 17 or newer** (`java -version`)
- **Maven is optional.** Each project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`), which downloads Maven automatically the first time.
- An internet connection the **first** time only, so Maven can download the libraries.
- **No database to install.** H2 runs inside the backend and saves its data to `backend/data/`.

## Quick start on Windows (one click)

Double-click **`start-mathverse.bat`**. It opens the backend in one window, waits until it is ready, then opens the game.
To stop, close the "MathVerse App" and "MathVerse Backend" windows.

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

On first start the database is seeded with alex (560 XP, 3 badges, 6 past rounds showing improving focus) and the parent.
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
- After each round there's a **10-second "brain break"** with a breathing bubble.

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

The server combines these signals into a **focus score (0–100)** and a 5-part **attention profile**: focus, sustained attention, impulse control, consistency and engagement. It also writes plain-language insights for the parent.

> **MathVerse does not diagnose ADHD.** No app can. It shows patterns a parent can watch over time and discuss with a doctor or teacher.

## REST endpoints

| Method | URL                             | Purpose                                                  |
|--------|---------------------------------|----------------------------------------------------------|
| POST   | `/api/login`                    | Log in → user, XP, rank and badges (401 if wrong)        |
| GET    | `/api/questions/next?level=N`   | Random multiple-choice question for level 1–3            |
| POST   | `/api/sessions`                 | Save a round → XP, focus score, new badges, rank-up      |
| GET    | `/api/students/{id}/dashboard`  | Rounds + attention profile + insights for the parent     |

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
