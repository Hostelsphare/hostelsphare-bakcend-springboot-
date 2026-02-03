# HostelSphere – AI-Powered Hostel Attendance & Management System

Production-grade, AI-integrated, cross-platform hostel management with facial recognition attendance, geo-fencing, anti-spoofing, and a GenAI hostel assistant.

## Features

- **Facial recognition attendance** – Face capture + verification (DeepFace) and anti-spoof checks
- **Geo-fencing & fake GPS detection** – Location validation within hostel boundary
- **Multi-role access** – Student, Warden, Parent, Admin
- **Leave & complaints** – Apply leave, raise complaints, warden approval
- **GenAI chatbot** – Hostel rules, FAQs, leave/complaint guidance (OpenAI/Gemini compatible)
- **Notifications** – Architecture ready for push/email/SMS

## Tech Stack

| Layer | Stack |
|-------|--------|
| **Backend** | Java 21, Spring Boot 3, Spring Security, JWT, PostgreSQL, Redis |
| **API Gateway** | Spring Cloud Gateway |
| **AI services** | Python, FastAPI, DeepFace/OpenCV, optional LLM |
| **Mobile** | React Native (Android & iOS) |
| **Admin** | React, Vite |
| **Deployment** | Docker, Docker Compose |

## Repository Layout

```
HostelSphere/
├── docs/                 # Architecture, DB schema
├── database/migrations/  # PostgreSQL schema (V1)
├── backend/
│   ├── gateway/         # API Gateway (JWT, routing)
│   └── core-api/        # Auth, attendance, leave, complaints, chat
├── ai-services/
│   ├── face-api/        # Face verify/register, anti-spoof
│   ├── geo-api/         # Geo-fence, fake GPS
│   └── chatbot-api/     # LLM + RAG hostel assistant
├── mobile/              # React Native app (Student/Warden)
├── admin-dashboard/     # React admin web
├── docker-compose.yml
└── README.md
```

## Step-by-Step: Run Locally + Deploy on Vercel

- **Run locally:** [docs/STEP-BY-STEP-RUN-AND-DEPLOY.md](docs/STEP-BY-STEP-RUN-AND-DEPLOY.md) (single checklist)
- **Run locally (detailed):** [docs/RUN-LOCALLY.md](docs/RUN-LOCALLY.md)
- **Deploy admin on Vercel:** [docs/DEPLOY-VERCEL.md](docs/DEPLOY-VERCEL.md)

## Quick Start

### Prerequisites

- Java 21, Maven
- Node 18+, npm/yarn
- PostgreSQL 16, Redis 7 (or use Docker)
- Python 3.11+ (for AI services)

### 1. Database

Create DB and run migrations:

```bash
createdb hostelsphere
psql -d hostelsphere -f database/migrations/V1__initial_schema.sql
```

Or use Supabase/any PostgreSQL; schema is compatible.

### 2. Backend (Core API)

```bash
cd backend
mvn -pl core-api spring-boot:run -Dspring-boot.run.profiles=dev
```

Defaults: `localhost:8081`, DB `localhost:5432/hostelsphere`, Redis `localhost:6379`. Set `DATABASE_URL`, `JWT_SECRET`, etc. via env or `application-dev.yml`.

### 3. API Gateway (optional; for unified 8080)

```bash
cd backend
mvn -pl gateway spring-boot:run
```

Gateway runs on 8080 and forwards `/api/**` to core-api (8081). Set `CORE_API_URI` and `JWT_SECRET` (same as core-api).

### 4. AI Services (Python)

```bash
# Face API (port 8001)
cd ai-services/face-api && pip install -r requirements.txt && uvicorn main:app --port 8001

# Geo API (port 8002)
cd ai-services/geo-api && pip install -r requirements.txt && uvicorn main:app --port 8002

# Chatbot API (port 8003, optional OPENAI_API_KEY for LLM)
cd ai-services/chatbot-api && pip install -r requirements.txt && uvicorn main:app --port 8003
```

### 5. Mobile (React Native)

```bash
cd mobile
npm install
npx react-native start
# In another terminal: npx react-native run-android or run-ios
```

Set API base URL in `src/api/client.ts` (e.g. `http://localhost:8080/api` or your gateway).

### 6. Admin Dashboard (React)

```bash
cd admin-dashboard
npm install
npm run dev
```

Open http://localhost:3000. Set API base in `src/api/client.ts`.

### 7. Docker (all services)

```bash
docker-compose up -d
```

Runs: PostgreSQL, Redis, core-api (8081), gateway (8080), face-api (8001), geo-api (8002), chatbot-api (8003). Run DB migrations once (see above or mount migration script).

## API Overview

- **Auth:** `POST /api/auth/login`, `POST /api/auth/register`, `POST /api/auth/refresh`
- **Attendance:** `POST /api/attendance/mark`, `GET /api/attendance/me`, `GET /api/attendance/me/today`
- **Leave:** `POST /api/leaves`, `GET /api/leaves/me`, `POST /api/leaves/{id}/approve`
- **Complaints:** `POST /api/complaints`, `GET /api/complaints/me`, `PATCH /api/complaints/{id}`
- **Chat:** `POST /api/chat`

Swagger UI when running core-api: http://localhost:8081/swagger-ui.html (or via gateway if configured).

## Sample Data & Seeding

Use `database/seed_sample_data.sql` (see below) to insert roles, a sample hostel, and test users. First run V1 schema, then seed.

## Production Checklist

See [docs/PRODUCTION-CHECKLIST.md](docs/PRODUCTION-CHECKLIST.md) for security, env, scaling, and monitoring.

## License

Proprietary / Educational use.
