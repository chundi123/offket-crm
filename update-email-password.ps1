# PowerShell Script to Update Email Password in application.yml
# Run this AFTER you've generated your Gmail App Password

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Update Gmail App Password" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$appPassword = Read-Host "Enter your 16-character Gmail App Password (no spaces)"

# Remove any spaces from the password
$appPassword = $appPassword -replace '\s', ''

if ($appPassword.Length -ne 16) {
    Write-Host ""
    Write-Host "⚠️  WARNING: App Password should be 16 characters!" -ForegroundColor Yellow
    Write-Host "   You entered: $($appPassword.Length) characters" -ForegroundColor Yellow
    $continue = Read-Host "   Continue anyway? (Y/N)"
    if ($continue -ne "Y" -and $continue -ne "y") {
        Write-Host "   Cancelled." -ForegroundColor Red
        exit
    }
}

$ymlFile = "src\main\resources\application.yml"

if (-not (Test-Path $ymlFile)) {
    Write-Host ""
    Write-Host "❌ Error: File not found: $ymlFile" -ForegroundColor Red
    Write-Host "   Make sure you're in the project root directory." -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Reading application.yml..." -ForegroundColor Gray

# Read the file
$content = Get-Content $ymlFile -Raw

# Check if password line exists
if ($content -notmatch "password:\s*\$\{MAIL_PASSWORD:") {
    Write-Host ""
    Write-Host "❌ Error: Could not find password line in application.yml" -ForegroundColor Red
    exit 1
}

# Replace the password (handles both with and without existing password)
$pattern = '(\s+password:\s+\$\{MAIL_PASSWORD:)([^}]*)(\})'
$replacement = "`$1$appPassword`$3"

$newContent = $content -replace $pattern, $replacement

# Write back to file
Set-Content -Path $ymlFile -Value $newContent -NoNewline

Write-Host ""
Write-Host "✅ Password updated successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "Updated line in application.yml:" -ForegroundColor Cyan
Write-Host "  password: `${MAIL_PASSWORD:$appPassword}" -ForegroundColor White
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "  1. Restart your application (Ctrl+C, then mvn spring-boot:run)" -ForegroundColor White
Write-Host "  2. Test forgot password feature" -ForegroundColor White
Write-Host "  3. Check your Gmail inbox for verification code" -ForegroundColor White
Write-Host ""

