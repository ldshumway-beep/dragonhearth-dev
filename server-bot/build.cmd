@echo off
rem Build ServerBot.jar on Windows. Needs a JDK 21 (javac + jar) on PATH; the servers portable JRE has no javac.
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build
dir /s /b src\*.java > sources.txt
javac --release 21 -encoding UTF-8 -d build @sources.txt || (del sources.txt & pause & exit /b 1)
del sources.txt
jar cfm ServerBot.jar MANIFEST.MF -C build .
echo Built ServerBot.jar
pause
