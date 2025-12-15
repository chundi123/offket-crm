# Load environment variables from .env file
# Run this before starting the application if you're using .env file

if (Test-Path ".env") {
    Write-Host "Loading environment variables from .env file..." -ForegroundColor Green
    
    Get-Content ".env" | ForEach-Object {
        if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
            $key = $matches[1].Trim()
            $value = $matches[2].Trim()
            
            # Remove quotes if present
            if ($value -match '^"(.*)"$') {
                $value = $matches[1]
            }
            
            # Skip commented lines
            if (-not $key.StartsWith('#')) {
                [System.Environment]::SetEnvironmentVariable($key, $value, 'Process')
                Write-Host "  ✓ Loaded: $key" -ForegroundColor Gray
            }
        }
    }
    
    Write-Host "Environment variables loaded successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "You can now run: mvn spring-boot:run" -ForegroundColor Yellow
} else {
    Write-Host "ERROR: .env file not found!" -ForegroundColor Red
    Write-Host "Please run setup-config.ps1 first to create the configuration." -ForegroundColor Yellow
    exit 1
}

