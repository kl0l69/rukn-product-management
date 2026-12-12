@echo off
setlocal
cd /d "%~dp0"
set "JPACKAGE="
where jpackage >nul 2>nul
if not errorlevel 1 set "JPACKAGE=jpackage"
if not defined JPACKAGE if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jpackage.exe" set "JPACKAGE=%JAVA_HOME%\bin\jpackage.exe"
if not defined JPACKAGE (
    echo jpackage was not found. Use a full JDK 17+ installation and set JAVA_HOME.
    pause
    exit /b 1
)
if not exist "assets\pms.ico" (
    echo Application icon is missing: assets\pms.ico
    pause
    exit /b 1
)
if not exist "target\ProductManagementSystem.jar" (
    echo Application JAR is missing. Run build.bat first.
    pause
    exit /b 1
)
if not exist "dist\input" mkdir "dist\input"
if not exist "dist\app-image" mkdir "dist\app-image"
if exist "dist\app-image\ProductManagementSystem" rmdir /s /q "dist\app-image\ProductManagementSystem"
copy /Y "target\ProductManagementSystem.jar" "dist\input\ProductManagementSystem.jar" >nul
"%JPACKAGE%" --type app-image --input "dist\input" --dest "dist\app-image" --name ProductManagementSystem --app-version 1.0.0 --vendor "Borg El Arab Technological University" --main-jar ProductManagementSystem.jar --main-class com.pms.Launcher --icon "assets\pms.ico"
if errorlevel 1 (
    echo jpackage failed. Confirm JDK 17+ and assets\pms.ico are available.
    pause
    exit /b 1
)
echo App image created at dist\app-image\ProductManagementSystem\ProductManagementSystem.exe
echo Installer generation requires WiX Toolset 3.x on a JDK 17 build machine.
pause
