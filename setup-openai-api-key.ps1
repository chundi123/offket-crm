# OpenAI API Key Setup Script for Windows
# This script helps you configure your OpenAI API key for the CRM AI Assistant

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "OpenAI API Key Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if API key is already set
$currentKey = $env:OPENAI_API_KEY
if ($currentKey -and $currentKey -ne "your-openai-api-key") {
    Write-Host "Current API Key: $($currentKey.Substring(0, [Math]::Min(10, $currentKey.Length)))..." -ForegroundColor Yellow
    $overwrite = Read-Host "API key is already set. Do you want to overwrite it? (y/n)"
    if ($overwrite -ne "y" -and $overwrite -ne "Y") {
        Write-Host "Setup cancelled." -ForegroundColor Yellow
        exit
    }
}

Write-Host "To get your OpenAI API key:" -ForegroundColor White
Write-Host "1. Go to: https://platform.openai.com/api-keys" -ForegroundColor Cyan
Write-Host "2. Sign in or create an account" -ForegroundColor Cyan
Write-Host "3. Click 'Create new secret key'" -ForegroundColor Cyan
Write-Host "4. Copy the key (you won't see it again!)" -ForegroundColor Cyan
Write-Host ""

# Prompt for API key
$apiKey = Read-Host "Enter your OpenAI API key" -AsSecureString
$apiKeyPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($apiKey)
)

if ([string]::IsNullOrWhiteSpace($apiKeyPlain)) {
    Write-Host "Error: API key cannot be empty!" -ForegroundColor Red
    exit 1
}

# Validate API key format (OpenAI keys start with "sk-")
if (-not $apiKeyPlain.StartsWith("sk-")) {
    Write-Host "Warning: OpenAI API keys usually start with 'sk-'. Are you sure this is correct? (y/n)" -ForegroundColor Yellow
    $confirm = Read-Host
    if ($confirm -ne "y" -and $confirm -ne "Y") {
        Write-Host "Setup cancelled." -ForegroundColor Yellow
        exit
    }
}

# Set environment variable for current session
$env:OPENAI_API_KEY = $apiKeyPlain
Write-Host ""
Write-Host "✅ API key set for current PowerShell session" -ForegroundColor Green

# Try to set it permanently for user
try {
    [System.Environment]::SetEnvironmentVariable("OPENAI_API_KEY", $apiKeyPlain, "User")
    Write-Host "✅ API key saved permanently for your user account" -ForegroundColor Green
    Write-Host ""
    Write-Host "Note: You may need to restart your terminal or application for the change to take effect." -ForegroundColor Yellow
} catch {
    Write-Host "⚠️  Could not save API key permanently. It's set for this session only." -ForegroundColor Yellow
    Write-Host "   To set it permanently, run this command:" -ForegroundColor Yellow
    Write-Host "   [System.Environment]::SetEnvironmentVariable('OPENAI_API_KEY', '$apiKeyPlain', 'User')" -ForegroundColor Cyan
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Setup Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps:" -ForegroundColor White
Write-Host "1. Restart your CRM application" -ForegroundColor Cyan
Write-Host "2. Test the AI Assistant in the application" -ForegroundColor Cyan
Write-Host "3. Check AI_ASSISTANT_SETUP.md for more details" -ForegroundColor Cyan
Write-Host ""

