#!/bin/bash

echo "========================================"
echo "    CBAM Backend Startup Script"
echo "========================================"
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher from https://adoptium.net/"
    exit 1
fi

echo "Java version:"
java -version
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven from https://maven.apache.org/"
    exit 1
fi

echo "Maven version:"
mvn -version
echo ""

# Get the directory where the script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# Navigate to the backend directory (script is already in the backend root)
BACKEND_PATH="$SCRIPT_DIR"
cd "$BACKEND_PATH"

if [ $? -ne 0 ]; then
    echo "ERROR: Could not navigate to backend directory: $BACKEND_PATH"
    exit 1
fi

echo "Current directory: $(pwd)"
echo ""

# Check if pom.xml exists
if [ ! -f "pom.xml" ]; then
    echo "ERROR: pom.xml not found in backend directory"
    exit 1
fi

# Check if target directory exists (dependencies might need to be installed)
if [ ! -d "target" ]; then
    echo "Installing dependencies..."
    echo "This may take a few minutes on first run..."
    echo ""
    
    mvn clean install -DskipTests
    if [ $? -ne 0 ]; then
        echo "ERROR: Failed to install dependencies"
        exit 1
    fi
    
    echo ""
    echo "Dependencies installed successfully!"
    echo ""
else
    echo "Dependencies already installed."
    echo ""
fi

# Start the Spring Boot server
echo "Starting the Spring Boot server..."
echo "The API will be available at http://localhost:8080/api"
echo "Press Ctrl+C to stop the server"
echo ""
echo "========================================"
echo ""

mvn spring-boot:run

