# PowerShell script to set up OAuth and Email environment variables
# Run this script before starting the application

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "OAuth & Email Configuration Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Google OAuth Setup
Write-Host "Google OAuth Configuration:" -ForegroundColor Yellow
Write-Host "1. Go to: https://console.cloud.google.com/apis/credentials" -ForegroundColor Gray
Write-Host "2. Create OAuth 2.0 Client ID" -ForegroundColor Gray
Write-Host "3. Add redirect URI: http://localhost:8080/login/oauth2/code/google" -ForegroundColor Gray
Write-Host ""
$googleClientId = Read-Host "Enter Google Client ID (or press Enter to skip)"
if ($googleClientId) {
    $env:GOOGLE_CLIENT_ID = $googleClientId
    Write-Host "✓ Google Client ID set" -ForegroundColor Green
} else {
    Write-Host "⚠ Google Client ID skipped" -ForegroundColor Yellow
}

$googleClientSecret = Read-Host "Enter Google Client Secret (or press Enter to skip)"
if ($googleClientSecret) {
    $env:GOOGLE_CLIENT_SECRET = $googleClientSecret
    Write-Host "✓ Google Client Secret set" -ForegroundColor Green
} else {
    Write-Host "⚠ Google Client Secret skipped" -ForegroundColor Yellow
}

Write-Host ""

# GitHub OAuth Setup
Write-Host "GitHub OAuth Configuration:" -ForegroundColor Yellow
Write-Host "1. Go to: https://github.com/settings/developers" -ForegroundColor Gray
Write-Host "2. Create new OAuth App" -ForegroundColor Gray
Write-Host "3. Add callback URL: http://localhost:8080/login/oauth2/code/github" -ForegroundColor Gray
Write-Host ""
$githubClientId = Read-Host "Enter GitHub Client ID (or press Enter to skip)"
if ($githubClientId) {
    $env:GITHUB_CLIENT_ID = $githubClientId
    Write-Host "✓ GitHub Client ID set" -ForegroundColor Green
} else {
    Write-Host "⚠ GitHub Client ID skipped" -ForegroundColor Yellow
}

$githubClientSecret = Read-Host "Enter GitHub Client Secret (or press Enter to skip)"
if ($githubClientSecret) {
    $env:GITHUB_CLIENT_SECRET = $githubClientSecret
    Write-Host "✓ GitHub Client Secret set" -ForegroundColor Green
} else {
    Write-Host "⚠ GitHub Client Secret skipped" -ForegroundColor Yellow
}

Write-Host ""

# Email Setup
Write-Host "Email Configuration:" -ForegroundColor Yellow
Write-Host "1. Go to: https://myaccount.google.com/apppasswords" -ForegroundColor Gray
Write-Host "2. Generate App Password for 'Mail'" -ForegroundColor Gray
Write-Host "3. Use the generated password (not your regular Gmail password)" -ForegroundColor Gray
Write-Host ""
$mailPassword = Read-Host "Enter Gmail App Password (or press Enter to skip)"
if ($mailPassword) {
    $env:MAIL_PASSWORD = $mailPassword
    Write-Host "✓ Email password set" -ForegroundColor Green
} else {
    Write-Host "⚠ Email password skipped" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Configuration Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "⚠ IMPORTANT: These environment variables are set for THIS PowerShell session only." -ForegroundColor Yellow
Write-Host "To make them permanent, you need to:" -ForegroundColor Yellow
Write-Host "1. Set them in System Environment Variables, OR" -ForegroundColor Gray
Write-Host "2. Create a .env file and load it before starting the app, OR" -ForegroundColor Gray
Write-Host "3. Update application.yml directly (not recommended for production)" -ForegroundColor Gray
Write-Host ""
Write-Host "To start the application with these settings, run:" -ForegroundColor Cyan
Write-Host "  mvn spring-boot:run" -ForegroundColor White
Write-Host ""

