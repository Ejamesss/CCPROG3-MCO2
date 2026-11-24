@echo off
cd /d "%~dp0src"
javac -d ..\out *.java
if errorlevel 1 pause & exit /b 1
cd ..
java -cp out Main
