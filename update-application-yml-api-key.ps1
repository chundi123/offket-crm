# Script to update OpenAI API key in application.yml
# This is an alternative to using environment variables

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Update application.yml with OpenAI API Key" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ymlPath = "src\main\resources\application.yml"

if (-not (Test-Path $ymlPath)) {
    Write-Host "Error: application.yml not found at $ymlPath" -ForegroundColor Red
    Write-Host "Please run this script from the project root directory." -ForegroundColor Yellow
    exit 1
}

Write-Host "To get your OpenAI API key:" -ForegroundColor White
Write-Host "1. Go to: https://platform.openai.com/api-keys" -ForegroundColor Cyan
Write-Host "2. Sign in or create an account" -ForegroundColor Cyan
Write-Host "3. Click 'Create new secret key'" -ForegroundColor Cyan
Write-Host "4. Copy the key" -ForegroundColor Cyan
Write-Host ""

$apiKey = Read-Host "Enter your OpenAI API key" -AsSecureString
$apiKeyPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($apiKey)
)

if ([string]::IsNullOrWhiteSpace($apiKeyPlain)) {
    Write-Host "Error: API key cannot be empty!" -ForegroundColor Red
    exit 1
}

# Read the YAML file
$content = Get-Content $ymlPath -Raw

# Check if AI section exists
if ($content -notmatch "ai:\s*\n\s*openai:") {
    Write-Host "Error: AI configuration section not found in application.yml" -ForegroundColor Red
    Write-Host "Please ensure the AI section exists in the file." -ForegroundColor Yellow
    exit 1
}

# Replace the API key (handles both placeholder and existing keys)
$pattern = "(ai:\s*\n\s*openai:\s*\n\s*api-key:\s*)(?:your-openai-api-key|[\w-]+)"
$replacement = "`$1$apiKeyPlain"

$newContent = $content -replace $pattern, $replacement

# If replacement didn't work, try a different pattern
if ($newContent -eq $content) {
    $pattern2 = "(api-key:\s*)(?:`${OPENAI_API_KEY:)?(?:your-openai-api-key|[\w-]+)(?:})?"
    $replacement2 = "`$1$apiKeyPlain"
    $newContent = $content -replace $pattern2, $replacement2
}

# Write back to file
Set-Content -Path $ymlPath -Value $newContent -NoNewline

Write-Host ""
Write-Host "✅ API key updated in application.yml" -ForegroundColor Green
Write-Host ""
Write-Host "Next steps:" -ForegroundColor White
Write-Host "1. Restart your CRM application" -ForegroundColor Cyan
Write-Host "2. Test the AI Assistant" -ForegroundColor Cyan
Write-Host ""
Write-Host "⚠️  Security Note: application.yml is in version control." -ForegroundColor Yellow
Write-Host "   Consider using environment variables instead for production." -ForegroundColor Yellow
Write-Host ""

