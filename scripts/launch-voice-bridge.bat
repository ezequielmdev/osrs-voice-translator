@echo off
title Voice Helper - Local Windows Voice Bridge (CK8)
cd /d "%~dp0.."
powershell -NoExit -NoProfile -ExecutionPolicy Bypass -File "%~dp0..\companion\windows\voice-bridge.ps1" -Port 5055
pause
