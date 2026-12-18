@echo off
setlocal
cd /d "%~dp0"
java -jar target\elevator-simulator-1.0.0.jar %*
if errorlevel 1 echo Install JDK 17 or newer. Build with: mvn clean verify
pause
