@echo off
echo ========================================
echo   Offket CRM - Backend Startup Script
echo ========================================
echo.

REM Check if MySQL is running
echo [1/13] Checking MySQL connection...
mysql -u root -pchandra@123 -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo WARNING: MySQL might not be running. Please start MySQL first.
    echo.
)

REM Check if Kafka is running (optional check)
echo [2/13] Checking Kafka (optional)...
echo.

echo ========================================
echo Starting Microservices in Order...
echo ========================================
echo.

REM 1. Eureka Server (Must start first)
echo [3/13] Starting Eureka Server (Port 8761)...
cd eureka-server
start "Eureka Server" cmd /k "title Eureka Server && mvn spring-boot:run"
cd ..
timeout /t 20 /nobreak >nul
echo   ✓ Eureka Server starting...

REM 2. Auth Service
echo [4/13] Starting Auth Service (Port 8082)...
cd auth-service
start "Auth Service" cmd /k "title Auth Service && mvn spring-boot:run"
cd ..
timeout /t 10 /nobreak >nul
echo   ✓ Auth Service starting...

REM 3. API Gateway
echo [5/13] Starting API Gateway (Port 8080)...
cd gateway
start "API Gateway" cmd /k "title API Gateway && mvn spring-boot:run"
cd ..
timeout /t 10 /nobreak >nul
echo   ✓ API Gateway starting...

REM 4. Lead Service
echo [6/13] Starting Lead Service (Port 8083)...
cd lead-service
start "Lead Service" cmd /k "title Lead Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Lead Service starting...

REM 5. Deal Service
echo [7/13] Starting Deal Service (Port 8084)...
cd deal-service
start "Deal Service" cmd /k "title Deal Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Deal Service starting...

REM 6. Contact Service
echo [8/13] Starting Contact Service (Port 8085)...
cd contact-service
start "Contact Service" cmd /k "title Contact Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Contact Service starting...

REM 7. Ticket Service
echo [9/13] Starting Ticket Service (Port 8086)...
cd ticket-service
start "Ticket Service" cmd /k "title Ticket Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Ticket Service starting...

REM 8. Task Service
echo [10/13] Starting Task Service (Port 8087)...
cd task-service
start "Task Service" cmd /k "title Task Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Task Service starting...

REM 9. Notification Service
echo [11/13] Starting Notification Service (Port 8088)...
cd notification-service
start "Notification Service" cmd /k "title Notification Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Notification Service starting...

REM 10. Report Service
echo [12/13] Starting Report Service (Port 8089)...
cd report-service
start "Report Service" cmd /k "title Report Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Report Service starting...

REM 11. AI Service
echo [13/13] Starting AI Service (Port 8090)...
cd ai-service
start "AI Service" cmd /k "title AI Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ AI Service starting...

REM 12. Audit Service
echo [14/13] Starting Audit Service (Port 8091)...
cd audit-service
start "Audit Service" cmd /k "title Audit Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ Audit Service starting...

REM 13. WhatsApp Service
echo [15/13] Starting WhatsApp Service (Port 8092)...
cd whatsapp-service
start "WhatsApp Service" cmd /k "title WhatsApp Service && mvn spring-boot:run"
cd ..
timeout /t 8 /nobreak >nul
echo   ✓ WhatsApp Service starting...

echo.
echo ========================================
echo   All Services Started!
echo ========================================
echo.
echo Service URLs:
echo   - Eureka Dashboard:    http://localhost:8761 (admin/admin123)
echo   - API Gateway:         http://localhost:8080
echo   - Auth Service:        http://localhost:8082
echo   - Lead Service:        http://localhost:8083
echo   - Deal Service:        http://localhost:8084
echo   - Contact Service:     http://localhost:8085
echo   - Ticket Service:       http://localhost:8086
echo   - Task Service:         http://localhost:8087
echo   - Notification Service: http://localhost:8088
echo   - Report Service:       http://localhost:8089
echo   - AI Service:           http://localhost:8090
echo   - Audit Service:         http://localhost:8091
echo   - WhatsApp Service:      http://localhost:8092
echo.
echo API Documentation:
echo   - Swagger UI: http://localhost:8080/swagger-ui.html
echo.
echo Note: Services may take 30-60 seconds to fully start.
echo       Check Eureka Dashboard to verify all services are registered.
echo.
echo Press any key to exit this window (services will continue running)...
pause >nul

