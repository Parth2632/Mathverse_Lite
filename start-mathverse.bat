@echo off
REM One-click launcher for MathVerse Lite (Windows).
REM 1) starts the backend in its own window, 2) waits until it answers, 3) starts the JavaFX app.

echo Starting the MathVerse Lite backend...
start "MathVerse Backend" /d "%~dp0backend" cmd /k ""%~dp0backend\mvnw.cmd" spring-boot:run"

echo Waiting for the backend to be ready (this can take ~20 seconds)...
:wait
timeout /t 2 /nobreak >nul
curl -s -o nul "http://localhost:8080/api/questions/next?level=1" || goto wait

echo Backend is ready. Starting the app...
start "MathVerse App" /d "%~dp0frontend" cmd /k ""%~dp0frontend\mvnw.cmd" javafx:run"
