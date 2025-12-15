# Comprehensive CRM System Check and Start Script
Write-Host "=== CRM SYSTEM COMPREHENSIVE CHECK ===" -ForegroundColor Cyan
Write-Host ""

# 1. Check Backend
Write-Host "[1/4] Checking Backend (Port 8080)..." -ForegroundColor Yellow
$backendRunning = $false
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -UseBasicParsing -TimeoutSec 3 -ErrorAction Stop
    Write-Host "  [OK] Backend is RUNNING on port 8080" -ForegroundColor Green
    Write-Host "  Status: $($response.Content)" -ForegroundColor Gray
    $backendRunning = $true
} catch {
    Write-Host "  [FAIL] Backend is NOT running" -ForegroundColor Red
    Write-Host "  Starting backend now on port 8080..." -ForegroundColor Yellow
    Set-Location "c:\Users\CHANR\Downloads\crm"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'c:\Users\CHANR\Downloads\crm'; Write-Host '=== CRM Backend Starting on Port 8080 ===' -ForegroundColor Green; mvn spring-boot:run"
    Start-Sleep -Seconds 3
}

# 2. Check Frontend
Write-Host ""
Write-Host "[2/4] Checking Frontend (Port 3000/3001)..." -ForegroundColor Yellow
$frontendRunning = $false
$frontendPort = 3000
try {
    $response = Invoke-WebRequest -Uri "http://localhost:3000" -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
    Write-Host "  [OK] Frontend is RUNNING on port 3000" -ForegroundColor Green
    $frontendRunning = $true
    $frontendPort = 3000
} catch {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:3001" -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
        Write-Host "  [OK] Frontend is RUNNING on port 3001" -ForegroundColor Green
        $frontendRunning = $true
        $frontendPort = 3001
    } catch {
        Write-Host "  [FAIL] Frontend is NOT running" -ForegroundColor Red
        Write-Host "  Starting frontend now..." -ForegroundColor Yellow
        Set-Location "c:\Users\CHANR\Downloads\crm\frontend"
        if (-not (Test-Path "node_modules")) {
            Write-Host "  Installing dependencies..." -ForegroundColor Yellow
            npm install
        }
        Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'c:\Users\CHANR\Downloads\crm\frontend'; Write-Host '=== CRM Frontend Starting ===' -ForegroundColor Cyan; npm run dev"
    }
}

# 3. Wait for Backend if starting
if (-not $backendRunning) {
    Write-Host ""
    Write-Host "[3/4] Waiting for Backend to start (60 seconds)..." -ForegroundColor Yellow
    $waited = 0
    while ($waited -lt 60) {
        Start-Sleep -Seconds 5
        $waited += 5
        try {
            $test = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
            Write-Host "  [OK] Backend is now READY on port 8080!" -ForegroundColor Green
            $backendRunning = $true
            break
        } catch {
            Write-Host "  Waiting... ($waited/60 seconds)" -ForegroundColor Gray
        }
    }
}

# 4. Final Status and Open Browser
Write-Host ""
Write-Host "[4/4] Final Status Check..." -ForegroundColor Yellow
Write-Host ""

if ($backendRunning) {
    Write-Host "  [OK] Backend: http://localhost:8080" -ForegroundColor Green
} else {
    Write-Host "  [FAIL] Backend: Not running - Check Spring Boot terminal" -ForegroundColor Red
}

if ($frontendRunning) {
    Write-Host "  [OK] Frontend: http://localhost:$frontendPort" -ForegroundColor Green
} else {
    Write-Host "  [FAIL] Frontend: Not running" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== OPENING CRM IN BROWSER ===" -ForegroundColor Cyan
if ($frontendRunning) {
    Start-Process "http://localhost:$frontendPort"
    Write-Host "Browser opened to http://localhost:$frontendPort" -ForegroundColor Green
} else {
    Write-Host "Frontend not ready - will open when available" -ForegroundColor Yellow
    Start-Process "http://localhost:3000"
}

Write-Host ""
Write-Host "=== CRM SYSTEM READY ===" -ForegroundColor Green
Write-Host ""
Write-Host "Access URLs:" -ForegroundColor Cyan
Write-Host "  Frontend: http://localhost:$frontendPort" -ForegroundColor White
Write-Host "  Backend:  http://localhost:8080" -ForegroundColor White
Write-Host "  Health:   http://localhost:8080/actuator/health" -ForegroundColor White
Write-Host "  Swagger:  http://localhost:8080/swagger-ui.html" -ForegroundColor White
Write-Host ""
Write-Host "Default Admin Login:" -ForegroundColor Cyan
Write-Host "  Email:    admin@offket.com" -ForegroundColor White
Write-Host "  Password: admin123" -ForegroundColor White
Write-Host ""
Write-Host "You can now:" -ForegroundColor Cyan
Write-Host "  1. Register a new user" -ForegroundColor White
Write-Host "  2. Login with admin credentials" -ForegroundColor White
Write-Host "  3. Start using the CRM!" -ForegroundColor White
Write-Host ""

