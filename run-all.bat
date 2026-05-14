@echo off
setlocal enabledelayedexpansion
for /f "usebackq delims=" %%a in (".env") do set %%a
start "Scrapper" cmd /k "java -jar scrapper\target\scrapper-0.0.1.jar"
timeout /t 5 /nobreak >nul
start "Bot" cmd /k "java -jar bot\target\bot-0.0.1.jar"
echo Both apps started. Close windows to stop.
