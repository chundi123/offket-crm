@echo off
REM This script navigates to the correct directory and starts the CRM
cd /d "%~dp0"
echo Current directory: %CD%
echo.
echo Starting CRM application...
echo.
powershell -ExecutionPolicy Bypass -File ".\start-crm-with-config.ps1"
pause

