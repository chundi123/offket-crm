@echo off
echo ========================================
echo   Offket CRM - Quick Start
echo ========================================
echo.

REM Stop any existing Java processes
echo [1/4] Stopping existing services...
taskkill /F /IM java.exe >nul 2>&1
timeout /t 2 /nobreak >nul

REM Check MySQL
echo [2/4] Checking MySQL connection...
mysql -u root -pchandra@123 -e "USE crm_db; SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: MySQL is not running or connection failed!
    echo Please start MySQL and ensure database 'crm_db' exists.
    pause
    exit /b 1
)
echo   ✓ MySQL connection OK

REM Start Backend
echo [3/4] Starting Backend (Port 8080)...
cd /d "%~dp0"
start "CRM Backend" cmd /k "title CRM Backend - Port 8080 && mvn spring-boot:run"
timeout /t 5 /nobreak >nul
echo   ✓ Backend starting on port 8080 (wait 30-60 seconds for full startup)

REM Start Frontend
echo [4/4] Starting Frontend (Port 3000)...
cd frontend
if not exist node_modules (
    echo   Installing dependencies...
    call npm install
)
start "CRM Frontend" cmd /k "title CRM Frontend - Port 3000 && npm run dev"
cd ..
echo   ✓ Frontend starting on port 3000

echo.
echo ========================================
echo   Services Starting...
echo ========================================
echo.
echo Backend:  http://localhost:8080
echo Frontend: http://localhost:3000
echo Health:   http://localhost:8080/actuator/health
echo Swagger:  http://localhost:8080/swagger-ui.html
echo.
echo Default Admin Login:
echo   Email: admin@offket.com
echo   Password: admin123
echo.
echo Waiting for services to start (this may take 30-60 seconds)...
echo.
pause

