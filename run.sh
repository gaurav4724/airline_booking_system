#!/bin/bash
# ============================================
# AirBooker Pro Desktop — Run Script
# ============================================

# Detect OS for classpath separator
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "win32" || "$OSTYPE" == "cygwin" ]]; then
    SEP=";"
else
    SEP=":"
fi

JAR="AirBookerPro-Desktop.jar"
MYSQL_JAR="lib/mysql-connector-j-8.0.33.jar"

if [ ! -f "$JAR" ]; then
    echo "AirBookerPro-Desktop.jar not found. Building first..."
    ./compile.sh
    if [ $? -ne 0 ]; then exit 1; fi
fi

echo "Starting AirBooker Pro Desktop..."
java -cp "${JAR}${SEP}${MYSQL_JAR}" com.airbooker.Main
