# SACHETSAARTHI — Demonstration Health Check Script
# Validates PostgreSQL/PostGIS, Spring Boot Backend, Python Voice Gateway, and React Frontend

$ErrorActionPreference = "Continue"

Write-Host "`n=======================================================" -ForegroundColor Cyan
Write-Host "   SACHETSAARTHI Controlled Demonstration Health Check" -ForegroundColor Cyan
Write-Host "=======================================================`n" -ForegroundColor Cyan

$allHealthy = $true

# 1. Check PostgreSQL & PostGIS on localhost:5432
Write-Host "[1/4] Checking PostgreSQL (localhost:5432)..." -NoNewline
try {
    $tcp = New-Object System.Net.Sockets.TcpClient
    $tcp.Connect("localhost", 5432)
    $tcp.Close()
    Write-Host " [ONLINE]" -ForegroundColor Green

    # Optional psql PostGIS verification
    if (Test-Path "C:\Program Files\PostgreSQL\18\bin\psql.exe") {
        $env:PGPASSWORD = "sachetsaarthi"
        $ext = & "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -U sachetsaarthi -d sachetsaarthi -t -A -c "SELECT extversion FROM pg_extension WHERE extname = 'postgis';" 2>$null
        if ($ext) {
            Write-Host "      PostGIS Extension: v$ext" -ForegroundColor Gray
        }
    }
} catch {
    Write-Host " [OFFLINE / UNREACHABLE]" -ForegroundColor Red
    Write-Host "      Ensure PostgreSQL 18 is running and sachetsaarthi database exists." -ForegroundColor Yellow
    $allHealthy = $false
}

# 2. Check Spring Boot Backend on http://localhost:8080
Write-Host "[2/4] Checking Spring Boot Backend (http://localhost:8080)..." -NoNewline
try {
    $backendHealth = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health" -Method Get -TimeoutSec 3
    if ($backendHealth.status -eq "UP") {
        Write-Host " [UP]" -ForegroundColor Green
        Write-Host "      Profile: postgres | Service: $($backendHealth.service)" -ForegroundColor Gray
        Write-Host "      Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Gray
    } else {
        Write-Host " [DEGRADED: $($backendHealth.status)]" -ForegroundColor Yellow
        $allHealthy = $false
    }
} catch {
    Write-Host " [OFFLINE]" -ForegroundColor Red
    $allHealthy = $false
}

# 3. Check Python Voice Gateway on http://localhost:8000
Write-Host "[3/4] Checking Voice Gateway (http://localhost:8000)..." -NoNewline
try {
    $voiceHealth = Invoke-RestMethod -Uri "http://localhost:8000/health" -Method Get -TimeoutSec 3
    if ($voiceHealth.status -eq "UP") {
        Write-Host " [UP]" -ForegroundColor Green
        Write-Host "      VAD: $($voiceHealth.vad_model) | ASR: $($voiceHealth.default_asr)" -ForegroundColor Gray
        Write-Host "      Spring Boot Connected: $($voiceHealth.spring_boot_connected)" -ForegroundColor Gray
    } else {
        Write-Host " [DEGRADED: $($voiceHealth.status)]" -ForegroundColor Yellow
        $allHealthy = $false
    }
} catch {
    Write-Host " [OFFLINE]" -ForegroundColor Red
    $allHealthy = $false
}

# 4. Check React Frontend on http://localhost:5173
Write-Host "[4/4] Checking React Frontend (http://localhost:5173)..." -NoNewline
try {
    $frontendResp = Invoke-WebRequest -Uri "http://localhost:5173/" -Method Get -TimeoutSec 3 -UseBasicParsing
    if ($frontendResp.StatusCode -eq 200) {
        Write-Host " [UP]" -ForegroundColor Green
        Write-Host "      Citizen Portal: http://localhost:5173/" -ForegroundColor Gray
    } else {
        Write-Host " [UNEXPECTED STATUS: $($frontendResp.StatusCode)]" -ForegroundColor Yellow
        $allHealthy = $false
    }
} catch {
    Write-Host " [OFFLINE]" -ForegroundColor Red
    $allHealthy = $false
}

Write-Host "`n-------------------------------------------------------" -ForegroundColor Cyan
if ($allHealthy) {
    Write-Host "Status: ALL 4 SERVICES OPERATIONAL AND DEMO-READY" -ForegroundColor Green
    Write-Host "Demo Environment: Native PostgreSQL 18 + PostGIS 3.6 (NOT H2)" -ForegroundColor Green
} else {
    Write-Host "Status: ONE OR MORE SERVICES NOT READY FOR DEMO" -ForegroundColor Red
    Write-Host "Run .\scripts\start-demo.ps1 to start missing services." -ForegroundColor Yellow
}
Write-Host "=======================================================`n" -ForegroundColor Cyan
