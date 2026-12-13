@echo off
del "%APPDATA%\Microsoft\Windows\Start Menu\Programs\Startup\Discord Server Bot.lnk" 2>nul
powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='javaw.exe'\" | Where-Object { $_.CommandLine -like '*ServerBot.jar*' } | ForEach-Object { Stop-Process -Id $_.ProcessId }"
echo The bot is stopped and will no longer start by itself.
pause
