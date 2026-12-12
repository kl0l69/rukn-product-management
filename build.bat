@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
    echo Maven was not found. Install Maven 3.9+ and add it to PATH.
    pause
    exit /b 1
)
mvn clean package
if errorlevel 1 (
    echo Build failed. Review the Maven output above.
    pause
    exit /b 1
)
echo Build succeeded: target\ProductManagementSystem.jar
pause
