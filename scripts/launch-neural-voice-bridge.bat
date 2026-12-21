@echo off
title OSRS Voice Translator - Kokoro-82M Neural Voice Bridge (127.0.0.1:5055)
cd /d "%~dp0.."
set "VENV_PY=%~dp0..\companion\neural\.venv\Scripts\python.exe"
if not exist "%VENV_PY%" (
    echo Neural voices not installed yet. Run scripts\setup-neural-voices.bat first!
    pause
    exit /b 1
)
"%VENV_PY%" "%~dp0..\companion\neural\neural-voice-bridge.py" --port 5055
pause
