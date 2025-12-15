@echo off
REM Update OpenAI API Key in application.yml - Easy Launcher

echo.
echo ========================================
echo Update OpenAI API Key in application.yml
echo ========================================
echo.

powershell -ExecutionPolicy Bypass -File "%~dp0update-application-yml-api-key.ps1"

pause

