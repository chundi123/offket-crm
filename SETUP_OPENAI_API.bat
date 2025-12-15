@echo off
REM OpenAI API Key Setup - Easy Launcher
REM This batch file runs the PowerShell setup script

echo.
echo ========================================
echo OpenAI API Key Setup
echo ========================================
echo.

REM Check if PowerShell is available
powershell -Command "Get-Host" >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: PowerShell is not available on this system.
    echo Please run setup-openai-api-key.ps1 manually.
    pause
    exit /b 1
)

REM Run the PowerShell script
powershell -ExecutionPolicy Bypass -File "%~dp0setup-openai-api-key.ps1"

pause

