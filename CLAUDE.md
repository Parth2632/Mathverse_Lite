# CLAUDE.md – MathVerse Lite

College Java evaluation project: a maths game for grade 6–7 children with attention difficulties, plus a parent dashboard.
The student must **explain every line in a viva**, so code must stay simple, readable and beginner-level.

## Structure

| Folder | What | Port |
|---|---|---|
| `backend/` | Spring Boot 3.5 (Java 17), Spring Web + Data JPA + H2 (file DB in `backend/data/`) | 8080 |
| `frontend/` | JavaFX 21 desktop game (no FXML), talks to the backend with `java.net.http.HttpClient` + Jackson | – |
| `attention-tracker/` | Optional Python helper: OpenCV + Google MediaPipe Face Landmarker, serves `GET /status`, `POST /start`, `POST /stop` | 5050 |
| `start-mathverse.bat` | Starts backend → webcam tracker → game | |
| `setup-tracker.bat` | One-time: creates `attention-tracker/.venv` and installs `requirements.txt` | |
| `README.md`, `CONCEPTS.md`, `VIVA.md` | User docs, concept → file map, 51 viva Q&As. **Update them with every feature change.** | |

Backend layers: `controller → service → repository → entity`, plus `dto/`, `model/` (Question classes, Rank, Badge enums), `config/`, `exception/`.
Key services: `AuthService` (BCrypt), `QuestionService` + 7 `Question` subclasses, `BktService` (fixed-parameter BKT, no training), `AttentionService` (focus score from 5 measured parts + evidence shrinkage, profile, insights), `ParentSummaryService` (combined summary, dips explained via BKT), `ProgressService` (XP/badges), `SettingsService`, `SessionService`.
Frontend: `MainApp`, `ApiClient` (all HTTP), `WebcamTracker`, `logic/QuizSession` (game rules, no UI), `ui/BaseScreen` (abstract; top bar with Log out) → Login, SignUp, Home, Quiz, Result, Dashboard screens; `styles.css` (dark comic theme, "Bangers" font for words only; numbers use Impact because Bangers' 7 looks like 1).

## Commands (Windows, PowerShell, from the project root)

- Everything: `.\start-mathverse.bat`
- Backend: `cd backend; .\mvnw.cmd spring-boot:run` (wait for "Started MathVerseApplication")
- Game: `cd frontend; .\mvnw.cmd javafx:run`
- Webcam helper: `cd attention-tracker; .\.venv\Scripts\python.exe tracker.py` (`--no-preview` hides its window)
- Tests: `cd backend; .\mvnw.cmd test` (20 tests, in-memory DB) and `cd frontend; .\mvnw.cmd test` (10 tests)
- Maven is **not on PATH**; always use the wrapper (`mvnw.cmd`). JDK 26 is installed; code targets Java 17.

## Code rules (from the original brief – keep them)

- No Lombok, no FXML, no Java streams, no advanced patterns, no Spring Security filters (only `spring-security-crypto` for BCrypt).
- Constructor injection only (no field `@Autowired` in app code; tests may use it).
- Every class has a short header comment saying what it does and which concept it shows; Spring annotations get a one-line comment the first time they appear.
- Simple, explainable rules – never claim the app detects/diagnoses ADHD ("attention patterns", "possible distraction").
- New `User`/`SessionResult` columns must be **wrapper types** (`Boolean`/`Integer`) with defaulting getters, because `ddl-auto=update` adds NULL to existing rows.

## Important rules for working here

- **Never delete `backend/data/` (the real database) or reset it without asking the user** – it holds their accounts.
  For UI/integration testing, start the backend on a temporary DB:
  `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:file:<temp folder>/testdb"`
- `frontend/custom-images/` is **git-ignored** and holds the user's personal breathing GIF (Om Nom – trademarked, must not go into the public repo). The game falls back to `src/main/resources/images/stretch-buddies.png`.
- Don't add copyrighted characters (e.g. Spider-Man) to the repo.
- Webcam: camera is ON by default (parent can switch it off in Settings); the child is still asked before each round; the tracker keeps the camera physically off until `POST /start` and auto-stops after 10 s without requests.
- Demo data is off (`mathverse.demo-data=false` in `application.properties`).
- In this environment, Bash heredocs containing apostrophes fail – write multi-line edit scripts to a file first, then run them with `attention-tracker\.venv\Scripts\python.exe`.
- GitHub: `https://github.com/Parth2632/Mathverse_Lite` (branch `main`); the user has asked for changes to be pushed there.
