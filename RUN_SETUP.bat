@echo off
REM This script navigates to the correct directory and runs the setup
cd /d "%~dp0"
echo Current directory: %CD%
echo.
echo Running setup script...
echo.
powershell -ExecutionPolicy Bypass -File ".\setup-config.ps1"
pause

