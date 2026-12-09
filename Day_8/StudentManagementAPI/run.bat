@echo off
setlocal
cd /d "%~dp0"

if exist "target\student-management-api-1.0-SNAPSHOT.jar" (
    java -jar "target\student-management-api-1.0-SNAPSHOT.jar"
) else (
    mvn clean package
    if errorlevel 1 (
        echo.
        echo Maven could not build the application.
        pause
        exit /b 1
    )
    java -jar "target\student-management-api-1.0-SNAPSHOT.jar"
)
