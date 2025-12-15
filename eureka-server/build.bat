@echo off
echo Building Eureka Server...

REM Clean and compile
call mvnw clean compile

REM Package the application
call mvnw package

echo Build completed. JAR file located in target directory.
echo To run the application: java -jar target/eureka-server-0.0.1-SNAPSHOT.jar