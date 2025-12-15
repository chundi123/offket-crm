# Free Deployment Setup for B.Tech Students
# Prepares your application for FREE deployment on Railway.app

Write-Host "=== FREE Deployment Setup ===" -ForegroundColor Cyan
Write-Host "Perfect for B.Tech students!`n" -ForegroundColor Green

# Check if code is on GitHub
Write-Host "Checking Git status..." -ForegroundColor Yellow
try {
    $gitStatus = git status 2>&1
    Write-Host "✅ Git repository found" -ForegroundColor Green
} catch {
    Write-Host "⚠️ Git not initialized. Initializing..." -ForegroundColor Yellow
    git init
    git add .
    git commit -m "Initial commit for free deployment"
    Write-Host "✅ Git initialized`n" -ForegroundColor Green
}

Write-Host "`n=== Next Steps for FREE Deployment ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. SIGN UP (FREE):" -ForegroundColor Yellow
Write-Host "   Go to: https://railway.app" -ForegroundColor White
Write-Host "   Sign up with GitHub (completely FREE)`n" -ForegroundColor White

Write-Host "2. DEPLOY:" -ForegroundColor Yellow
Write-Host "   - Click 'New Project'" -ForegroundColor White
Write-Host "   - Select 'Deploy from GitHub repo'" -ForegroundColor White
Write-Host "   - Choose your CRM repository" -ForegroundColor White
Write-Host "   - Railway auto-deploys!`n" -ForegroundColor White

Write-Host "3. ADD DATABASE (FREE):" -ForegroundColor Yellow
Write-Host "   - Click '+ New' in your project" -ForegroundColor White
Write-Host "   - Select 'Database' → 'PostgreSQL'" -ForegroundColor White
Write-Host "   - Railway creates it automatically (FREE!)`n" -ForegroundColor White

Write-Host "4. SET ENVIRONMENT VARIABLES:" -ForegroundColor Yellow
Write-Host "   In Railway → Your Service → Variables, add:" -ForegroundColor White
Write-Host "   - DB_HOST=`${{Postgres.PGHOST}}" -ForegroundColor Gray
Write-Host "   - DB_USERNAME=`${{Postgres.PGUSER}}" -ForegroundColor Gray
Write-Host "   - DB_PASSWORD=`${{Postgres.PGPASSWORD}}" -ForegroundColor Gray
Write-Host "   - JWT_SECRET=your-secret" -ForegroundColor Gray
Write-Host "   - (See .env.prod for all variables)`n" -ForegroundColor Gray

Write-Host "5. GET YOUR URL:" -ForegroundColor Yellow
Write-Host "   Railway gives you: https://your-app.up.railway.app" -ForegroundColor White
Write-Host "   Share this URL - it's FREE and LIVE!`n" -ForegroundColor Green

Write-Host "=== BONUS: FREE Domain ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Option 1: Freenom (100% Free)" -ForegroundColor Yellow
Write-Host "   - Go to: https://www.freenom.com" -ForegroundColor White
Write-Host "   - Get free .tk, .ml, .ga domain" -ForegroundColor White
Write-Host "   - Point DNS to Railway URL`n" -ForegroundColor White

Write-Host "Option 2: GitHub Student Pack" -ForegroundColor Yellow
Write-Host "   - Apply: https://education.github.com/pack" -ForegroundColor White
Write-Host "   - Get free Namecheap domain" -ForegroundColor White
Write-Host "   - Get `$200 DigitalOcean credit" -ForegroundColor White
Write-Host "   - 100+ free developer tools!`n" -ForegroundColor White

Write-Host "=== Cost: `$0/month ===" -ForegroundColor Green
Write-Host "✅ Railway: FREE (`$5 credit/month)" -ForegroundColor Green
Write-Host "✅ PostgreSQL: FREE" -ForegroundColor Green
Write-Host "✅ Domain: FREE (Freenom or GitHub Pack)" -ForegroundColor Green
Write-Host "✅ SSL: FREE (automatic)`n" -ForegroundColor Green

Write-Host "📚 Read STUDENT_FREE_DEPLOY.md for detailed steps`n" -ForegroundColor Cyan
Write-Host "🚀 Perfect for your portfolio and proving yourself!`n" -ForegroundColor Yellow

