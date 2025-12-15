@echo off
REM ENTERPRISE-GRADE: Email and OAuth Configuration Script for Windows
REM This script helps you set up environment variables for email and OAuth

echo ========================================
echo CRM System - Email & OAuth Setup
echo ========================================
echo.

REM Email Configuration
echo [1/4] Email Configuration (Required for Forgot Password)
echo.
set /p MAIL_USERNAME="Enter your Gmail address: "
set /p MAIL_PASSWORD="Enter your Gmail App Password (16 characters): "

if "%MAIL_USERNAME%"=="" (
    echo ERROR: Email address is required!
    exit /b 1
)

if "%MAIL_PASSWORD%"=="" (
    echo ERROR: App Password is required!
    echo.
    echo To generate Gmail App Password:
    echo 1. Go to: https://myaccount.google.com/apppasswords
    echo 2. Select "Mail" and "Other (Custom name)"
    echo 3. Enter "CRM System" as the name
    echo 4. Copy the 16-character password
    exit /b 1
)

echo.
echo [2/4] Google OAuth Configuration (Optional)
echo.
set /p GOOGLE_CLIENT_ID="Enter Google Client ID (or press Enter to skip): "
set /p GOOGLE_CLIENT_SECRET="Enter Google Client Secret (or press Enter to skip): "

echo.
echo [3/4] GitHub OAuth Configuration (Optional)
echo.
set /p GITHUB_CLIENT_ID="Enter GitHub Client ID (or press Enter to skip): "
set /p GITHUB_CLIENT_SECRET="Enter GitHub Client Secret (or press Enter to skip): "

echo.
echo [4/4] Setting Environment Variables...
echo.

REM Set environment variables for current session
setx MAIL_USERNAME "%MAIL_USERNAME%"
setx MAIL_PASSWORD "%MAIL_PASSWORD%"

if not "%GOOGLE_CLIENT_ID%"=="" (
    setx GOOGLE_CLIENT_ID "%GOOGLE_CLIENT_ID%"
)

if not "%GOOGLE_CLIENT_SECRET%"=="" (
    setx GOOGLE_CLIENT_SECRET "%GOOGLE_CLIENT_SECRET%"
)

if not "%GITHUB_CLIENT_ID%"=="" (
    setx GITHUB_CLIENT_ID "%GITHUB_CLIENT_ID%"
)

if not "%GITHUB_CLIENT_SECRET%"=="" (
    setx GITHUB_CLIENT_SECRET "%GITHUB_CLIENT_SECRET%"
)

echo.
echo ========================================
echo Configuration Complete!
echo ========================================
echo.
echo Environment variables have been set.
echo.
echo IMPORTANT: You need to restart your terminal/IDE for the
echo environment variables to take effect in new sessions.
echo.
echo For current session, variables are already set.
echo.
echo Next steps:
echo 1. Restart your terminal/IDE
echo 2. Run: mvn spring-boot:run
echo 3. Test forgot password to verify email works
echo 4. Test OAuth login (if configured)
echo.
pause

