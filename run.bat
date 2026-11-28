@echo off
setlocal
chcp 65001 >nul

rem Always work in the folder where this file is located.
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 goto no_java

if "%~1"=="" (
    set "INPUT=words.json"
) else (
    set "INPUT=%~1"
)

if not exist "%INPUT%" (
    echo [ERROR] File not found: %INPUT%
    echo Put words.json next to run.bat or drag another JSON file onto run.bat.
    pause
    exit /b 1
)

if not exist "gson-2.11.0.jar" (
    echo Downloading Gson...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar' -OutFile 'gson-2.11.0.jar'"
    if errorlevel 1 goto download_error
)

echo Compiling...
if not exist out mkdir out
javac -encoding UTF-8 -cp "gson-2.11.0.jar" -d out *.java
if errorlevel 1 goto compile_error

echo Running...
java -Dfile.encoding=UTF-8 -cp "out;gson-2.11.0.jar" ru.nikulin.crossword.Main "%INPUT%"
if errorlevel 1 goto run_error

echo.
pause
exit /b 0

:no_java
echo.
echo [ERROR] Java was not found.
echo Install JDK 17 or newer: https://adoptium.net/temurin/releases/?version=17
echo After installation, close this window and run run.bat again.
echo.
pause
exit /b 1

:download_error
echo.
echo [ERROR] Could not download Gson.
echo Download it manually:
echo https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar
echo Put gson-2.11.0.jar next to run.bat and try again.
pause
exit /b 1

:compile_error
echo.
echo [ERROR] Compilation failed. Read the messages above.
pause
exit /b 1

:run_error
echo.
echo [ERROR] The program finished with an error. Read the messages above.
pause
exit /b 1
