# Start CRM application with environment variables loaded from .env
# This script loads .env and starts the application

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting CRM Application" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Load environment variables
if (Test-Path ".env") {
    Write-Host "Loading configuration from .env file..." -ForegroundColor Green
    Get-Content ".env" | ForEach-Object {
        if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
            $key = $matches[1].Trim()
            $value = $matches[2].Trim()
            
            if ($value -match '^"(.*)"$') {
                $value = $matches[1]
            }
            
            if (-not $key.StartsWith('#')) {
                [System.Environment]::SetEnvironmentVariable($key, $value, 'Process')
            }
        }
    }
    Write-Host "✓ Configuration loaded" -ForegroundColor Green
} else {
    Write-Host "⚠ WARNING: .env file not found!" -ForegroundColor Yellow
    Write-Host "Using system environment variables (if set)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Checking configuration..." -ForegroundColor Yellow

$missing = @()
if ([string]::IsNullOrWhiteSpace($env:MAIL_USERNAME)) {
    $missing += "MAIL_USERNAME"
}
if ([string]::IsNullOrWhiteSpace($env:MAIL_PASSWORD)) {
    $missing += "MAIL_PASSWORD"
}

if ($missing.Count -gt 0) {
    Write-Host ""
    Write-Host "❌ Missing required configuration:" -ForegroundColor Red
    $missing | ForEach-Object { Write-Host "   - $_" -ForegroundColor Red }
    Write-Host ""
    Write-Host "Please run: .\setup-config.ps1" -ForegroundColor Yellow
    exit 1
}

Write-Host "✓ Email configuration: OK" -ForegroundColor Green

if (-not [string]::IsNullOrWhiteSpace($env:GOOGLE_CLIENT_ID)) {
    Write-Host "✓ Google OAuth: Configured" -ForegroundColor Green
} else {
    Write-Host "⚠ Google OAuth: Not configured (optional)" -ForegroundColor Yellow
}

if (-not [string]::IsNullOrWhiteSpace($env:GITHUB_CLIENT_ID)) {
    Write-Host "✓ GitHub OAuth: Configured" -ForegroundColor Green
} else {
    Write-Host "⚠ GitHub OAuth: Not configured (optional)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Starting application..." -ForegroundColor Cyan
Write-Host ""

# Start the application
mvn spring-boot:run

