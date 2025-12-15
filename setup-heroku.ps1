# Heroku Deployment Setup Script
# This prepares your application for Heroku deployment

Write-Host "=== Heroku Deployment Setup ===" -ForegroundColor Cyan
Write-Host ""

# Check if Heroku CLI is installed
try {
    $herokuVersion = heroku --version
    Write-Host "✅ Heroku CLI found" -ForegroundColor Green
} catch {
    Write-Host "❌ Heroku CLI not found" -ForegroundColor Red
    Write-Host "Please install from: https://devcenter.heroku.com/articles/heroku-cli" -ForegroundColor Yellow
    exit 1
}

# Create Procfile if it doesn't exist
if (-not (Test-Path "Procfile")) {
    Write-Host "Creating Procfile..." -ForegroundColor Yellow
    "web: java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod" | Out-File -FilePath "Procfile" -Encoding utf8
    Write-Host "✅ Procfile created" -ForegroundColor Green
} else {
    Write-Host "✅ Procfile already exists" -ForegroundColor Green
}

# Create system.properties if it doesn't exist
if (-not (Test-Path "system.properties")) {
    Write-Host "Creating system.properties..." -ForegroundColor Yellow
    "java.runtime.version=17" | Out-File -FilePath "system.properties" -Encoding utf8
    Write-Host "✅ system.properties created" -ForegroundColor Green
} else {
    Write-Host "✅ system.properties already exists" -ForegroundColor Green
}

# Check if .git exists
if (-not (Test-Path ".git")) {
    Write-Host "Initializing Git repository..." -ForegroundColor Yellow
    git init
    Write-Host "✅ Git initialized" -ForegroundColor Green
} else {
    Write-Host "✅ Git repository exists" -ForegroundColor Green
}

Write-Host ""
Write-Host "=== Next Steps ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. Login to Heroku:" -ForegroundColor White
Write-Host "   heroku login" -ForegroundColor Yellow
Write-Host ""
Write-Host "2. Create Heroku app:" -ForegroundColor White
Write-Host "   heroku create offket-crm" -ForegroundColor Yellow
Write-Host ""
Write-Host "3. Set environment variables:" -ForegroundColor White
Write-Host "   heroku config:set DB_HOST=your-host" -ForegroundColor Yellow
Write-Host "   heroku config:set DB_USERNAME=your-username" -ForegroundColor Yellow
Write-Host "   (Set all variables from .env.prod)" -ForegroundColor Gray
Write-Host ""
Write-Host "4. Add database addon:" -ForegroundColor White
Write-Host "   heroku addons:create jawsdb:kitefree" -ForegroundColor Yellow
Write-Host ""
Write-Host "5. Deploy:" -ForegroundColor White
Write-Host "   git add ." -ForegroundColor Yellow
Write-Host "   git commit -m 'Deploy to Heroku'" -ForegroundColor Yellow
Write-Host "   git push heroku main" -ForegroundColor Yellow
Write-Host ""
Write-Host "6. Add domain:" -ForegroundColor White
Write-Host "   heroku domains:add offketcrm.com" -ForegroundColor Yellow
Write-Host ""
Write-Host "See DEPLOY_TO_PUBLIC_SERVER.md for detailed instructions" -ForegroundColor Cyan
Write-Host ""

