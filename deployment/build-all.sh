#!/bin/bash

echo "Building all Lambda functions..."

# Build Feedback Handler
echo "Building Feedback Handler..."
cd ../feedback-handler
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "Failed to build Feedback Handler"
    exit 1
fi

# Build Critical Alert
echo "Building Critical Alert Handler..."
cd ../critical-alert
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "Failed to build Critical Alert Handler"
    exit 1
fi

# Build Report Generator
echo "Building Report Generator..."
cd ../report-generator
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "Failed to build Report Generator"
    exit 1
fi

echo "All Lambda functions built successfully!"