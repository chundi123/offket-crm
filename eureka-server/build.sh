#!/bin/bash

echo "Building Eureka Server..."

# Clean and compile
./mvnw clean compile

# Package the application
./mvnw package

echo "Build completed. JAR file located in target directory."
echo "To run the application: java -jar target/eureka-server-0.0.1-SNAPSHOT.jar"