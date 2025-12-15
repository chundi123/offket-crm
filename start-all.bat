@echo off
echo Starting Offket CRM Application...

echo.
echo 1. Starting Eureka Server...
cd eureka-server
start "Eureka Server" cmd /k "mvn spring-boot:run"
timeout /t 15 /nobreak >nul

echo.
echo 2. Starting API Gateway...
cd ../gateway
start "API Gateway" cmd /k "mvn spring-boot:run"
timeout /t 15 /nobreak >nul

echo.
echo 3. Starting CRM Service...
cd ..
start "CRM Service" cmd /k "mvn spring-boot:run"
timeout /t 15 /nobreak >nul

echo.
echo 4. Starting Frontend...
cd frontend
start "Frontend" cmd /k "npm run dev"

echo.
echo All services started!
echo.
echo Access the application at: http://localhost:3000
echo Eureka Dashboard: http://localhost:8761 (admin/admin123)
echo API Documentation: http://localhost:8080/swagger-ui.html
echo.
echo Press any key to exit...
pause >nul