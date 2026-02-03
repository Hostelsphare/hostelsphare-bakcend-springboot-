# Deploy Backend to Railway (Step-by-Step)

## 1. Sign up at Railway
- Go to https://railway.app
- Sign up with GitHub (easiest)

## 2. Create New Project
- Click "New Project"
- Select "Deploy from GitHub repo" (or "Empty Project" if you haven't pushed to GitHub yet)

## 3. Add PostgreSQL Database
- In your Railway project, click "+ New"
- Select "Database" → "Add PostgreSQL"
- Railway will create a PostgreSQL instance
- Copy the DATABASE_URL (you'll need it)

## 4. Add Redis (Optional but recommended)
- Click "+ New" → "Database" → "Add Redis"
- Copy the REDIS_URL

## 5. Deploy Core API (Backend)
- Click "+ New" → "GitHub Repo" → Select your HostelSphere repo
- OR: "Empty Service" → Connect GitHub repo
- Set Root Directory: `backend`
- Set Build Command: `cd core-api && mvn clean package -DskipTests`
- Set Start Command: `cd core-api && java -jar target/*.jar`
- Add Environment Variables:
  - DATABASE_URL: (from PostgreSQL service)
  - REDIS_HOST: (from Redis service, extract host)
  - REDIS_PORT: (from Redis service, extract port)
  - JWT_SECRET: (generate a long random string)
  - AI_FACE_SERVICE_URL: http://face-api:8001 (or public URL if separate)
  - AI_GEO_SERVICE_URL: http://geo-api:8002
  - AI_CHATBOT_SERVICE_URL: http://chatbot-api:8003
- Railway will build and deploy

## 6. Run Database Migrations
- In Railway PostgreSQL service, click "Connect" → "Query"
- Copy contents of `database/migrations/V1__initial_schema.sql`
- Paste and run in Railway's SQL editor

## 7. Deploy Python AI Services (Optional - can run separately)
- Create 3 more services for face-api, geo-api, chatbot-api
- Or deploy them as separate Railway services
- Update AI_*_SERVICE_URL in Core API to point to their public URLs

## 8. Get Your Backend URL
- Railway gives you a public URL like: https://core-api-production.up.railway.app
- This is your backend URL

## 9. Deploy Admin Dashboard to Vercel
- Go to vercel.com
- Import your GitHub repo
- Set Root Directory: `admin-dashboard`
- Add Environment Variable: VITE_API_URL = https://core-api-production.up.railway.app
- Deploy

Done! Your admin dashboard on Vercel will call your Railway backend.
