# ENTERPRISE-GRADE: Automated Email & OAuth Configuration Script
# This script will guide you through setup step-by-step

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "CRM System - Email & OAuth Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Email Configuration
Write-Host "[STEP 1/4] Email Configuration (Required for Forgot Password)" -ForegroundColor Yellow
Write-Host ""
Write-Host "To get Gmail App Password:" -ForegroundColor Green
Write-Host "1. Go to: https://myaccount.google.com/apppasswords" -ForegroundColor White
Write-Host "2. Select 'Mail' and 'Other (Custom name)'" -ForegroundColor White
Write-Host "3. Enter 'CRM System' as the name" -ForegroundColor White
Write-Host "4. Copy the 16-character password" -ForegroundColor White
Write-Host ""

$mailUsername = Read-Host "Enter your Gmail address"
$mailPassword = Read-Host "Enter your Gmail App Password (16 characters)" -AsSecureString
$mailPasswordPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($mailPassword))

if ([string]::IsNullOrWhiteSpace($mailUsername) -or [string]::IsNullOrWhiteSpace($mailPasswordPlain)) {
    Write-Host "ERROR: Email configuration is required!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "[STEP 2/4] Google OAuth Configuration (Optional - Press Enter to skip)" -ForegroundColor Yellow
Write-Host ""
Write-Host "To create Google OAuth App:" -ForegroundColor Green
Write-Host "1. Go to: https://console.cloud.google.com/apis/credentials" -ForegroundColor White
Write-Host "2. Create OAuth 2.0 Client ID" -ForegroundColor White
Write-Host "3. Add redirect URI: http://localhost:8080/login/oauth2/code/google" -ForegroundColor White
Write-Host ""

$googleClientId = Read-Host "Enter Google Client ID (or press Enter to skip)"
$googleClientSecret = ""
if (-not [string]::IsNullOrWhiteSpace($googleClientId)) {
    $googleSecretSecure = Read-Host "Enter Google Client Secret" -AsSecureString
    $googleClientSecret = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($googleSecretSecure))
}

Write-Host ""
Write-Host "[STEP 3/4] GitHub OAuth Configuration (Optional - Press Enter to skip)" -ForegroundColor Yellow
Write-Host ""
Write-Host "To create GitHub OAuth App:" -ForegroundColor Green
Write-Host "1. Go to: https://github.com/settings/developers" -ForegroundColor White
Write-Host "2. Create New OAuth App" -ForegroundColor White
Write-Host "3. Add callback URL: http://localhost:8080/login/oauth2/code/github" -ForegroundColor White
Write-Host ""

$githubClientId = Read-Host "Enter GitHub Client ID (or press Enter to skip)"
$githubClientSecret = ""
if (-not [string]::IsNullOrWhiteSpace($githubClientId)) {
    $githubSecretSecure = Read-Host "Enter GitHub Client Secret" -AsSecureString
    $githubClientSecret = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($githubSecretSecure))
}

Write-Host ""
Write-Host "[STEP 4/4] Saving Configuration..." -ForegroundColor Yellow
Write-Host ""

# Create .env file for application
$envContent = @"
# CRM System - Email and OAuth Configuration
# Generated on: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")

# Email Configuration (Required)
MAIL_USERNAME=$mailUsername
MAIL_PASSWORD=$mailPasswordPlain

# Google OAuth Configuration (Optional)
"@

if (-not [string]::IsNullOrWhiteSpace($googleClientId)) {
    $envContent += @"

GOOGLE_CLIENT_ID=$googleClientId
GOOGLE_CLIENT_SECRET=$googleClientSecret
"@
} else {
    $envContent += @"

# GOOGLE_CLIENT_ID=your-google-client-id
# GOOGLE_CLIENT_SECRET=your-google-client-secret
"@
}

$envContent += @"

# GitHub OAuth Configuration (Optional)
"@

if (-not [string]::IsNullOrWhiteSpace($githubClientId)) {
    $envContent += @"

GITHUB_CLIENT_ID=$githubClientId
GITHUB_CLIENT_SECRET=$githubClientSecret
"@
} else {
    $envContent += @"

# GITHUB_CLIENT_ID=your-github-client-id
# GITHUB_CLIENT_SECRET=your-github-client-secret
"@
}

# Save to .env file
$envContent | Out-File -FilePath ".env" -Encoding UTF8 -NoNewline

# Also set environment variables for current session
$env:MAIL_USERNAME = $mailUsername
$env:MAIL_PASSWORD = $mailPasswordPlain

if (-not [string]::IsNullOrWhiteSpace($googleClientId)) {
    $env:GOOGLE_CLIENT_ID = $googleClientId
    $env:GOOGLE_CLIENT_SECRET = $googleClientSecret
}

if (-not [string]::IsNullOrWhiteSpace($githubClientId)) {
    $env:GITHUB_CLIENT_ID = $githubClientId
    $env:GITHUB_CLIENT_SECRET = $githubClientSecret
}

# Set permanently for current user
[System.Environment]::SetEnvironmentVariable('MAIL_USERNAME', $mailUsername, 'User')
[System.Environment]::SetEnvironmentVariable('MAIL_PASSWORD', $mailPasswordPlain, 'User')

if (-not [string]::IsNullOrWhiteSpace($googleClientId)) {
    [System.Environment]::SetEnvironmentVariable('GOOGLE_CLIENT_ID', $googleClientId, 'User')
    [System.Environment]::SetEnvironmentVariable('GOOGLE_CLIENT_SECRET', $googleClientSecret, 'User')
}

if (-not [string]::IsNullOrWhiteSpace($githubClientId)) {
    [System.Environment]::SetEnvironmentVariable('GITHUB_CLIENT_ID', $githubClientId, 'User')
    [System.Environment]::SetEnvironmentVariable('GITHUB_CLIENT_SECRET', $githubClientSecret, 'User')
}

Write-Host "========================================" -ForegroundColor Green
Write-Host "Configuration Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "✅ Configuration saved to .env file" -ForegroundColor Green
Write-Host "✅ Environment variables set for current session" -ForegroundColor Green
Write-Host "✅ Environment variables set permanently for your user" -ForegroundColor Green
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "1. Restart your terminal/IDE (to load permanent variables)" -ForegroundColor White
Write-Host "2. Run: mvn spring-boot:run" -ForegroundColor White
Write-Host "3. Test forgot password to verify email works" -ForegroundColor White
Write-Host ""
Write-Host "Configuration file location: .env" -ForegroundColor Cyan
Write-Host ""

