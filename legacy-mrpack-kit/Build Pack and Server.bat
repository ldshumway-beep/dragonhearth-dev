@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0Build-Pack-And-Server.ps1" %*
echo.
pause
