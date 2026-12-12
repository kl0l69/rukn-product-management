@echo off
setlocal
cd /d "%~dp0"
if exist "target\ProductManagementSystem.jar" (
    where java >nul 2>nul
    if not errorlevel 1 (
        java -jar "target\ProductManagementSystem.jar"
        if not errorlevel 1 exit /b 0
        echo JAR launch failed. Trying the bundled Windows app image...
    )
)
if exist "dist\app-image\ProductManagementSystem\ProductManagementSystem.exe" (
    start "" "dist\app-image\ProductManagementSystem\ProductManagementSystem.exe"
    exit /b 0
)
if not exist "target\ProductManagementSystem.jar" (
    echo Application JAR is missing. Run build.bat first.
    pause
    exit /b 1
)
where java >nul 2>nul
if errorlevel 1 (
    echo Java was not found and the bundled app image is unavailable.
    echo Install JDK 17+ or run package.bat to build the Windows app image.
    pause
    exit /b 1
)
echo Application could not be started. Review the error above.
pause
