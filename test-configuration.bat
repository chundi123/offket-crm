@echo off
REM ENTERPRISE-GRADE: Configuration Verification Script for Windows
REM This script verifies that all required environment variables are set

echo ========================================
echo CRM System - Configuration Verification
echo ========================================
echo.

set ERRORS=0

REM Check Email Configuration
echo [1/3] Checking Email Configuration...
if "%MAIL_USERNAME%"=="" (
    echo   [ERROR] MAIL_USERNAME is not set
    set /a ERRORS+=1
) else (
    echo   [OK] MAIL_USERNAME: %MAIL_USERNAME%
)

if "%MAIL_PASSWORD%"=="" (
    echo   [ERROR] MAIL_PASSWORD is not set
    set /a ERRORS+=1
) else (
    echo   [OK] MAIL_PASSWORD: [HIDDEN]
)

echo.

REM Check Google OAuth Configuration
echo [2/3] Checking Google OAuth Configuration...
if "%GOOGLE_CLIENT_ID%"=="" (
    echo   [WARN] GOOGLE_CLIENT_ID is not set (OAuth will not work)
) else (
    echo   [OK] GOOGLE_CLIENT_ID: %GOOGLE_CLIENT_ID%
)

if "%GOOGLE_CLIENT_SECRET%"=="" (
    echo   [WARN] GOOGLE_CLIENT_SECRET is not set (OAuth will not work)
) else (
    echo   [OK] GOOGLE_CLIENT_SECRET: [HIDDEN]
)

echo.

REM Check GitHub OAuth Configuration
echo [3/3] Checking GitHub OAuth Configuration...
if "%GITHUB_CLIENT_ID%"=="" (
    echo   [WARN] GITHUB_CLIENT_ID is not set (OAuth will not work)
) else (
    echo   [OK] GITHUB_CLIENT_ID: %GITHUB_CLIENT_ID%
)

if "%GITHUB_CLIENT_SECRET%"=="" (
    echo   [WARN] GITHUB_CLIENT_SECRET is not set (OAuth will not work)
) else (
    echo   [OK] GITHUB_CLIENT_SECRET: [HIDDEN]
)

echo.
echo ========================================

if %ERRORS%==0 (
    echo [SUCCESS] All required configurations are set!
    echo.
    echo Email service: READY
    if not "%GOOGLE_CLIENT_ID%"=="" if not "%GOOGLE_CLIENT_SECRET%"=="" (
        echo Google OAuth: READY
    ) else (
        echo Google OAuth: NOT CONFIGURED (optional)
    )
    if not "%GITHUB_CLIENT_ID%"=="" if not "%GITHUB_CLIENT_SECRET%"=="" (
        echo GitHub OAuth: READY
    ) else (
        echo GitHub OAuth: NOT CONFIGURED (optional)
    )
    echo.
    echo You can now start the application with: mvn spring-boot:run
    exit /b 0
) else (
    echo [ERROR] Configuration incomplete!
    echo.
    echo Please run the setup script: setup-email-oauth.bat
    echo Or set environment variables manually (see OAUTH_EMAIL_SETUP.md)
    exit /b 1
)

