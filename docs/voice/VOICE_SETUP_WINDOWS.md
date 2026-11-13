# SachetSaarthi Voice Subsystem — Windows 11 Setup & Run Guide
**Document Version:** 1.0.0 | **Host Target:** Windows 10/11 x64 (AMD/Intel CPU)

---

## 1. System Requirements & Prerequisites

- **Operating System:** Windows 10 / 11 (64-bit)
- **CPU:** 4+ physical cores (AMD Ryzen or Intel Core i5/i7/i9)
- **RAM:** Minimum 8 GB (16 GB recommended)
- **GPU:** Optional. All models run natively on CPU via ONNX Runtime & INT8 quantization.
- **Installed Runtimes:**
  - Java 21 JDK (`java -version`)
  - Node.js 18+ & npm (`node -v`, `npm -v`)
  - Python 3.10+ (`python --version`)
  - Ollama for Windows (`ollama --version`)

---

## 2. Port Allocation Reference

| Port | Service | Technology | Description |
|---|---|---|---|
| **5173** | Citizen Frontend | React 18 + Vite + TS | Citizen PWA & Voice Studio |
| **8000** | Voice Gateway | FastAPI + WebSockets | Real-time VAD, ASR, TTS |
| **8080** | Core Backend | Spring Boot 3 + Java 21 | CAP Alerts, PostGIS, Safety Engine |
| **11434** | Local LLM | Ollama (`qwen2.5:3b`) | Emergency RAG language model |

---

## 3. Step-by-Step Local Startup Instructions

Open 4 separate PowerShell terminals to run the system components:

### Terminal 1: Local LLM Engine (Ollama)
```powershell
# Start Ollama server
ollama serve

# In another tab or after startup, confirm qwen2.5:3b is available:
ollama list
```
*If `qwen2.5:3b` is not yet installed, download it once:*
```powershell
ollama pull qwen2.5:3b
```

---

### Terminal 2: Spring Boot Authoritative Backend (Port 8080)
```powershell
cd C:\Users\OPS\Desktop\SachetSaarthi\backend\app

# Run with local H2 in-memory profile
java -jar "target\sachetsaarthi-app-0.1.0-SNAPSHOT.jar" --spring.profiles.active=h2
```
*Verify health check:*
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health"
# Returns: { "status": "UP", "service": "sachetsaarthi" }
```

---

### Terminal 3: Python Voice Gateway (Port 8000)
```powershell
cd C:\Users\OPS\Desktop\SachetSaarthi\voice-service

# Activate virtual environment
.\.venv\Scripts\Activate.ps1

# Start FastAPI Uvicorn server on port 8000
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```
*Verify gateway health check:*
```powershell
Invoke-RestMethod -Uri "http://localhost:8000/health"
# Returns: { "status": "UP", "spring_boot_connected": true, ... }
```

---

### Terminal 4: React Citizen Frontend (Port 5173)
```powershell
cd C:\Users\OPS\Desktop\SachetSaarthi\frontend

# Start Vite development server
npm run dev
```
*Open citizen application:*
Navigate browser to: **`http://localhost:5173`**
Access the Voice Studio directly at: **`http://localhost:5173/voice`**

---

## 4. Running Automated Test Suites

### 1. Python Voice Gateway Test Suite (Pytest)
```powershell
cd C:\Users\OPS\Desktop\SachetSaarthi\voice-service
.\.venv\Scripts\python.exe -m pytest -v
# Output: 13 passed in 4.36s
```

### 2. Frontend Test Suite (Vitest)
```powershell
cd C:\Users\OPS\Desktop\SachetSaarthi\frontend
npm test
# Output: 9 test files passed, 29 tests passed
```

### 3. Frontend Production Build Check
```powershell
cd C:\Users\OPS\Desktop\SachetSaarthi\frontend
npm run build
# Output: built in ~8.7s (exit code 0)
```
