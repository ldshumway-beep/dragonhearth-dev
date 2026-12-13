@echo off
rem Makes the bot start in the background every time you sign in to Windows (a shortcut in your Startup folder).
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$s=(New-Object -ComObject WScript.Shell).CreateShortcut([Environment]::GetFolderPath('Startup')+'\Discord Server Bot.lnk'); $s.TargetPath='H:\Servers\Minecraft\Dragonhearth\java\jdk-21.0.13+9-jre\bin\javaw.exe'; $s.Arguments='-jar \"%~dp0ServerBot.jar\"'; $s.WorkingDirectory='%~dp0'; $s.WindowStyle=7; $s.Save()"
if errorlevel 1 (echo Could not create the shortcut. & pause & exit /b 1)
start "" "H:\Servers\Minecraft\Dragonhearth\java\jdk-21.0.13+9-jre\bin\javaw.exe" -jar "%~dp0ServerBot.jar"
echo.
echo Done. The bot is running in the background now and will start by itself whenever you sign in.
echo Its log is bot.log in this folder.
pause
