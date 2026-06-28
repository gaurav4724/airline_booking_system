#!/bin/bash
# ============================================
# AirBooker Pro Desktop — Build Script
# ============================================

echo "=========================================="
echo " AirBooker Pro Desktop — Building..."
echo "=========================================="

# Check if MySQL connector exists
if [ ! -f "lib/mysql-connector-j-8.0.33.jar" ]; then
    echo ""
    echo "ERROR: MySQL JDBC Driver not found!"
    echo "Please download mysql-connector-j-8.0.33.jar"
    echo "from: https://dev.mysql.com/downloads/connector/j/"
    echo "and place it in the 'lib/' folder."
    echo ""
    exit 1
fi

# Create output directories
mkdir -p out

# Compile all Java files
echo ""
echo "[1/2] Compiling Java source files..."

find src -name "*.java" > sources.txt

javac -cp "lib/mysql-connector-j-8.0.33.jar" \
      -d out \
      @sources.txt

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed!"
    rm -f sources.txt
    exit 1
fi
rm -f sources.txt

echo "       Compilation successful!"
echo ""
echo "[2/2] Creating executable JAR..."

# Create manifest
echo "Main-Class: com.airbooker.Main" > manifest.txt
echo "Class-Path: lib/mysql-connector-j-8.0.33.jar" >> manifest.txt

jar cfm AirBookerPro-Desktop.jar manifest.txt -C out .
rm -f manifest.txt

echo "       JAR created: AirBookerPro-Desktop.jar"
echo ""
echo "=========================================="
echo " BUILD SUCCESSFUL!"
echo " Run with: java -cp AirBookerPro-Desktop.jar:lib/mysql-connector-j-8.0.33.jar com.airbooker.Main"
echo " Or use: ./run.sh"
echo "=========================================="
