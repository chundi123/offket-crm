@echo off
echo ========================================
echo   Offket CRM - Deployment Helper
echo ========================================
echo.

echo Step 1: Checking Git status...
git status
echo.

echo Step 2: Do you have a GitHub repository?
echo.
echo If YES - Repository already exists:
echo   Run: git remote add origin https://github.com/chundi123/offket-crm.git
echo   Run: git push -u origin main
echo.
echo If NO - Create repository first:
echo   1. Go to: https://github.com/new
echo   2. Name: offket-crm
echo   3. Create repository
echo   4. Then run the commands above
echo.

echo Step 3: After pushing to GitHub:
echo   - Go to: https://railway.app
echo   - Sign up with GitHub
echo   - Deploy from GitHub repo
echo.

echo See READY_TO_DEPLOY.md for complete steps!
echo.
pause

