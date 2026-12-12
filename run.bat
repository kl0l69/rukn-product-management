@echo off
setlocal
cd /d "%~dp0"
if exist "runtime\bin\java.exe" (
  "runtime\bin\java.exe" -jar "ProductManagementSystem.jar"
  if not errorlevel 1 exit /b 0
  echo Bundled runtime failed. Trying installed Java...
)
where java >nul 2>nul
if errorlevel 1 (
 echo Java 17 or newer was not found. Install a 64-bit JDK 17+ to use the fallback.
 pause
 exit /b 1
)
java -jar "ProductManagementSystem.jar"
if errorlevel 1 pause
