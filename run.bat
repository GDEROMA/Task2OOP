@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 --release 17 -d out src\Main.java src\com\cgvsu\bezier\*.java
if errorlevel 1 goto failed
java -cp out Main
if errorlevel 1 goto failed
exit /b 0
:failed
pause
exit /b 1
