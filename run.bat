@echo off
setlocal
cd /d "%~dp0"
if exist "runtime\bin\java.exe" if exist "ProductManagementSystem.jar" (
  "runtime\bin\java.exe" -jar "ProductManagementSystem.jar"
  if not errorlevel 1 exit /b 0
  echo Bundled runtime failed. Trying installed Java...
)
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
if exist "ProductManagementSystem.jar" (
  where java >nul 2>nul
  if not errorlevel 1 (
    java -jar "ProductManagementSystem.jar"
    if not errorlevel 1 exit /b 0
  )
)
where java >nul 2>nul
if errorlevel 1 (
 echo Java 17 or newer was not found. Install a JDK 17+ or use the portable release ZIP.
 pause
 exit /b 1
)
echo Application could not be started. Review the error above.
pause
