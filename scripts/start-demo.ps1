# SACHETSAARTHI — Controlled Demonstration Startup Script
# Starts Backend (PostgreSQL profile), Voice Gateway, and React Frontend in order.
# Avoids duplicate launches and never uses H2 in place of PostgreSQL.

$ErrorActionPreference = "Stop"

function Test-PortListening($port) {
    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $iar = $client.BeginConnect("127.0.0.1", $port, $null, $null)
        $success = $iar.AsyncWaitHandle.WaitOne(600, $false)
        if ($success) {
            $client.EndConnect($iar)
            $client.Close()
            return $true
        }
        $client.Close()
        return $false
    } catch {
        return $false
    }
}

$REPO_ROOT = Split-Path -Parent $PSScriptRoot
Write-Host "`n=======================================================" -ForegroundColor Cyan
Write-Host "   Starting SACHETSAARTHI Controlled Demonstration" -ForegroundColor Cyan
Write-Host "   Target: Native PostgreSQL 18 + PostGIS (Profile: postgres)" -ForegroundColor Green
Write-Host "=======================================================`n" -ForegroundColor Cyan

# 1. Check PostgreSQL on 5432
Write-Host "[Step 1/4] Verifying PostgreSQL 18 on port 5432..." -ForegroundColor Yellow
if (Test-PortListening 5432) {
    Write-Host " -> PostgreSQL is running on port 5432." -ForegroundColor Green
} else {
    Write-Host " -> ERROR: PostgreSQL is NOT accessible on localhost:5432!" -ForegroundColor Red
    Write-Host "    Start the PostgreSQL 18 Windows service and ensure 'sachetsaarthi' DB exists." -ForegroundColor Red
    exit 1
}

# 2. Check & Start Spring Boot Backend
Write-Host "`n[Step 2/4] Checking Spring Boot Backend on port 8080..." -ForegroundColor Yellow
if (Test-PortListening 8080) {
    Write-Host " -> Backend is already running on port 8080." -ForegroundColor Green
} else {
    Write-Host " -> Launching Backend with profile 'postgres'..." -ForegroundColor Cyan
    $backendDir = Join-Path $REPO_ROOT "backend\app"
    $jarPath = Join-Path $backendDir "target\sachetsaarthi-app-0.1.0-SNAPSHOT.jar"
    
    if (-not (Test-Path $jarPath)) {
        Write-Host " -> ERROR: Jar file not found at $jarPath. Build with mvnw package first." -ForegroundColor Red
        exit 1
    }

    $javaCmd = "java"
    if (Test-Path "C:\Program Files\Java\jdk-22\bin\java.exe") {
        $javaCmd = "C:\Program Files\Java\jdk-22\bin\java.exe"
    }

    Start-Process -FilePath $javaCmd -ArgumentList "-jar `"$jarPath`" --spring.profiles.active=postgres" -WorkingDirectory $backendDir -WindowStyle Hidden
    
    Write-Host " -> Waiting for Backend on port 8080..." -NoNewline
    $attempts = 0
    while ($attempts -lt 45) {
        Start-Sleep -Seconds 2
        if (Test-PortListening 8080) {
            Write-Host " READY!" -ForegroundColor Green
            break
        }
        Write-Host "." -NoNewline
        $attempts++
    }
    if ($attempts -ge 45) {
        Write-Host "`n -> TIMEOUT waiting for backend." -ForegroundColor Red
        exit 1
    }
}

# 3. Check & Start Voice Gateway
Write-Host "`n[Step 3/4] Checking Voice Gateway on port 8000..." -ForegroundColor Yellow
if (Test-PortListening 8000) {
    Write-Host " -> Voice Gateway is already running on port 8000." -ForegroundColor Green
} else {
    Write-Host " -> Launching Voice Gateway on port 8000..." -ForegroundColor Cyan
    $voiceDir = Join-Path $REPO_ROOT "voice-service"
    $pythonCmd = Join-Path $voiceDir ".venv\Scripts\python.exe"
    
    if (-not (Test-Path $pythonCmd)) {
        $pythonCmd = "python"
    }

    Start-Process -FilePath $pythonCmd -ArgumentList "-m uvicorn app.main:app --host 0.0.0.0 --port 8000" -WorkingDirectory $voiceDir -WindowStyle Hidden
    
    Write-Host " -> Waiting for Voice Gateway on port 8000..." -NoNewline
    $attempts = 0
    while ($attempts -lt 25) {
        Start-Sleep -Seconds 1
        if (Test-PortListening 8000) {
            Write-Host " READY!" -ForegroundColor Green
            break
        }
        Write-Host "." -NoNewline
        $attempts++
    }
    if ($attempts -ge 25) {
        Write-Host "`n -> TIMEOUT waiting for Voice Gateway." -ForegroundColor Red
        exit 1
    }
}

# 4. Check & Start Frontend
Write-Host "`n[Step 4/4] Checking React Frontend on port 5173..." -ForegroundColor Yellow
if (Test-PortListening 5173) {
    Write-Host " -> Frontend is already running on port 5173." -ForegroundColor Green
} else {
    Write-Host " -> Launching Vite Frontend Dev Server..." -ForegroundColor Cyan
    $frontendDir = Join-Path $REPO_ROOT "frontend"
    Start-Process -FilePath "cmd.exe" -ArgumentList "/c npm run dev" -WorkingDirectory $frontendDir -WindowStyle Hidden
    
    Write-Host " -> Waiting for Frontend on port 5173..." -NoNewline
    $attempts = 0
    while ($attempts -lt 20) {
        Start-Sleep -Seconds 1
        if (Test-PortListening 5173) {
            Write-Host " READY!" -ForegroundColor Green
            break
        }
        Write-Host "." -NoNewline
        $attempts++
    }
    if ($attempts -ge 20) {
        Write-Host "`n -> TIMEOUT waiting for Frontend." -ForegroundColor Red
        exit 1
    }
}

Write-Host "`n=======================================================" -ForegroundColor Cyan
Write-Host "   SACHETSAARTHI DEMONSTRATION ENVIRONMENT READY" -ForegroundColor Green
Write-Host "=======================================================" -ForegroundColor Cyan
Write-Host "  1. Citizen Web & Voice Portal : http://localhost:5173/" -ForegroundColor White
Write-Host "  2. Backend REST API           : http://localhost:8080/" -ForegroundColor White
Write-Host "  3. Swagger API Explorer       : http://localhost:8080/swagger-ui.html" -ForegroundColor White
Write-Host "  4. Python Voice Gateway       : http://localhost:8000/" -ForegroundColor White
Write-Host "  5. Database                   : PostgreSQL 18 + PostGIS 3.6 (localhost:5432)" -ForegroundColor White
Write-Host "`nTo check health at any time: .\scripts\check-demo-health.ps1" -ForegroundColor Yellow
Write-Host "To stop the demonstration   : .\scripts\stop-demo.ps1`n" -ForegroundColor Yellow
