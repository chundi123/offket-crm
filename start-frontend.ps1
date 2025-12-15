# Start Frontend Development Server
Write-Host "Starting Offket CRM Frontend..." -ForegroundColor Cyan

# Check if node_modules exists
if (-not (Test-Path "frontend\node_modules")) {
    Write-Host "Installing frontend dependencies..." -ForegroundColor Yellow
    Set-Location frontend
    npm install
    Set-Location ..
}

# Start frontend
Write-Host "`nStarting frontend development server..." -ForegroundColor Green
Write-Host "Frontend will be available at: http://localhost:3000" -ForegroundColor Cyan
Write-Host "Backend API: http://localhost:8080/api`n" -ForegroundColor Cyan

Set-Location frontend
Start-Process npm -ArgumentList "run", "dev" -NoNewWindow
Set-Location ..

Write-Host "Frontend is starting..." -ForegroundColor Green
Write-Host "Open your browser and go to: http://localhost:3000" -ForegroundColor Yellow
Write-Host "`nPress Ctrl+C to stop the server`n" -ForegroundColor Gray

