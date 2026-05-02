@echo off
cd /d %~dp0
javac -d bin src\calendar\*.java
java -cp bin calendar.Main
pause
