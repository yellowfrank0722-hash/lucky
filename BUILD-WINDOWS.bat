@echo off
setlocal
cd /d "%~dp0"

echo ==============================================
echo Farmer's Delight Paper - Build
echo Minecraft/Paper target: 26.4.1
echo Required: JDK 25+ and Gradle 9.x
echo ==============================================

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java was not found. Install JDK 25 or newer, then reopen this file.
  pause
  exit /b 1
)

echo.
echo [1/3] Java version:
java -version

echo.
echo [2/3] Checking Gradle...
where gradle >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Gradle was not found.
  echo Install Gradle 9.x, add its bin folder to PATH, and reopen this file.
  echo Official guide: https://gradle.org/install/
  pause
  exit /b 1
)
gradle --version

echo.
echo [3/3] Building plugin...
gradle clean build
if errorlevel 1 (
  echo.
  echo [ERROR] Build failed. Copy the complete error text and share it for troubleshooting.
  pause
  exit /b 1
)

set "JAR=build\libs\FarmersDelightPaper-0.4.0-alpha.jar"
if not exist "%JAR%" (
  echo [ERROR] Build finished but expected JAR was not found: %JAR%
  echo Check the build\libs folder.
  pause
  exit /b 1
)
copy /Y "%JAR%" "%~dp0FarmersDelightPaper-0.4.0-alpha.jar" >nul

echo.
echo [SUCCESS] JAR created:
echo %~dp0FarmersDelightPaper-0.4.0-alpha.jar
echo.
echo NOTE: This is a locally built plugin candidate, not yet tested on your Aternos server.
pause
