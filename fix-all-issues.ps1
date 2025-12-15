# ENTERPRISE-GRADE: Comprehensive Issue Fixer Script
# This script identifies and fixes common issues in the CRM project

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "CRM Project - Issue Detection & Fix" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$issuesFound = 0
$issuesFixed = 0

# Check 1: Port 8080 in use
Write-Host "[1/8] Checking Port 8080..." -ForegroundColor Yellow
$port8080 = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
if ($port8080) {
    Write-Host "  ⚠️  Port 8080 is in use by PID: $($port8080.OwningProcess)" -ForegroundColor Yellow
    $process = Get-Process -Id $port8080.OwningProcess -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "  Process: $($process.ProcessName)" -ForegroundColor Gray
        $response = Read-Host "  Kill this process? (Y/N)"
        if ($response -eq "Y" -or $response -eq "y") {
            Stop-Process -Id $port8080.OwningProcess -Force -ErrorAction SilentlyContinue
            Write-Host "  ✅ Process killed" -ForegroundColor Green
            $issuesFixed++
        }
    }
    $issuesFound++
} else {
    Write-Host "  ✅ Port 8080 is available" -ForegroundColor Green
}

# Check 2: MySQL Connection
Write-Host ""
Write-Host "[2/8] Checking MySQL Connection..." -ForegroundColor Yellow
try {
    $mysqlTest = Test-NetConnection -ComputerName localhost -Port 3306 -WarningAction SilentlyContinue -ErrorAction SilentlyContinue
    if ($mysqlTest.TcpTestSucceeded) {
        Write-Host "  ✅ MySQL is running on port 3306" -ForegroundColor Green
    } else {
        Write-Host "  ❌ MySQL is not running or not accessible" -ForegroundColor Red
        Write-Host "  Fix: Start MySQL service" -ForegroundColor Yellow
        $issuesFound++
    }
} catch {
    Write-Host "  ⚠️  Could not check MySQL connection" -ForegroundColor Yellow
    $issuesFound++
}

# Check 3: Database exists
Write-Host ""
Write-Host "[3/8] Checking Database Configuration..." -ForegroundColor Yellow
$appYml = Get-Content "src\main\resources\application.yml" -Raw
if ($appYml -match "crm_db") {
    Write-Host "  ✅ Database name configured: crm_db" -ForegroundColor Green
} else {
    Write-Host "  ⚠️  Database name not found in config" -ForegroundColor Yellow
    $issuesFound++
}

# Check 4: Email Configuration
Write-Host ""
Write-Host "[4/8] Checking Email Configuration..." -ForegroundColor Yellow
if ($appYml -match "chandramohan4854@gmail.com") {
    Write-Host "  ✅ Email configured: chandramohan4854@gmail.com" -ForegroundColor Green
} else {
    Write-Host "  ⚠️  Email not configured" -ForegroundColor Yellow
    $issuesFound++
}

if ($appYml -match "password.*macharla") {
    Write-Host "  ✅ Email password is set" -ForegroundColor Green
} else {
    Write-Host "  ⚠️  Email password may not be set" -ForegroundColor Yellow
    $issuesFound++
}

# Check 5: Compilation
Write-Host ""
Write-Host "[5/8] Checking Compilation..." -ForegroundColor Yellow
if (Test-Path "target\classes") {
    Write-Host "  ✅ Project has been compiled" -ForegroundColor Green
} else {
    Write-Host "  ⚠️  Project needs compilation" -ForegroundColor Yellow
    $response = Read-Host "  Compile now? (Y/N)"
    if ($response -eq "Y" -or $response -eq "y") {
        Write-Host "  Compiling..." -ForegroundColor Gray
        mvn clean compile -DskipTests
        if ($LASTEXITCODE -eq 0) {
            Write-Host "  ✅ Compilation successful" -ForegroundColor Green
            $issuesFixed++
        } else {
            Write-Host "  ❌ Compilation failed" -ForegroundColor Red
            $issuesFound++
        }
    }
}

# Check 6: Environment Variables
Write-Host ""
Write-Host "[6/8] Checking Environment Variables..." -ForegroundColor Yellow
$envVars = @("MAIL_USERNAME", "MAIL_PASSWORD", "GOOGLE_CLIENT_ID", "GITHUB_CLIENT_ID")
$missingVars = @()
foreach ($var in $envVars) {
    if ([string]::IsNullOrWhiteSpace([System.Environment]::GetEnvironmentVariable($var))) {
        $missingVars += $var
    }
}
if ($missingVars.Count -eq 0) {
    Write-Host "  ✅ All environment variables are set" -ForegroundColor Green
} else {
    Write-Host "  ⚠️  Missing environment variables: $($missingVars -join ', ')" -ForegroundColor Yellow
    Write-Host "  Note: Using application.yml values as fallback" -ForegroundColor Gray
}

# Check 7: Java Version
Write-Host ""
Write-Host "[7/8] Checking Java Version..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    if ($javaVersion -match "17|18|19|20|21") {
        Write-Host "  ✅ Java version OK: $javaVersion" -ForegroundColor Green
    } else {
        Write-Host "  ⚠️  Java version may be incompatible: $javaVersion" -ForegroundColor Yellow
        Write-Host "  Required: Java 17+" -ForegroundColor Gray
        $issuesFound++
    }
} catch {
    Write-Host "  ❌ Java not found in PATH" -ForegroundColor Red
    $issuesFound++
}

# Check 8: Maven
Write-Host ""
Write-Host "[8/8] Checking Maven..." -ForegroundColor Yellow
try {
    $mvnVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    if ($mvnVersion) {
        Write-Host "  ✅ Maven is installed" -ForegroundColor Green
    }
} catch {
    Write-Host "  ❌ Maven not found" -ForegroundColor Red
    $issuesFound++
}

# Summary
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Issues Found: $issuesFound" -ForegroundColor $(if ($issuesFound -eq 0) { "Green" } else { "Yellow" })
Write-Host "Issues Fixed: $issuesFixed" -ForegroundColor Green
Write-Host ""

if ($issuesFound -eq 0) {
    Write-Host "✅ All checks passed! Ready to start application." -ForegroundColor Green
    Write-Host ""
    Write-Host "Start application with:" -ForegroundColor Yellow
    Write-Host "  mvn spring-boot:run" -ForegroundColor White
} else {
    Write-Host "⚠️  Some issues detected. Please review above." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Common fixes:" -ForegroundColor Cyan
    Write-Host "  - Kill process on port 8080: taskkill /PID <PID> /F" -ForegroundColor White
    Write-Host "  - Start MySQL service" -ForegroundColor White
    Write-Host "  - Configure email in application.yml" -ForegroundColor White
    Write-Host "  - Compile project: mvn clean compile" -ForegroundColor White
}
Write-Host ""

