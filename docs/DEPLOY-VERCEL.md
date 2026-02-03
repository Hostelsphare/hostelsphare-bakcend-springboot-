# Deploy HostelSphere on Vercel (Step-by-Step)

**Important:** Vercel hosts **frontend apps** and **serverless functions**. It does **not** run:

- Java/Spring Boot backend
- PostgreSQL or Redis
- Long-running Python (FastAPI) servers

So we use Vercel for the **Admin Dashboard (React)** only. The backend, database, and AI services must be deployed elsewhere (e.g. Railway, Render, Supabase, Fly.io).

---

## Part 1: What Goes Where

| Component           | Where to deploy        | Vercel? |
|--------------------|------------------------|--------|
| Admin Dashboard    | **Vercel**             | Yes    |
| Mobile app         | Google Play / App Store| No (build locally or with EAS) |
| Core API (Java)    | Railway, Render, Fly.io, etc. | No |
| API Gateway        | Same as Core API or separate | No |
| PostgreSQL         | Supabase, Railway, Neon | No |
| Redis              | Upstash, Railway       | No |
| Face / Geo / Chatbot (Python) | Railway, Render, Fly.io | No |

Below: run locally first, then deploy the **Admin Dashboard to Vercel**, and point it to your backend URL.

---

## Part 2: Run the Project Locally (Recap)

1. Start PostgreSQL and Redis (or Docker).
2. Run migrations: `database/migrations/V1__initial_schema.sql`.
3. Start **Core API**: `cd backend && mvn -pl core-api spring-boot:run -Dspring-boot.run.profiles=dev`.
4. Start **Gateway**: `mvn -pl gateway spring-boot:run`.
5. Start **AI services** (face, geo, chatbot) on 8001, 8002, 8003.
6. Start **Admin**: `cd admin-dashboard && npm install && npm run dev` → http://localhost:3000.

Details: see [RUN-LOCALLY.md](RUN-LOCALLY.md).

---

## Part 3: Deploy Admin Dashboard to Vercel

### Step 1: Prepare the admin-dashboard for production build

From project root:

```bash
cd c:\Users\Arshad\HostelSphere\admin-dashboard
npm install
npm run build
```

If the build succeeds, Vercel will be able to build it too.

### Step 2: Use environment variable for API URL

The admin app should read the API base URL from an environment variable so you can set it on Vercel.

- **Development:** `http://localhost:8080` (or your backend URL).
- **Production (Vercel):** Your deployed backend URL, e.g. `https://your-api.railway.app`.

We’ll use `VITE_API_URL` (Vite exposes env vars prefixed with `VITE_` to the client).

### Step 3: Create a Vercel account and install CLI (optional)

1. Go to [vercel.com](https://vercel.com) and sign up / log in.
2. (Optional) Install Vercel CLI: `npm i -g vercel`.

### Step 4: Deploy from the admin-dashboard folder

**Option A – Deploy with Vercel CLI**

```bash
cd c:\Users\Arshad\HostelSphere\admin-dashboard
vercel
```

- Log in if prompted.
- Link to existing project or create new one.
- When asked for **root directory**, confirm current directory (e.g. `.` or `admin-dashboard` if you’re in repo root).
- After deploy, Vercel gives you a URL like `https://hostelsphere-admin-xxx.vercel.app`.

**Option B – Deploy from GitHub (recommended)**

1. Push your code to GitHub.
2. Go to [vercel.com/new](https://vercel.com/new).
3. Import the repository.
4. Set **Root Directory** to `admin-dashboard` (if your repo root is HostelSphere).
5. **Build Command:** `npm run build`
6. **Output Directory:** `dist`
7. **Install Command:** `npm install`
8. Add **Environment Variable:**
   - Name: `VITE_API_URL`
   - Value: `https://your-backend-url.com` (no trailing slash; this is the API gateway or core-api base, e.g. `https://api.yourproject.com`)
9. Click **Deploy**.

### Step 5: Set production environment variable on Vercel

In Vercel dashboard:

1. Open your project → **Settings** → **Environment Variables**.
2. Add:
   - **Name:** `VITE_API_URL`
   - **Value:** Your production API base URL (e.g. `https://your-core-api.railway.app` or `https://api.yourdomain.com`).
   - **Environment:** Production (and Preview if you want).

Redeploy so the new variable is applied.

---

## Part 4: Make the admin app use `VITE_API_URL`

The admin dashboard’s API client must use `VITE_API_URL` when set, and fall back to a default for local dev.

In `admin-dashboard/src/api/client.ts` use:

```ts
const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';
```

So:

- **Local:** no env set → `http://localhost:8080`.
- **Vercel:** `VITE_API_URL` set → your production backend.

(We’ll add this in the repo.)

---

## Part 5: Deploy the backend (so Vercel has something to call)

Vercel only serves the frontend. You need the API and DB somewhere. Example: **Railway**.

1. Go to [railway.app](https://railway.app), sign up.
2. **New Project** → **Deploy from GitHub** (or use “Empty project” and connect repo later).
3. Add **PostgreSQL** and **Redis** from Railway’s templates.
4. Add a **service** for your backend:
   - Build: from `backend` (or repo root with build command for `core-api`).
   - Or use Docker: build from `backend` with Dockerfile for `core-api`.
5. Set environment variables (e.g. `DATABASE_URL`, `REDIS_HOST`, `JWT_SECRET`, `AI_FACE_SERVICE_URL`, etc.) and get the public URL (e.g. `https://core-api-xxx.railway.app`).
6. Deploy Python AI services (face, geo, chatbot) as separate services or use serverless elsewhere; set their URLs in the Core API env.

Then set **VITE_API_URL** on Vercel to your **public backend URL** (e.g. `https://core-api-xxx.railway.app`). If you use a gateway in front of core-api, use the gateway URL.

---

## Part 6: CORS

Your backend must allow requests from the Vercel domain. In **Core API** (and Gateway if used), allow your frontend origin, e.g.:

- `https://your-admin-app.vercel.app`
- Or in dev: `http://localhost:3000`

Configure CORS in Spring (or in the gateway) for the `Origin` header so the browser allows requests from the Vercel URL.

---

## Summary

1. **Run locally:** DB → migrations → Core API → Gateway → AI services → Admin (see RUN-LOCALLY.md).
2. **Deploy admin to Vercel:** From `admin-dashboard`, deploy via CLI or GitHub; set `VITE_API_URL` to your production API URL; ensure API client uses `VITE_API_URL`.
3. **Backend/DB/AI:** Deploy separately (e.g. Railway, Render, Supabase) and point Vercel’s `VITE_API_URL` to that API.
4. **CORS:** Allow your Vercel origin in the backend.

After that, opening your Vercel URL will load the Admin Dashboard and it will call your deployed API.
