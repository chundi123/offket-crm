# Automated Deployment Script
# This does everything possible automatically

Write-Host "=== Automated Deployment Script ===" -ForegroundColor Cyan
Write-Host ""

# Step 1: Check Git status
Write-Host "Step 1: Checking Git status..." -ForegroundColor Yellow
$gitStatus = git status --porcelain
if ($gitStatus) {
    Write-Host "Uncommitted changes found. Committing..." -ForegroundColor Yellow
    git add .
    git commit -m "Final deployment preparation"
    Write-Host "✅ Changes committed" -ForegroundColor Green
} else {
    Write-Host "✅ All changes committed" -ForegroundColor Green
}

# Step 2: Check GitHub remote
Write-Host "`nStep 2: Checking GitHub remote..." -ForegroundColor Yellow
$remotes = git remote -v
if (-not $remotes) {
    Write-Host "⚠️ No GitHub remote configured" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "You need to:" -ForegroundColor Cyan
    Write-Host "1. Create repository at: https://github.com/new" -ForegroundColor White
    Write-Host "   Name: offket-crm" -ForegroundColor White
    Write-Host "   Don't initialize with README" -ForegroundColor White
    Write-Host ""
    Write-Host "2. Then run these commands:" -ForegroundColor Cyan
    Write-Host "   git remote add origin https://github.com/chundi123/offket-crm.git" -ForegroundColor Yellow
    Write-Host "   git branch -M main" -ForegroundColor Yellow
    Write-Host "   git push -u origin main" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Press any key after creating repository and I'll continue..." -ForegroundColor Cyan
    $null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
    
    # Try to add remote
    Write-Host "`nAdding GitHub remote..." -ForegroundColor Yellow
    git remote add origin https://github.com/chundi123/offket-crm.git 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Remote added" -ForegroundColor Green
    } else {
        Write-Host "⚠️ Remote might already exist or repository doesn't exist" -ForegroundColor Yellow
    }
} else {
    Write-Host "✅ GitHub remote configured" -ForegroundColor Green
    Write-Host "Remote: $remotes" -ForegroundColor Gray
}

# Step 3: Rename branch to main if needed
Write-Host "`nStep 3: Checking branch..." -ForegroundColor Yellow
$currentBranch = git branch --show-current
if ($currentBranch -ne "main") {
    Write-Host "Renaming branch to main..." -ForegroundColor Yellow
    git branch -M main
    Write-Host "✅ Branch renamed to main" -ForegroundColor Green
} else {
    Write-Host "✅ Already on main branch" -ForegroundColor Green
}

# Step 4: Push to GitHub
Write-Host "`nStep 4: Pushing to GitHub..." -ForegroundColor Yellow
Write-Host "This will push your code to GitHub..." -ForegroundColor Cyan
Write-Host "You may be asked for GitHub credentials" -ForegroundColor Yellow
Write-Host ""
$push = Read-Host "Ready to push? (y/n)"
if ($push -eq "y" -or $push -eq "Y") {
    git push -u origin main
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Code pushed to GitHub!" -ForegroundColor Green
    } else {
        Write-Host "⚠️ Push failed. Check:" -ForegroundColor Yellow
        Write-Host "   - Repository exists on GitHub" -ForegroundColor White
        Write-Host "   - You have access to it" -ForegroundColor White
        Write-Host "   - GitHub credentials are correct" -ForegroundColor White
    }
} else {
    Write-Host "Skipping push. You can do it manually later." -ForegroundColor Yellow
}

# Step 5: Display next steps
Write-Host "`n=== Next Steps ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. SIGN UP RAILWAY (Manual - 2 minutes):" -ForegroundColor Yellow
Write-Host "   - Go to: https://railway.app" -ForegroundColor White
Write-Host "   - Click 'Start a New Project'" -ForegroundColor White
Write-Host "   - Sign up with GitHub" -ForegroundColor White
Write-Host "   - Authorize Railway" -ForegroundColor White
Write-Host ""
Write-Host "2. DEPLOY BACKEND:" -ForegroundColor Yellow
Write-Host "   - In Railway → 'New Project'" -ForegroundColor White
Write-Host "   - 'Deploy from GitHub repo'" -ForegroundColor White
Write-Host "   - Select 'offket-crm' repository" -ForegroundColor White
Write-Host "   - Railway auto-deploys!" -ForegroundColor White
Write-Host ""
Write-Host "3. ADD DATABASE:" -ForegroundColor Yellow
Write-Host "   - Railway → '+ New' → 'Database' → 'PostgreSQL'" -ForegroundColor White
Write-Host ""
Write-Host "4. SET VARIABLES:" -ForegroundColor Yellow
Write-Host "   - Copy from: FINAL_RAILWAY_CONFIG.txt" -ForegroundColor White
Write-Host "   - Paste into Railway → Variables" -ForegroundColor White
Write-Host ""
Write-Host "5. DEPLOY FRONTEND:" -ForegroundColor Yellow
Write-Host "   - Railway → '+ New' → 'Empty Service'" -ForegroundColor White
Write-Host "   - Connect GitHub → Select 'frontend' folder" -ForegroundColor White
Write-Host ""
Write-Host "See READY_TO_DEPLOY.md for complete guide!" -ForegroundColor Cyan
Write-Host ""

