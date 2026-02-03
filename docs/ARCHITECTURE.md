# HostelSphere – System Architecture

## 1. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────────┐
│                                    CLIENTS                                               │
├──────────────────────┬──────────────────────┬──────────────────────┬────────────────────┤
│  React Native App    │  React Admin Web     │  Parent Portal       │  Future: SMS/Email  │
│  (Student/Warden)    │  (Admin Dashboard)   │  (Web/Mobile)        │  Notifications      │
└──────────┬───────────┴──────────┬───────────┴──────────┬───────────┴──────────┬─────────┘
           │                      │                      │                      │
           └──────────────────────┴──────────────────────┴──────────────────────┘
                                          │
                                          ▼
┌─────────────────────────────────────────────────────────────────────────────────────────┐
│                              API GATEWAY (Spring Cloud Gateway)                           │
│                    Auth (JWT), Rate Limit, Routing, CORS, Logging                        │
└─────────────────────────────────────────────────────────────────────────────────────────┘
                                          │
     ┌───────────────────────────────────┼───────────────────────────────────┐
     ▼                                   ▼                                   ▼
┌─────────────────┐           ┌─────────────────┐           ┌─────────────────────────────┐
│  CORE API       │           │  AI GATEWAY      │           │  NOTIFICATION SERVICE       │
│  (Spring Boot)  │           │  (Spring Boot)  │           │  (Spring Boot / Future)      │
│  - Auth/JWT     │           │  - Proxy to AI   │           │  - Push, Email, SMS         │
│  - Users/Roles  │           │  - Face, Geo,    │           │  - Emergency broadcast      │
│  - Attendance   │           │    Chatbot       │           │                             │
│  - Leave/Rooms  │           │  - Anti-spoof    │           │                             │
│  - Complaints   │           │                   │           │                             │
└────────┬────────┘           └────────┬─────────┘           └──────────────┬──────────────┘
         │                             │                                    │
         │         ┌───────────────────┼───────────────────┐                │
         │         ▼                   ▼                   ▼                │
         │  ┌─────────────┐    ┌─────────────┐    ┌─────────────────┐       │
         │  │ Face API    │    │ Geo API     │    │ Chatbot API      │       │
         │  │ (FastAPI)   │    │ (FastAPI)   │    │ (FastAPI)        │       │
         │  │ DeepFace    │    │ Geo-fence   │    │ LLM + RAG        │       │
         │  │ Anti-spoof  │    │ Fake GPS    │    │ Vector DB        │       │
         │  └─────────────┘    └─────────────┘    └─────────────────┘       │
         │                                                                   │
         ▼                                                                   ▼
┌─────────────────────────────────────────────────────────────────────────────────────────┐
│                              DATA LAYER                                                   │
├──────────────────┬──────────────────┬──────────────────┬────────────────────────────────┤
│  PostgreSQL      │  Redis            │  Object Storage   │  Vector DB (pgvector/Qdrant)   │
│  (Supabase OK)   │  Cache / Sessions │  Face images     │  Chatbot knowledge             │
└──────────────────┴──────────────────┴──────────────────┴────────────────────────────────┘
```

## 2. Service Boundaries

| Service | Stack | Responsibility |
|--------|--------|----------------|
| **API Gateway** | Spring Boot 3, Spring Cloud Gateway | Routing, JWT validation, rate limiting |
| **Core API** | Spring Boot 3, Java 21 | Auth, users, attendance, leave, rooms, complaints |
| **AI Gateway** | Spring Boot 3 | Orchestrates calls to Python AI services |
| **Face Service** | Python, FastAPI, DeepFace/OpenCV | Registration, verification, anti-spoof |
| **Geo Service** | Python, FastAPI | Geo-fence, fake GPS, anomaly |
| **Chatbot Service** | Python, FastAPI, LLM | RAG over hostel knowledge, FAQs |
| **Notification** | Spring Boot (or external) | Push, email, SMS, broadcast |

## 3. Authentication & Authorization

- **JWT** issued by Core API after login (short-lived access + refresh token).
- **Roles:** `STUDENT`, `WARDEN`, `PARENT`, `ADMIN`.
- **Permissions:** Resource-based (e.g. `attendance:mark`, `leave:approve`, `complaint:manage`).
- API Gateway validates JWT and forwards `X-User-Id`, `X-Roles` to downstream services.

## 4. Attendance Flow

1. Student opens React Native app → captures face + sends GPS.
2. App calls Core API: `POST /api/attendance/mark` with image + lat/lng + device info.
3. Core API calls AI Gateway → Face Service (verify + anti-spoof) and Geo Service (fence + fake GPS).
4. If both pass: Core API creates attendance record, updates Redis/cache, optionally triggers notifications.
5. Response includes status, confidence, timestamp.

## 5. Security Considerations

- TLS everywhere; secrets in env/vault.
- Face embeddings and images stored encrypted at rest; access via signed URLs.
- Rate limiting and abuse detection on attendance and auth endpoints.
- Audit logging for sensitive actions (attendance, leave approval, user changes).

## 6. Scalability

- Stateless services behind load balancer.
- Redis for session and hot-path cache.
- DB connection pooling; read replicas for reporting.
- AI services scale independently; queue (e.g. Redis/RabbitMQ) for batch face jobs if needed.

## 7. Deployment Topology

- **Docker Compose** for local/dev; each service in its own container.
- **Production:** Same images deployable to Kubernetes/ECS; PostgreSQL and Redis managed or self-hosted.
- **Env-based config:** `application-{env}.yml` and `.env` for URLs and keys.
