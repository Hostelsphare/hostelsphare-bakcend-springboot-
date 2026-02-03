# Step-by-Step: Run HostelSphere Locally

Follow these steps in order. Estimated time: 15–20 minutes (first run).

---

## Prerequisites

Install these before starting:

| Tool | Version | Check command |
|------|---------|----------------|
| **Node.js** | 18+ | `node -v` |
| **npm** | 9+ | `npm -v` |
| **Java** | 21 | `java -version` |
| **Maven** | 3.9+ | `mvn -v` |
| **Python** | 3.11+ | `python --version` |
| **PostgreSQL** | 16 (or 14+) | `psql --version` |
| **Redis** | 7 (or 6+) | `redis-cli --version` |

Optional: **Docker Desktop** if you prefer running DB and Redis in containers.

---

## Step 1: Clone / Open the Project

```bash
cd c:\Users\Arshad\HostelSphere
```

(Or your actual project path.)

---

## Step 2: Start Database and Redis

### Option A – Using Docker (easiest)

```bash
# From project root
docker run -d --name hostelsphere-postgres -e POSTGRES_DB=hostelsphere -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16-alpine

docker run -d --name hostelsphere-redis -p 6379:6379 redis:7-alpine
```

### Option B – Local PostgreSQL and Redis

- Start PostgreSQL and create a database named `hostelsphere`.
- Start Redis on port `6379`.

---

## Step 3: Run Database Migrations

Using `psql` (or any PostgreSQL client):

```bash
# If using Docker postgres:
docker exec -i hostelsphere-postgres psql -U postgres -d hostelsphere < database/migrations/V1__initial_schema.sql
```

Or from your machine if `psql` is in PATH:

```bash
psql -h localhost -U postgres -d hostelsphere -f database/migrations/V1__initial_schema.sql
```

(Enter your PostgreSQL password when prompted.)

Optional – seed sample data (test hostel + users):

```bash
docker exec -i hostelsphere-postgres psql -U postgres -d hostelsphere < database/seed_sample_data.sql
```

Or:

```bash
psql -h localhost -U postgres -d hostelsphere -f database/seed_sample_data.sql
```

> **Note:** Seed script uses a placeholder BCrypt hash. For real login, create a user via the Register API or generate a proper hash and update the seed.

---

## Step 4: Start the Backend (Core API)

From the project root:

```bash
cd backend
mvn -pl core-api spring-boot:run -Dspring-boot.run.profiles=dev
```

Leave this terminal open. When you see something like “Started CoreApiApplication”, the API is ready.

- Core API: **http://localhost:8081**
- Swagger UI: **http://localhost:8081/swagger-ui.html**

Default config (in `core-api/src/main/resources/application.yml` and `application-dev.yml`):

- DB: `jdbc:postgresql://localhost:5432/hostelsphere`, user `postgres`, password `postgres`
- Redis: `localhost:6379`
- JWT secret: value from `application.yml` (change in production)

---

## Step 5: Start the API Gateway (optional but recommended)

Open a **new** terminal:

```bash
cd c:\Users\Arshad\HostelSphere\backend
mvn -pl gateway spring-boot:run
```

When it’s up:

- Gateway: **http://localhost:8080**
- All API calls for the frontends should go to **http://localhost:8080** (gateway forwards to core-api).

Ensure `gateway/src/main/resources/application.yml` has:

- `CORE_API_URI: http://localhost:8081`
- Same `JWT_SECRET` as core-api (or leave default for local dev).

---

## Step 6: Start AI Services (Python)

Open **three** more terminals (or run in background).

**Terminal 1 – Face API (port 8001):**

```bash
cd c:\Users\Arshad\HostelSphere\ai-services\face-api
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8001
```

**Terminal 2 – Geo API (port 8002):**

```bash
cd c:\Users\Arshad\HostelSphere\ai-services\geo-api
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8002
```

**Terminal 3 – Chatbot API (port 8003):**

```bash
cd c:\Users\Arshad\HostelSphere\ai-services\chatbot-api
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8003
```

Optional: set `OPENAI_API_KEY` in the environment for the chatbot to use an LLM.

Core API is already configured to call:

- Face: `http://localhost:8001`
- Geo: `http://localhost:8002`
- Chatbot: `http://localhost:8003`

---

## Step 7: Run the Admin Dashboard (React)

New terminal:

```bash
cd c:\Users\Arshad\HostelSphere\admin-dashboard
npm install
npm run dev
```

Open **http://localhost:3000**.

- Login uses the Core API (via gateway at `http://localhost:8080/api`).  
- If you only ran Core API (no gateway), change the API base in the admin app to `http://localhost:8081/api` (see `admin-dashboard/src/api/client.ts`).

---

## Step 8: Run the Mobile App (React Native)

New terminal:

```bash
cd c:\Users\Arshad\HostelSphere\mobile
npm install
npx react-native start
```

In another terminal:

- Android: `npx react-native run-android`
- iOS (Mac only): `npx react-native run-ios`

On Android emulator, use **http://10.0.2.2:8080/api** as API base (so the emulator can reach your machine’s gateway). Set this in `mobile/src/api/client.ts`.

---

## Quick Checklist

| Step | Service           | URL                     | Status   |
|------|-------------------|-------------------------|----------|
| 2    | PostgreSQL        | localhost:5432          | Running  |
| 2    | Redis             | localhost:6379          | Running  |
| 3    | Migrations        | -                       | Applied  |
| 4    | Core API          | http://localhost:8081   | Running  |
| 5    | Gateway           | http://localhost:8080   | Running  |
| 6    | Face API          | http://localhost:8001   | Running  |
| 6    | Geo API           | http://localhost:8002   | Running  |
| 6    | Chatbot API       | http://localhost:8003   | Running  |
| 7    | Admin dashboard   | http://localhost:3000   | Running  |
| 8    | Mobile            | Metro + device/emulator | Running  |

---

## Troubleshooting

- **Core API won’t start:** Check DB is running and migrations are applied. Check `DATABASE_URL` / `application-dev.yml`. For first run with empty DB, `ddl-auto: update` in dev is OK.
- **Gateway 401 on /api/…:** Ensure JWT_SECRET matches core-api and you’re sending a valid `Authorization: Bearer <token>` after login.
- **Attendance / face / geo fails:** Ensure all three AI services (8001, 8002, 8003) are running and reachable from the machine where Core API runs.
- **Admin or mobile can’t login:** Point API base URL to the gateway (http://localhost:8080) or directly to core-api (http://localhost:8081) and ensure CORS allows your frontend origin.

---

## One-Command Option: Docker Compose

To run backend + AI services + DB + Redis in one go:

```bash
cd c:\Users\Arshad\HostelSphere
docker-compose up -d
```

Then run migrations (Step 3) once. After that, run only the admin dashboard (and optionally mobile) locally if you want:

```bash
cd admin-dashboard && npm install && npm run dev
```

Admin will call the API at **http://localhost:8080** (gateway) when all services are in Docker.
