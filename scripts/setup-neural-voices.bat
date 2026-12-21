@echo off
title OSRS Voice Translator - Setup Kokoro-82M Neural Voices (Free / Offline)
cd /d "%~dp0.."
echo ===========================================================================
echo  OSRS Voice Translator - Neural RPG Voices Setup - Kokoro-82M Apache 2.0
echo  Developer: CK8
echo  100%% Free, Offline, Unlimited neural character voices: PT-BR, EN, ES, FR, JA
echo ===========================================================================
echo.
set "VENV_DIR=%~dp0..\companion\neural\.venv"
set "MODEL_DIR=%~dp0..\companion\neural\models"

if not exist "%VENV_DIR%\Scripts\python.exe" (
    echo Creating isolated Python virtual environment...
    python -m venv "%VENV_DIR%"
)

echo Installing kokoro-onnx, numpy, and misaki[ja] for Japanese...
"%VENV_DIR%\Scripts\python.exe" -m pip install kokoro-onnx numpy "misaki[ja]"
if errorlevel 1 (
    echo Failed to install Python packages.
    pause
    exit /b 1
)

if not exist "%MODEL_DIR%" mkdir "%MODEL_DIR%"

if not exist "%MODEL_DIR%\kokoro-v1.0.onnx" (
    echo Downloading Kokoro-82M ONNX model ~310 MB open-source Apache 2.0...
    curl -L --fail "https://github.com/thewh1teagle/kokoro-onnx/releases/download/model-files-v1.0/kokoro-v1.0.onnx" -o "%MODEL_DIR%\kokoro-v1.0.onnx"
)

if not exist "%MODEL_DIR%\voices-v1.0.bin" (
    echo Downloading Kokoro-82M voices pack ~27 MB...
    curl -L --fail "https://github.com/thewh1teagle/kokoro-onnx/releases/download/model-files-v1.0/voices-v1.0.bin" -o "%MODEL_DIR%\voices-v1.0.bin"
)

echo.
echo Setup complete! Run scripts\launch-neural-voice-bridge.bat to use neural RPG voices!
pause
