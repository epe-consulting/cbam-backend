@echo off
echo ========================================
echo    CBAM Backend Startup Script
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher from https://adoptium.net/
    pause
    exit /b 1
)

echo Java version:
java -version
echo.

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven from https://maven.apache.org/
    pause
    exit /b 1
)

echo Maven version:
mvn -version
echo.

REM Navigate to the backend directory
cd /d "%~dp0backend"
echo Current directory: %CD%
echo.

REM Check if pom.xml exists
if not exist "pom.xml" (
    echo ERROR: pom.xml not found in backend directory
    pause
    exit /b 1
)

REM Check if target directory exists (dependencies might need to be installed)
if not exist "target" (
    echo Installing dependencies...
    echo This may take a few minutes on first run...
    echo.
    mvn clean install -DskipTests
    if %errorlevel% neq 0 (
        echo ERROR: Failed to install dependencies
        pause
        exit /b 1
    )
    echo.
    echo Dependencies installed successfully!
    echo.
) else (
    echo Dependencies already installed.
    echo.
)

REM Start the Spring Boot server
echo Starting the Spring Boot server...
echo The API will be available at http://localhost:8080/api
echo Press Ctrl+C to stop the server
echo.
echo ========================================
echo.

mvn spring-boot:run

pause

