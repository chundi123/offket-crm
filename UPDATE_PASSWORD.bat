@echo off
REM Quick script to update Gmail App Password
REM Run this AFTER you've generated your App Password from Google

echo ========================================
echo Update Gmail App Password
echo ========================================
echo.
echo This script will help you update the email password in application.yml
echo.
echo IMPORTANT: You must generate a Gmail App Password first!
echo Go to: https://myaccount.google.com/apppasswords
echo.
pause

cd /d "%~dp0"
powershell -ExecutionPolicy Bypass -File "update-email-password.ps1"

pause

