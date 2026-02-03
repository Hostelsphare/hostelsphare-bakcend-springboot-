# HostelSphere – Production Deployment Checklist

Use this checklist before deploying to production.

## Security

- [ ] **JWT secret** – Use a strong 256-bit+ secret; store in env/vault, never in repo.
- [ ] **Database** – Strong password; restrict network access; use TLS.
- [ ] **CORS** – Restrict origins in gateway and core-api to your frontend domains.
- [ ] **Rate limiting** – Enable on gateway for `/api/auth/login` and `/api/attendance/mark`.
- [ ] **HTTPS** – Terminate TLS at load balancer/reverse proxy; no plain HTTP in production.
- [ ] **Secrets** – No secrets in code or in Docker images; use env or secret manager.

## Environment

- [ ] **DATABASE_URL** – Production PostgreSQL (Supabase or managed).
- [ ] **REDIS_HOST / REDIS_PORT** – Production Redis.
- [ ] **JWT_SECRET** – Same value in gateway and core-api.
- [ ] **AI_*_SERVICE_URL** – Internal URLs for face/geo/chatbot services.
- [ ] **OPENAI_API_KEY** (optional) – For chatbot LLM; store securely.

## Database

- [ ] Run migrations (V1) on production DB; do not use `ddl-auto: update` in prod (use `validate`).
- [ ] Backups – Automated daily backups; test restore.
- [ ] Indexes – Ensure indexes on attendance(student_id, marked_at), complaints(status), etc.

## Scalability

- [ ] **Core API** – Stateless; run multiple instances behind load balancer.
- [ ] **Gateway** – Stateless; scale horizontally.
- [ ] **Redis** – Use for session/cache; consider cluster for high availability.
- [ ] **AI services** – Scale face/geo/chatbot independently; consider queue for batch face jobs.

## Monitoring & Logging

- [ ] **Health** – `/actuator/health` exposed (restrict to internal or admin).
- [ ] **Logging** – Structured logs; ship to central logging (e.g. ELK, CloudWatch).
- [ ] **Metrics** – JVM and HTTP metrics; alert on error rate and latency.
- [ ] **Alerts** – Pager/email for downtime or high error rate.

## Application

- [ ] **Face embeddings** – Store in object storage or DB; backup regularly.
- [ ] **Geo-fence** – Set correct `geo_center_lat/lng` and `geo_radius_meters` per hostel.
- [ ] **Sample data** – Remove or change default test users and passwords.

## Mobile & Admin

- [ ] **API base URL** – Point to production gateway (HTTPS).
- [ ] **Push notifications** – Configure FCM/APNs if using notifications.
- [ ] **Admin** – Restrict access by IP or VPN if sensitive.

## Final

- [ ] Run smoke tests: login, mark attendance (with mock face/geo if needed), leave, complaint, chat.
- [ ] Document runbooks for common failures and rollback steps.
