# Complete Railway Deployment Script
# This automates everything possible for Railway deployment

param(
    [string]$GitHubRepo = "",
    [string]$AppName = "offket-crm",
    [string]$Email = ""
)

Write-Host "=== Railway Deployment Automation ===" -ForegroundColor Cyan
Write-Host ""

# Check if Git is initialized
if (-not (Test-Path ".git")) {
    Write-Host "Initializing Git repository..." -ForegroundColor Yellow
    git init
    Write-Host "✅ Git initialized" -ForegroundColor Green
} else {
    Write-Host "✅ Git repository exists" -ForegroundColor Green
}

# Check if code is committed
$gitStatus = git status --porcelain
if ($gitStatus) {
    Write-Host "`nUncommitted changes found. Committing..." -ForegroundColor Yellow
    git add .
    git commit -m "Prepare for Railway deployment"
    Write-Host "✅ Changes committed" -ForegroundColor Green
} else {
    Write-Host "✅ All changes committed" -ForegroundColor Green
}

# Check if remote exists
$remotes = git remote -v
if (-not $remotes) {
    Write-Host "`n⚠️ No GitHub remote found" -ForegroundColor Yellow
    Write-Host "You need to:" -ForegroundColor Cyan
    Write-Host "1. Create repository on GitHub" -ForegroundColor White
    Write-Host "2. Run: git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git" -ForegroundColor White
    Write-Host "3. Run: git push -u origin main" -ForegroundColor White
    Write-Host ""
} else {
    Write-Host "✅ GitHub remote configured" -ForegroundColor Green
    Write-Host "Remote: $remotes" -ForegroundColor Gray
}

# Create Railway-specific files
Write-Host "`nCreating Railway configuration files..." -ForegroundColor Yellow

# Create railway.json if it doesn't exist
if (-not (Test-Path "railway.json")) {
    $railwayConfig = @{
        "`$schema" = "https://railway.app/railway.schema.json"
        "build" = @{
            "builder" = "NIXPACKS"
        }
        "deploy" = @{
            "startCommand" = "java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod"
            "restartPolicyType" = "ON_FAILURE"
            "restartPolicyMaxRetries" = 10
        }
    }
    $railwayConfig | ConvertTo-Json -Depth 10 | Out-File -FilePath "railway.json" -Encoding utf8
    Write-Host "✅ railway.json created" -ForegroundColor Green
}

# Create .railwayignore if it doesn't exist
if (-not (Test-Path ".railwayignore")) {
    @"
target/
.git/
*.md
*.log
.idea/
.vscode/
*.iml
node_modules/
frontend/node_modules/
.env
.env.*
!src/main/resources/application-prod.yml
"@ | Out-File -FilePath ".railwayignore" -Encoding utf8
    Write-Host "✅ .railwayignore created" -ForegroundColor Green
}

Write-Host "`n=== Next Steps ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. PUSH TO GITHUB:" -ForegroundColor Yellow
if ($remotes) {
    Write-Host "   git push origin main" -ForegroundColor White
} else {
    Write-Host "   First create GitHub repo, then:" -ForegroundColor White
    Write-Host "   git remote add origin YOUR_GITHUB_REPO_URL" -ForegroundColor White
    Write-Host "   git push -u origin main" -ForegroundColor White
}

Write-Host ""
Write-Host "2. SIGN UP RAILWAY:" -ForegroundColor Yellow
Write-Host "   Go to: https://railway.app" -ForegroundColor White
Write-Host "   Sign up with GitHub (FREE)" -ForegroundColor White

Write-Host ""
Write-Host "3. DEPLOY:" -ForegroundColor Yellow
Write-Host "   - Click 'New Project'" -ForegroundColor White
Write-Host "   - Select 'Deploy from GitHub repo'" -ForegroundColor White
Write-Host "   - Choose your repository" -ForegroundColor White
Write-Host "   - Railway auto-deploys!" -ForegroundColor White

Write-Host ""
Write-Host "4. ADD DATABASE:" -ForegroundColor Yellow
Write-Host "   - Click '+ New' → 'Database' → 'PostgreSQL'" -ForegroundColor White
Write-Host "   - Railway creates it automatically (FREE!)" -ForegroundColor White

Write-Host ""
Write-Host "5. SET ENVIRONMENT VARIABLES:" -ForegroundColor Yellow
Write-Host "   See RAILWAY_ENV_VARS.txt for all variables to set" -ForegroundColor White

Write-Host ""
Write-Host "✅ Everything is ready for deployment!" -ForegroundColor Green
Write-Host ""

