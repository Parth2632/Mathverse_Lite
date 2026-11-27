@echo off
REM One-time setup for the OPTIONAL webcam tracker (needs Python 3.10+ installed).
REM Creates attention-tracker\.venv and installs MediaPipe + OpenCV into it.

cd /d "%~dp0attention-tracker"
echo Creating a Python virtual environment...
python -m venv .venv || goto error
echo Installing MediaPipe and OpenCV (this can take a few minutes)...
".venv\Scripts\python.exe" -m pip install --upgrade pip
".venv\Scripts\python.exe" -m pip install -r requirements.txt || goto error
echo.
echo Done! start-mathverse.bat will now also start the webcam tracker.
pause
exit /b 0

:error
echo.
echo Setup failed. Is Python installed and on the PATH? The game still works without the tracker.
pause
exit /b 1
