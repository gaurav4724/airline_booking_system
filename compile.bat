@echo off
REM ============================================
REM AirBooker Pro Desktop — Windows Build Script
REM ============================================

echo ==========================================
echo  AirBooker Pro Desktop - Building...
echo ==========================================

if not exist "lib\mysql-connector-j-8.0.33.jar" (
    echo.
    echo ERROR: MySQL JDBC Driver not found!
    echo Please download mysql-connector-j-8.0.33.jar
    echo from: https://dev.mysql.com/downloads/connector/j/
    echo and place it in the lib\ folder.
    echo.
    pause
    exit /b 1
)

if not exist "out" mkdir out

echo.
echo [1/2] Compiling Java source files...

dir /s /b src\*.java > sources.txt

javac -cp "lib\mysql-connector-j-8.0.33.jar" -d out @sources.txt

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Compilation failed!
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo        Compilation successful!
echo.
echo [2/2] Creating executable JAR...

echo Main-Class: com.airbooker.Main > manifest.txt
echo Class-Path: lib/mysql-connector-j-8.0.33.jar >> manifest.txt

jar cfm AirBookerPro-Desktop.jar manifest.txt -C out .
del manifest.txt

echo        JAR created: AirBookerPro-Desktop.jar
echo.
echo ==========================================
echo  BUILD SUCCESSFUL!
echo  Run with: run.bat
echo ==========================================
pause
