# HostelSphere: Step-by-Step Run Locally + Deploy on Vercel

Use this as your main checklist. Detailed notes are in [RUN-LOCALLY.md](RUN-LOCALLY.md) and [DEPLOY-VERCEL.md](DEPLOY-VERCEL.md).

---

## Part A: Run the Project Locally

### 1. Prerequisites

- Node 18+, Java 21, Maven, Python 3.11+, PostgreSQL 16+, Redis 7+
- Or: Docker Desktop (for DB and Redis only)

### 2. Start database and Redis

**Using Docker:**

```bash
cd c:\Users\Arshad\HostelSphere

docker run -d --name hostelsphere-postgres -e POSTGRES_DB=hostelsphere -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16-alpine
docker run -d --name hostelsphere-redis -p 6379:6379 redis:7-alpine
```

### 3. Run migrations

```bash
docker exec -i hostelsphere-postgres psql -U postgres -d hostelsphere < database/migrations/V1__initial_schema.sql
```

Optional – seed data:

```bash
docker exec -i hostelsphere-postgres psql -U postgres -d hostelsphere < database/seed_sample_data.sql
```

### 4. Start Core API (backend)

```bash
cd backend
mvn -pl core-api spring-boot:run -Dspring-boot.run.profiles=dev
```

Wait until you see “Started CoreApiApplication”. Leave this terminal open.

### 5. Start API Gateway

**New terminal:**

```bash
cd c:\Users\Arshad\HostelSphere\backend
mvn -pl gateway spring-boot:run
```

Leave open. API base for frontends: **http://localhost:8080**

### 6. Start AI services (3 terminals)

**Terminal 1 – Face API:**

```bash
cd c:\Users\Arshad\HostelSphere\ai-services\face-api
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8001
```

**Terminal 2 – Geo API:**

```bash
cd c:\Users\Arshad\HostelSphere\ai-services\geo-api
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8002
```

**Terminal 3 – Chatbot API:**

```bash
cd c:\Users\Arshad\HostelSphere\ai-services\chatbot-api
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8003
```

### 7. Start Admin Dashboard

**New terminal:**

```bash
cd c:\Users\Arshad\HostelSphere\admin-dashboard
npm install
npm run dev
```

Open **http://localhost:3000**. It will use **http://localhost:8080** by default (no env needed for local).

### 8. (Optional) Start Mobile app

**New terminal:**

```bash
cd c:\Users\Arshad\HostelSphere\mobile
npm install
npx react-native start
```

Another terminal: `npx react-native run-android` or `run-ios`.  
Set API base in `mobile/src/api/client.ts` to `http://10.0.2.2:8080/api` for Android emulator.

---

## Part B: Deploy Admin Dashboard on Vercel

Only the **Admin Dashboard (React)** runs on Vercel. The Java backend, PostgreSQL, Redis, and Python AI services must be hosted elsewhere (e.g. Railway, Render).

### 1. Ensure admin builds

```bash
cd c:\Users\Arshad\HostelSphere\admin-dashboard
npm install
npm run build
```

Fix any build errors before deploying.

### 2. Deploy to Vercel

**Option A – Vercel website (recommended)**

1. Push your code to **GitHub**.
2. Go to [vercel.com](https://vercel.com) → Sign in → **Add New** → **Project**.
3. Import your **GitHub repository**.
4. **Root Directory:** Click “Edit” and set to **`admin-dashboard`**.
5. **Framework Preset:** Vite (auto-detected).
6. **Build Command:** `npm run build`
7. **Output Directory:** `dist`
8. **Environment Variables:** Add:
   - **Name:** `VITE_API_URL`
   - **Value:** Your **production backend URL** (e.g. `https://your-api.railway.app` or `https://api.yourdomain.com`) — **no trailing slash**.
9. Click **Deploy**.

**Option B – Vercel CLI**

```bash
cd c:\Users\Arshad\HostelSphere\admin-dashboard
npm i -g vercel
vercel
```

Follow prompts. Then in Vercel Dashboard → Project → **Settings** → **Environment Variables**, add `VITE_API_URL` with your backend URL and **redeploy**.

### 3. Backend and DB for production

Your Vercel app needs a live API. Deploy backend and DB elsewhere, for example:

- **Railway:** New project → Add PostgreSQL + Redis → Deploy Core API (from `backend` with Docker or Maven). Use the public URL as `VITE_API_URL`.
- **Render:** Web service for Core API, add PostgreSQL and Redis.
- **Supabase:** PostgreSQL; run migrations there. Run Core API on Render/Railway and point it to Supabase DB.

Then set **VITE_API_URL** on Vercel to that backend URL and redeploy.

### 4. CORS

In your **deployed** Core API (and Gateway if used), allow the Vercel domain, e.g.:

- `https://your-project.vercel.app`

So the browser allows requests from the admin app to your API.

---

## Quick reference

| Step | Action              | Command / URL |
|------|---------------------|----------------|
| A.2  | Start Postgres+Redis| `docker run ...` (see above) |
| A.3  | Migrations          | `docker exec ... < V1__initial_schema.sql` |
| A.4  | Core API            | `mvn -pl core-api spring-boot:run -Dspring-boot.run.profiles=dev` |
| A.5  | Gateway              | `mvn -pl gateway spring-boot:run` |
| A.6  | Face / Geo / Chatbot| `uvicorn main:app --port 8001/8002/8003` |
| A.7  | Admin                | `npm run dev` → http://localhost:3000 |
| B.2  | Deploy admin         | Vercel: import repo, root `admin-dashboard`, set `VITE_API_URL` |
| B.3  | Deploy backend/DB    | Railway / Render / etc. |
| B.4  | CORS                 | Allow Vercel origin in backend |

For more detail: [RUN-LOCALLY.md](RUN-LOCALLY.md) and [DEPLOY-VERCEL.md](DEPLOY-VERCEL.md).
