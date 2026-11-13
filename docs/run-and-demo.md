# SACHETSAARTHI System Startup & Demonstration Guide

## 1. Prerequisites

- **Java Development Kit:** JDK 22 installed (`C:\Program Files\Java\jdk-22`).
- **Node.js:** Node.js 18+ and npm.
- **Python:** Python 3.10+ (for Voice Gateway).
- **Database:** PostgreSQL 16/18 with PostGIS (production) or built-in H2 PostgreSQL-mode (local standalone).

---

## 2. Startup Instructions

### 2.1 Backend Startup (Spring Boot)

To run the Spring Boot backend with the demonstration environment:
```cmd
set JAVA_HOME=C:\Program Files\Java\jdk-22
set PATH=%JAVA_HOME%\bin;%PATH%
cd backend\app
..\mvnw.cmd spring-boot:run -Dmaven.compiler.release=22 -Dspring-boot.run.profiles=h2
```
Or run the packaged JAR directly:
```cmd
java -jar target\sachetsaarthi-app-0.1.0-SNAPSHOT.jar --spring.profiles.active=h2
```
The backend initializes on port `8080`.
- API Health Check: `http://localhost:8080/actuator/health`
- Active Incident: `http://localhost:8080/api/v1/incidents/active`
- Emergency Shelters: `http://localhost:8080/api/v1/shelters`
- Operational Metrics: `http://localhost:8080/api/v1/outcomes/metrics`

### 2.2 Frontend Startup (Vite React PWA)

In a separate terminal:
```cmd
cd frontend
npm run dev
```
The application opens at `http://localhost:5173`.

### 2.3 Python Voice Gateway Startup

In a separate terminal:
```cmd
cd voice-service
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

---

## 3. Demonstration Walkthrough (Bihar Kosi-Kamla Scenario)

All demonstration seed data is clearly flagged with `is_demonstration = true` in `V12__demo_seed_data.sql`.

### Step 1: Citizen Emergency Home & Alert Context
1. Open `http://localhost:5173`.
2. Observe active Bihar Flood warning banner for Supaul and Madhubani districts.
3. Observe direct helpline links (112, 1070, 1078).

### Step 2: Citizen Distress Intake (Online & Offline)
1. Click **"Request Emergency Rescue"** or visit `/shelters`.
2. The `DistressRequestModal` opens.
3. Select **"Flood Water Rescue / Evacuation"**, enter Village Ward 4, Supaul, and affected count of 4.
4. Click **"Submit Emergency Request"**.
5. Note the generated case number (e.g. `CASE-100001`).

### Step 3: Shelters & Evacuation Routes
1. Navigate to `/shelters`.
2. Inspect the live shelters:
   - *Nirmali High School Relief Camp:* 350 / 500 capacity (70% full, `ACTIVE`).
   - *Supaul Polytechnic Center:* 780 / 800 capacity (`NEAR_CAPACITY`).
   - *Supaul Town Hall:* 300 / 300 capacity (`FULL`).
3. Click the **"Evacuation Corridors"** tab to see National Highway 27 (`OPEN`) and State Highway 56 (`CAUTION` with 30 cm water depth).

### Step 4: Incident Commander & Operations Workspace
1. Navigate to `/admin`.
2. Log in with admin credentials (`admin` / `admin`).
3. Select **"IRS Incident Operations Workspace"**.
4. Review the **Incident Command Header**:
   - Active Incident: *Bihar Kosi-Kamla River Basin Flood Emergency Response*
   - Severity: `SEVERE`
   - IRT Status: `IRT ACTIVATED` (Incident Commander: District Magistrate, Supaul)
5. Switch to **Operations Section**:
   - View the submitted distress case.
   - Click **"Dispatch Team"**: Enter team *"NDRF 9th Battalion Team 2"*, Officer *"Insp. Rajiv Kumar"*, Boat equipment.
   - Click **"Record & Dispatch"**. The case transitions to `DISPATCHED`.
   - Click **"Confirm Arrival"** ──► transitions to `ARRIVED`.
   - Click **"Resolve Case"** ──► enters outcome details and marks `RESOLVED`.

### Step 5: Citizen Case Tracking & Feedback
1. Navigate to `/track-case`.
2. Search for the case number.
3. Observe full progression from `RECEIVED` to `RESOLVED`, along with dispatched team details.
4. Fill out the **Assistance Feedback Form**: Select *"Yes, assistance arrived"*, 5-star rating, and submit.
5. In the Operations Workspace, observe the live assistance rate and satisfaction metrics update immediately!
