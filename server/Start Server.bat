@echo off
title Dragonhearth server
cd /d "%~dp0"
set "JAVA=H:\Servers\Minecraft\Dragonhearth\java\jdk-21.0.13+9-jre\bin\java.exe"

if not exist packwiz.json (
    echo First run of the auto-updater: removing the old mod files so the updater can manage them...
    del /q mods\*.jar 2>nul
)

echo Checking for pack updates...
"%JAVA%" -jar packwiz-installer-bootstrap.jar -g -s server https://raw.githubusercontent.com/ldshumway-beep/dragonhearth-pack/main/pack.toml
if errorlevel 1 (
    echo.
    echo The pack update failed, so the server was NOT started (starting without its mods could damage the world^).
    echo Check your internet connection and run this file again.
    pause
    exit /b 1
)

"%JAVA%" @user_jvm_args.txt @libraries/net/neoforged/neoforge/21.1.266/win_args.txt nogui
echo.
echo Server stopped.
pause
