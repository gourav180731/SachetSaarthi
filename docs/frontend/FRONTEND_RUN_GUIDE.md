# SachetSaarthi — Independent Frontend & Backend Run Guide

This guide details how to launch, run, and verify the SachetSaarthi application as two decoupled, independently runnable services:
1. **Backend Application**: Spring Boot + Java (Serving APIs on `http://localhost:8080`)
2. **Frontend Application**: React 18 + TypeScript + Vite (Serving SPA/PWA on `http://localhost:5173`)

---

## 1. System Requirements

- **Java JDK**: Version 22 (or 17–25)
- **Node.js**: Version 18.x or 20.x+
- **npm**: Version 9.x+
- **Browser**: Modern Chromium/Firefox/Safari browser with microphone support

---

## 2. Independent Run Instructions

### Step 1: Start the Spring Boot Backend (Port 8080)

Open **Terminal 1** at the project root (`c:\Users\OPS\Desktop\SachetSaarthi`):

```powershell
# Option A: Run packaged JAR with in-memory H2 profile (Fastest)
java -jar "backend/app/target/sachetsaarthi-app-0.1.0-SNAPSHOT.jar" --spring.profiles.active=h2

# Option B: Run with Maven Wrapper
cd backend
.\mvnw.cmd -pl app spring-boot:run -Dmaven.compiler.release=22 -Dspring-boot.run.profiles=h2
```

**Verification:**
Once started, verify the backend is healthy:
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health" -Method Get
# Expected output: {"status":"UP","service":"sachetsaarthi",...}
```

---

### Step 2: Start the Vite Frontend (Port 5173)

Open **Terminal 2** at the project root (`c:\Users\OPS\Desktop\SachetSaarthi`):

```powershell
# Navigate to the frontend workspace
cd frontend

# Install dependencies (if not already installed)
npm install

# Start Vite development server
npm run dev
```

**Verification:**
Vite will output:
```
  VITE v6.x.x  ready in ~800 ms

  ➜  Local:   http://localhost:5173/
  ➜  Network: http://<ip>:5173/
```

Open your browser to `http://localhost:5173/`.

---

## 3. Proxy Configuration & Architecture

During development, the Vite dev server acts as a reverse proxy to prevent Cross-Origin Resource Sharing (CORS) blocks:

- All frontend calls to `/api/*` are automatically forwarded to `http://localhost:8080/api/*`.
- Configured in [`frontend/vite.config.ts`](file:///c:/Users/OPS/Desktop/SachetSaarthi/frontend/vite.config.ts):
  ```typescript
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
      },
    },
  }
  ```

To point the frontend to an alternate backend location (e.g., staging or production server), create a `.env.local` file inside `frontend/`:
```env
VITE_API_BASE_URL=http://localhost:8080
```

---

## 4. Key Application URLs

| Interface | URL | Description |
|-----------|-----|-------------|
| **Citizen Assistance PWA** | `http://localhost:5173/` | Voice & text emergency assistance in Hindi, Maithili, English |
| **Admin Control Console** | `http://localhost:5173/admin` | Document review, audit log inspection, metrics overview |
| **Offline Protocols Page** | `http://localhost:5173/offline` | Offline safety guidance & emergency telephone numbers |
| **Backend REST Health Check** | `http://localhost:8080/api/v1/health` | Backend status and readiness probe |
| **Swagger / OpenAPI Documentation** | `http://localhost:8080/swagger-ui.html` | Interactive REST API documentation |

---

## 5. Building for Production

To create an optimized production build of the frontend:

```powershell
cd frontend
npm run build
```
This generates static production artifacts in `frontend/dist/`.

To preview the production build locally:
```powershell
npm run preview
```

---

## 6. Troubleshooting

1. **Port 8080 or 5173 already in use:**
   - Check listening processes: `Get-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess`
   - Terminate if appropriate or configure alternate port in `vite.config.ts` or `application.yml`.
2. **Microphone permission blocked:**
   - Ensure the browser has granted microphone access to `localhost:5173`.
   - If audio recording fails, the system automatically presents the text input fallback.
3. **Admin login fails:**
   - By default in H2/dev mode, dynamic session login generates session tokens via `POST /api/v1/admin/auth/login`. Ensure backend is reachable.
