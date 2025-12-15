@echo off
REM --- Check for and run Maven command ---

echo Building and running the Travel Insurance Application...

REM Clean up previous build, compile, and run the Spring Boot app
REM The "clean install" ensures all dependencies and classes are up-to-date.
call mvn clean install
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Maven build failed. Please ensure Maven and Java 17+ are installed and configured.
    pause
    exit /b %errorlevel%
)

REM Run the Spring Boot application (will block the terminal until manually stopped)
echo.
echo Starting application on http://localhost:8080...
echo Press Ctrl+C to stop the server when you are done.
call mvn spring-boot:run
pause