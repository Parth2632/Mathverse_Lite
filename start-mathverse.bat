@echo off
REM One-click launcher for MathVerse Lite (Windows).
REM 1) starts the backend, 2) starts the optional webcam tracker (if set up), 3) starts the game.

echo Starting the MathVerse Lite backend...
start "MathVerse Backend" /d "%~dp0backend" cmd /k ""%~dp0backend\mvnw.cmd" spring-boot:run"

REM The webcam tracker is optional: it only starts if setup-tracker.bat has been run.
if exist "%~dp0attention-tracker\.venv\Scripts\python.exe" (
    echo Starting the webcam tracker...
    start "MathVerse Webcam Tracker" /d "%~dp0attention-tracker" "%~dp0attention-tracker\.venv\Scripts\python.exe" tracker.py
) else (
    echo Webcam tracker not set up - skipping it. Run setup-tracker.bat to enable it.
)

echo Waiting for the backend to be ready (this can take ~20 seconds)...
:wait
timeout /t 2 /nobreak >nul
curl -s -o nul "http://localhost:8080/api/questions/next?level=1" || goto wait

echo Backend is ready. Starting the game...
start "MathVerse App" /d "%~dp0frontend" cmd /k ""%~dp0frontend\mvnw.cmd" javafx:run"
