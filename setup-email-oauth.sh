#!/bin/bash
# ENTERPRISE-GRADE: Email and OAuth Configuration Script for Linux/Mac
# This script helps you set up environment variables for email and OAuth

echo "========================================"
echo "CRM System - Email & OAuth Setup"
echo "========================================"
echo ""

# Email Configuration
echo "[1/4] Email Configuration (Required for Forgot Password)"
echo ""
read -p "Enter your Gmail address: " MAIL_USERNAME
read -sp "Enter your Gmail App Password (16 characters): " MAIL_PASSWORD
echo ""

if [ -z "$MAIL_USERNAME" ]; then
    echo "ERROR: Email address is required!"
    exit 1
fi

if [ -z "$MAIL_PASSWORD" ]; then
    echo "ERROR: App Password is required!"
    echo ""
    echo "To generate Gmail App Password:"
    echo "1. Go to: https://myaccount.google.com/apppasswords"
    echo "2. Select 'Mail' and 'Other (Custom name)'"
    echo "3. Enter 'CRM System' as the name"
    echo "4. Copy the 16-character password"
    exit 1
fi

echo ""
echo "[2/4] Google OAuth Configuration (Optional)"
echo ""
read -p "Enter Google Client ID (or press Enter to skip): " GOOGLE_CLIENT_ID
read -sp "Enter Google Client Secret (or press Enter to skip): " GOOGLE_CLIENT_SECRET
echo ""

echo ""
echo "[3/4] GitHub OAuth Configuration (Optional)"
echo ""
read -p "Enter GitHub Client ID (or press Enter to skip): " GITHUB_CLIENT_ID
read -sp "Enter GitHub Client Secret (or press Enter to skip): " GITHUB_CLIENT_SECRET
echo ""

echo ""
echo "[4/4] Setting Environment Variables..."
echo ""

# Determine shell and add to appropriate config file
SHELL_CONFIG=""
if [ -n "$ZSH_VERSION" ]; then
    SHELL_CONFIG="$HOME/.zshrc"
elif [ -n "$BASH_VERSION" ]; then
    SHELL_CONFIG="$HOME/.bashrc"
else
    SHELL_CONFIG="$HOME/.profile"
fi

# Add to shell config
{
    echo ""
    echo "# CRM System - Email and OAuth Configuration"
    echo "export MAIL_USERNAME=\"$MAIL_USERNAME\""
    echo "export MAIL_PASSWORD=\"$MAIL_PASSWORD\""
    
    if [ -n "$GOOGLE_CLIENT_ID" ]; then
        echo "export GOOGLE_CLIENT_ID=\"$GOOGLE_CLIENT_ID\""
    fi
    
    if [ -n "$GOOGLE_CLIENT_SECRET" ]; then
        echo "export GOOGLE_CLIENT_SECRET=\"$GOOGLE_CLIENT_SECRET\""
    fi
    
    if [ -n "$GITHUB_CLIENT_ID" ]; then
        echo "export GITHUB_CLIENT_ID=\"$GITHUB_CLIENT_ID\""
    fi
    
    if [ -n "$GITHUB_CLIENT_SECRET" ]; then
        echo "export GITHUB_CLIENT_SECRET=\"$GITHUB_CLIENT_SECRET\""
    fi
} >> "$SHELL_CONFIG"

# Export for current session
export MAIL_USERNAME="$MAIL_USERNAME"
export MAIL_PASSWORD="$MAIL_PASSWORD"

if [ -n "$GOOGLE_CLIENT_ID" ]; then
    export GOOGLE_CLIENT_ID="$GOOGLE_CLIENT_ID"
fi

if [ -n "$GOOGLE_CLIENT_SECRET" ]; then
    export GOOGLE_CLIENT_SECRET="$GOOGLE_CLIENT_SECRET"
fi

if [ -n "$GITHUB_CLIENT_ID" ]; then
    export GITHUB_CLIENT_ID="$GITHUB_CLIENT_ID"
fi

if [ -n "$GITHUB_CLIENT_SECRET" ]; then
    export GITHUB_CLIENT_SECRET="$GITHUB_CLIENT_SECRET"
fi

echo ""
echo "========================================"
echo "Configuration Complete!"
echo "========================================"
echo ""
echo "Environment variables have been added to: $SHELL_CONFIG"
echo ""
echo "IMPORTANT: Run 'source $SHELL_CONFIG' or restart your terminal"
echo "for the variables to take effect in new sessions."
echo ""
echo "For current session, variables are already set."
echo ""
echo "Next steps:"
echo "1. Run: source $SHELL_CONFIG (or restart terminal)"
echo "2. Run: mvn spring-boot:run"
echo "3. Test forgot password to verify email works"
echo "4. Test OAuth login (if configured)"
echo ""

