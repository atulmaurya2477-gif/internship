@echo off
setlocal
cd /d "%~dp0"

where mvn >nul 2>nul
if errorlevel 1 (
    echo Maven is not available in PATH.
    echo Install Maven or open this project in VS Code with Maven configured.
    pause
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo Java is not available in PATH.
    echo Install JDK 17 or newer and try again.
    pause
    exit /b 1
)

echo Starting Course Registration System...
echo Open http://localhost:8080/ in a browser.
start "" powershell -NoProfile -Command "Start-Sleep -Seconds 8; Start-Process 'http://localhost:8080/'"
mvn compile exec:java
pause
