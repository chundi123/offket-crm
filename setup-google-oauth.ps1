# Google OAuth Setup Script for Windows
# This script helps you configure Google OAuth credentials

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Google OAuth Setup for OffketCRM" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Step 1: Create Google OAuth Credentials" -ForegroundColor Yellow
Write-Host ""
Write-Host "1. Go to: https://console.cloud.google.com/" -ForegroundColor White
Write-Host "2. Create a new project (or select existing)" -ForegroundColor White
Write-Host "3. Enable Google+ API or Google Identity API" -ForegroundColor White
Write-Host "4. Go to: APIs & Services > Credentials" -ForegroundColor White
Write-Host "5. Click: + CREATE CREDENTIALS > OAuth client ID" -ForegroundColor White
Write-Host "6. Application type: Web application" -ForegroundColor White
Write-Host "7. Add redirect URI: http://localhost:8080/login/oauth2/code/google" -ForegroundColor White
Write-Host "8. Copy your Client ID and Client Secret" -ForegroundColor White
Write-Host ""

$clientId = Read-Host "Enter your Google Client ID"
$clientSecret = Read-Host "Enter your Google Client Secret" -AsSecureString

# Convert secure string to plain text
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($clientSecret)
$plainClientSecret = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

if ([string]::IsNullOrWhiteSpace($clientId) -or [string]::IsNullOrWhiteSpace($plainClientSecret)) {
    Write-Host "Error: Client ID and Secret cannot be empty!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Setting environment variables..." -ForegroundColor Yellow

# Set environment variables for current session
$env:GOOGLE_CLIENT_ID = $clientId
$env:GOOGLE_CLIENT_SECRET = $plainClientSecret

Write-Host "✓ Environment variables set for current session" -ForegroundColor Green
Write-Host ""

# Option to set permanently
$setPermanent = Read-Host "Do you want to set these permanently? (y/n)"
if ($setPermanent -eq 'y' -or $setPermanent -eq 'Y') {
    Write-Host "Setting permanent environment variables (requires admin rights)..." -ForegroundColor Yellow
    
    try {
        [System.Environment]::SetEnvironmentVariable("GOOGLE_CLIENT_ID", $clientId, "User")
        [System.Environment]::SetEnvironmentVariable("GOOGLE_CLIENT_SECRET", $plainClientSecret, "User")
        Write-Host "✓ Environment variables set permanently" -ForegroundColor Green
    } catch {
        Write-Host "✗ Failed to set permanent variables. You may need to run as administrator." -ForegroundColor Red
        Write-Host "  You can set them manually in System Properties > Environment Variables" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Configuration Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "1. Restart your Spring Boot application" -ForegroundColor White
Write-Host "2. Test Google OAuth login at: http://localhost:3000/login" -ForegroundColor White
Write-Host ""
Write-Host "Note: If you didn't set permanent variables, you'll need to run this script" -ForegroundColor Yellow
Write-Host "      again each time you open a new terminal session." -ForegroundColor Yellow
Write-Host ""

