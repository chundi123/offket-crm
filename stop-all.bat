@echo off
echo Stopping Offket CRM Application...

echo.
echo Finding and stopping Java processes...

for /f "tokens=1" %%i in ('jps -l ^| findstr "eureka-server\|gateway\|crm"') do (
    echo Killing process %%i
    taskkill /PID %%i /F
)

echo.
echo Stopping any remaining processes on CRM ports...

for /f "tokens=5" %%i in ('netstat -ano ^| findstr ":8761"') do (
    echo Killing process on port 8761 with PID %%i
    taskkill /PID %%i /F
)

for /f "tokens=5" %%i in ('netstat -ano ^| findstr ":8080"') do (
    echo Killing process on port 8080 with PID %%i
    taskkill /PID %%i /F
)

REM Port 8081 removed - using 8080 only

for /f "tokens=5" %%i in ('netstat -ano ^| findstr ":3000"') do (
    echo Killing process on port 3000 with PID %%i
    taskkill /PID %%i /F
)

echo.
echo All services stopped!
echo.
echo Press any key to exit...
pause >nul