#!/bin/bash
# ENTERPRISE-GRADE: Configuration Verification Script
# This script verifies that all required environment variables are set

echo "========================================"
echo "CRM System - Configuration Verification"
echo "========================================"
echo ""

ERRORS=0

# Check Email Configuration
echo "[1/3] Checking Email Configuration..."
if [ -z "$MAIL_USERNAME" ]; then
    echo "  ❌ MAIL_USERNAME is not set"
    ERRORS=$((ERRORS + 1))
else
    echo "  ✅ MAIL_USERNAME: $MAIL_USERNAME"
fi

if [ -z "$MAIL_PASSWORD" ]; then
    echo "  ❌ MAIL_PASSWORD is not set"
    ERRORS=$((ERRORS + 1))
else
    PASSWORD_LENGTH=${#MAIL_PASSWORD}
    if [ "$PASSWORD_LENGTH" -lt 16 ]; then
        echo "  ⚠️  MAIL_PASSWORD length is $PASSWORD_LENGTH (should be 16 for Gmail App Password)"
    else
        echo "  ✅ MAIL_PASSWORD: [HIDDEN - Length: $PASSWORD_LENGTH]"
    fi
fi

echo ""

# Check Google OAuth Configuration
echo "[2/3] Checking Google OAuth Configuration..."
if [ -z "$GOOGLE_CLIENT_ID" ]; then
    echo "  ⚠️  GOOGLE_CLIENT_ID is not set (OAuth will not work)"
else
    echo "  ✅ GOOGLE_CLIENT_ID: $GOOGLE_CLIENT_ID"
fi

if [ -z "$GOOGLE_CLIENT_SECRET" ]; then
    echo "  ⚠️  GOOGLE_CLIENT_SECRET is not set (OAuth will not work)"
else
    echo "  ✅ GOOGLE_CLIENT_SECRET: [HIDDEN]"
fi

echo ""

# Check GitHub OAuth Configuration
echo "[3/3] Checking GitHub OAuth Configuration..."
if [ -z "$GITHUB_CLIENT_ID" ]; then
    echo "  ⚠️  GITHUB_CLIENT_ID is not set (OAuth will not work)"
else
    echo "  ✅ GITHUB_CLIENT_ID: $GITHUB_CLIENT_ID"
fi

if [ -z "$GITHUB_CLIENT_SECRET" ]; then
    echo "  ⚠️  GITHUB_CLIENT_SECRET is not set (OAuth will not work)"
else
    echo "  ✅ GITHUB_CLIENT_SECRET: [HIDDEN]"
fi

echo ""
echo "========================================"

if [ $ERRORS -eq 0 ]; then
    echo "✅ All required configurations are set!"
    echo ""
    echo "Email service: READY"
    if [ -n "$GOOGLE_CLIENT_ID" ] && [ -n "$GOOGLE_CLIENT_SECRET" ]; then
        echo "Google OAuth: READY"
    else
        echo "Google OAuth: NOT CONFIGURED (optional)"
    fi
    if [ -n "$GITHUB_CLIENT_ID" ] && [ -n "$GITHUB_CLIENT_SECRET" ]; then
        echo "GitHub OAuth: READY"
    else
        echo "GitHub OAuth: NOT CONFIGURED (optional)"
    fi
    echo ""
    echo "You can now start the application with: mvn spring-boot:run"
    exit 0
else
    echo "❌ Configuration incomplete!"
    echo ""
    echo "Please run the setup script:"
    echo "  Windows: setup-email-oauth.bat"
    echo "  Linux/Mac: ./setup-email-oauth.sh"
    echo ""
    echo "Or set environment variables manually (see OAUTH_EMAIL_SETUP.md)"
    exit 1
fi

