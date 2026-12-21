@echo off
title OSRS Voice Translator - RuneLite Dev Launcher (CK8)
cd /d "%~dp0.."
echo ===================================================================
echo  OSRS Voice Translator - Official RuneLite Developer Launcher
echo  Developer: CK8
echo  Target Jagex Character: CK8
echo  Authenticate manually via RuneLite's official Jagex Auth panel.
echo ===================================================================
echo.
set "NEURAL_PY=%~dp0..\companion\neural\.venv\Scripts\python.exe"
set "NEURAL_MODEL=%~dp0..\companion\neural\models\kokoro-v1.0.onnx"

if exist "%NEURAL_PY%" if exist "%NEURAL_MODEL%" (
    echo Starting Kokoro-82M Neural Voice Bridge on http://127.0.0.1:5055 ...
    start "OSRS Neural Voice Bridge (Kokoro-82M)" cmd /k ""%NEURAL_PY%" "%~dp0..\companion\neural\neural-voice-bridge.py" --port 5055"
    goto :wait_bridge
)

echo Starting Local Windows Voice Bridge on http://127.0.0.1:5055 ...
start "OSRS Voice Bridge (127.0.0.1:5055)" powershell -NoExit -NoProfile -ExecutionPolicy Bypass -File "%~dp0..\companion\windows\voice-bridge.ps1" -Port 5055

:wait_bridge
timeout /t 3 /nobreak >nul
echo Launching RuneLite in official developer mode for CK8...
call gradlew.bat runCk8
pause
