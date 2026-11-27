# MathVerse Lite

A simple maths practice app for children with ADHD, with a parent dashboard.
It is a college Java project: a **Spring Boot REST API** (backend) and a **JavaFX desktop app** (frontend).

```
MathVerse Lite
├── backend/   Spring Boot 3 + Spring Data JPA + H2 database   (port 8080)
└── frontend/  JavaFX 21 desktop client, talks to the backend over HTTP + JSON
```

## Prerequisites

- **JDK 17 or newer** (`java -version`)
- **Maven is optional.** Each project contains the Maven Wrapper (`mvnw` / `mvnw.cmd`), which downloads Maven automatically the first time.
  If Maven is installed, you can use `mvn` instead of `mvnw`.
- An internet connection the first time, so Maven can download the libraries.
- **No database to install.** H2 runs inside the backend and saves its data to `backend/data/`.

## Quick start on Windows (one click)

Double-click **`start-mathverse.bat`**. It opens the backend in one window, waits until it is ready, then opens the app.
To stop, close the "MathVerse App" window and the "MathVerse Backend" window.

## How to run manually (backend FIRST, then frontend)

**1. Start the backend** (terminal 1):

```powershell
cd backend
.\mvnw spring-boot:run
```

Wait until you see `Started MathVerseApplication`. The API runs at `http://localhost:8080/api`.

**2. Start the frontend** (terminal 2):

```powershell
cd frontend
.\mvnw javafx:run
```

(On macOS/Linux use `./mvnw`, and with installed Maven use `mvn spring-boot:run` and `mvn javafx:run`.)

## Demo login

| Username | Password | Role    | What you see                         |
|----------|----------|---------|--------------------------------------|
| `alex`   | `1234`   | Student | 8-question quiz, then a 10 s break   |
| `parent` | `1234`   | Parent  | Dashboard with Alex's sessions       |

The demo users and two example sessions are created automatically on the first start (`DataSeeder`).
To reset all data, stop the backend and delete the `backend/data` folder.

## Testing the API with curl

```bash
curl -X POST http://localhost:8080/api/login -H "Content-Type: application/json" -d "{\"username\":\"alex\",\"password\":\"1234\"}"
curl "http://localhost:8080/api/questions/next?level=2"
curl -X POST http://localhost:8080/api/sessions -H "Content-Type: application/json" -d "{\"studentId\":1,\"score\":6,\"total\":8,\"avgResponseTime\":2500,\"idleEvents\":1,\"rushedAnswers\":0,\"finalLevel\":2}"
curl http://localhost:8080/api/students/1/sessions
```

A wrong password returns **401** with `{"error":"Wrong username or password"}`.
You can look inside the database at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/mathverse`, user `sa`, empty password).

## REST endpoints

| Method | URL                               | Purpose                                   |
|--------|-----------------------------------|-------------------------------------------|
| POST   | `/api/login`                      | Log in, returns user info (or 401)        |
| GET    | `/api/questions/next?level=N`     | Random question for level 1-3             |
| POST   | `/api/sessions`                   | Save one session result                   |
| GET    | `/api/students/{id}/sessions`     | All sessions of a student + parent note   |

## How the app works

1. The student logs in and answers **8 questions**, one per screen, in a big font.
2. Each answer gets instant **green/red** feedback, and a **streak counter** shows correct answers in a row.
3. **Adaptive difficulty (a simple rule, not ML):** 3 correct in a row → level up, 2 wrong in a row → level down (levels 1-3).
4. **Attention signals.** These are behaviour-based stand-ins for eye tracking, not a diagnosis:
   - **Idle:** no key or mouse input for 15 s → a gentle "Still with me?" message, counted as an idle event.
   - **Response time** is measured for every question.
   - **Rushed:** answered in under 1.5 s *and* wrong.
   - **Possible distraction:** took more than 2× the average time so far.
5. After the session the result is saved, and a **10-second break** screen shows stars and a countdown.
6. The parent logs in and sees a table of sessions plus a short note (e.g. "Frequent idle events: consider shorter sessions").

> This app never "detects ADHD". It only shows simple behaviour signals such as possible distraction.

## Security note

Passwords are stored and compared as plain text **only to keep the project simple**.
A real app would hash passwords (e.g. BCrypt) and use Spring Security.

See **CONCEPTS.md** for where each Java concept is used, and **VIVA.md** for likely examiner questions.
