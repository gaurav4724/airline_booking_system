@echo off
REM ============================================
REM AirBooker Pro Desktop — Windows Run Script
REM ============================================

set JAR=AirBookerPro-Desktop.jar
set MYSQL=lib\mysql-connector-j-8.0.33.jar

if not exist "%JAR%" (
    echo JAR not found. Please compile first using compile.bat
    pause
    exit /b 1
)

echo Starting AirBooker Pro Desktop...
java -cp "%JAR%;%MYSQL%" com.airbooker.Main
pause
