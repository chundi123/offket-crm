# Production Deployment Script for Windows PowerShell
# Usage: .\deploy.ps1 [build|start|stop|restart|logs]

param(
    [Parameter(Position=0)]
    [ValidateSet("build", "build-docker", "start", "stop", "restart", "logs", "status")]
    [string]$Action = "help"
)

# Colors for output
function Write-ColorOutput($ForegroundColor) {
    $fc = $host.UI.RawUI.ForegroundColor
    $host.UI.RawUI.ForegroundColor = $ForegroundColor
    if ($args) {
        Write-Output $args
    }
    $host.UI.RawUI.ForegroundColor = $fc
}

# Check if .env.prod exists
if (-not (Test-Path ".env.prod")) {
    Write-ColorOutput Red "Error: .env.prod file not found!"
    Write-Output "Please copy env.prod.template to .env.prod and fill in your values."
    exit 1
}

# Load environment variables from .env.prod
Get-Content .env.prod | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
        $name = $matches[1].Trim()
        $value = $matches[2].Trim()
        [Environment]::SetEnvironmentVariable($name, $value, "Process")
    }
}

# Functions
function Build-Jar {
    Write-ColorOutput Green "Building application..."
    mvn clean package -DskipTests
    if ($LASTEXITCODE -eq 0) {
        Write-ColorOutput Green "Build completed!"
    } else {
        Write-ColorOutput Red "Build failed!"
        exit 1
    }
}

function Build-Docker {
    Write-ColorOutput Green "Building Docker image..."
    docker-compose -f docker-compose.prod.yml build
    if ($LASTEXITCODE -eq 0) {
        Write-ColorOutput Green "Docker build completed!"
    } else {
        Write-ColorOutput Red "Docker build failed!"
        exit 1
    }
}

function Start-App {
    Write-ColorOutput Green "Starting application..."
    docker-compose -f docker-compose.prod.yml up -d
    if ($LASTEXITCODE -eq 0) {
        Write-ColorOutput Green "Application started!"
        Write-Output "Check logs with: .\deploy.ps1 logs"
    } else {
        Write-ColorOutput Red "Failed to start application!"
        exit 1
    }
}

function Stop-App {
    Write-ColorOutput Yellow "Stopping application..."
    docker-compose -f docker-compose.prod.yml down
    Write-ColorOutput Green "Application stopped!"
}

function Restart-App {
    Write-ColorOutput Yellow "Restarting application..."
    docker-compose -f docker-compose.prod.yml restart
    Write-ColorOutput Green "Application restarted!"
}

function Show-Logs {
    docker-compose -f docker-compose.prod.yml logs -f crm
}

function Show-Status {
    docker-compose -f docker-compose.prod.yml ps
}

# Main script
switch ($Action) {
    "build" {
        Build-Jar
    }
    "build-docker" {
        Build-Docker
    }
    "start" {
        Start-App
    }
    "stop" {
        Stop-App
    }
    "restart" {
        Restart-App
    }
    "logs" {
        Show-Logs
    }
    "status" {
        Show-Status
    }
    default {
        Write-Output "Usage: .\deploy.ps1 [build|build-docker|start|stop|restart|logs|status]"
        Write-Output ""
        Write-Output "Commands:"
        Write-Output "  build         - Build JAR file (Maven)"
        Write-Output "  build-docker  - Build Docker image"
        Write-Output "  start         - Start application (Docker)"
        Write-Output "  stop          - Stop application"
        Write-Output "  restart       - Restart application"
        Write-Output "  logs          - View application logs"
        Write-Output "  status        - Check application status"
    }
}

