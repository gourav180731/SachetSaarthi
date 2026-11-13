# SACHETSAARTHI — Controlled Demonstration Shutdown Script
# Gracefully stops Frontend, Backend, and Voice Gateway processes.
# PRESERVES PostgreSQL and system services.

$ErrorActionPreference = "Continue"

Write-Host "`n=======================================================" -ForegroundColor Cyan
Write-Host "   Stopping SACHETSAARTHI Demonstration Services" -ForegroundColor Cyan
Write-Host "=======================================================`n" -ForegroundColor Cyan

function Stop-ProcessByPort($port, $name) {
    Write-Host "Checking for $name on port $port..." -NoNewline
    $connections = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($connections) {
        $pids = $connections | Select-Object -ExpandProperty OwningProcess -Unique
        foreach ($p in $pids) {
            try {
                $proc = Get-Process -Id $p -ErrorAction SilentlyContinue
                if ($proc) {
                    Write-Host "`n  Stopping PID $p ($($proc.ProcessName))..." -ForegroundColor Yellow
                    Stop-Process -Id $p -Force -ErrorAction SilentlyContinue
                }
            } catch { }
        }
        Write-Host " [STOPPED]" -ForegroundColor Green
    } else {
        Write-Host " [NOT RUNNING]" -ForegroundColor Gray
    }
}

# 1. Stop Frontend (Vite, default 5173)
Stop-ProcessByPort 5173 "React Frontend"

# 2. Stop Voice Gateway (Uvicorn, 8000)
Stop-ProcessByPort 8000 "Voice Gateway"

# 3. Stop Spring Boot Backend (Tomcat, 8080)
Stop-ProcessByPort 8080 "Spring Boot Backend"

Write-Host "`nNote: PostgreSQL 18 on port 5432 was left running." -ForegroundColor Cyan
Write-Host "Demonstration services stopped successfully.`n" -ForegroundColor Green
