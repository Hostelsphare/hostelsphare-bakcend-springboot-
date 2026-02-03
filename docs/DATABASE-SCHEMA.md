# HostelSphere – Database Schema & ER Model

## Entity-Relationship Overview

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│   users     │───┬───│   roles     │       │  hostels    │
└──────┬──────┘   │   └─────────────┘       └──────┬──────┘
       │          │                                │
       │   user_roles                              │
       │          │                                │
       ├──────────┼────────────────────────────────┤
       │          │                                │
       ▼          ▼                                ▼
┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
│  students   │  │  wardens    │  │  parents    │  │   blocks    │
└──────┬──────┘  └─────────────┘  └──────┬──────┘  └──────┬──────┘
       │                                 │                │
       │                                 │                ▼
       │                                 │         ┌─────────────┐
       │                                 │         │   rooms     │
       │                                 │         └──────┬──────┘
       │                                 │                │
       │                                 │                ▼
       │                                 │         ┌─────────────┐
       │                                 │         │   beds      │
       │                                 │         └──────┬──────┘
       │                                 │                │
       ▼                                 ▼                │
┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│ attendance  │  │   leaves    │  │  complaints │  ◄──────┘
└─────────────┘  └─────────────┘  └─────────────┘
       │
       ▼
┌─────────────┐  ┌─────────────┐
│ face_data   │  │  geo_fence  │
└─────────────┘  └─────────────┘
```

## Tables (PostgreSQL)

### users
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK, default gen_random_uuid() |
| email | VARCHAR(255) | UNIQUE, NOT NULL |
| password_hash | VARCHAR(255) | NOT NULL |
| full_name | VARCHAR(255) | NOT NULL |
| phone | VARCHAR(50) | |
| is_active | BOOLEAN | DEFAULT true |
| created_at | TIMESTAMPTZ | DEFAULT now() |
| updated_at | TIMESTAMPTZ | DEFAULT now() |

### roles
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| name | VARCHAR(50) | UNIQUE, NOT NULL (STUDENT, WARDEN, PARENT, ADMIN) |

### user_roles
| Column | Type | Constraints |
|--------|------|-------------|
| user_id | UUID | PK, FK users(id) ON DELETE CASCADE |
| role_id | UUID | PK, FK roles(id) |

### hostels
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| name | VARCHAR(255) | NOT NULL |
| address | TEXT | |
| geo_center_lat | DECIMAL(10,8) | |
| geo_center_lng | DECIMAL(11,8) | |
| geo_radius_meters | INTEGER | DEFAULT 200 |
| is_active | BOOLEAN | DEFAULT true |
| created_at | TIMESTAMPTZ | DEFAULT now() |
| updated_at | TIMESTAMPTZ | DEFAULT now() |

### blocks
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| hostel_id | UUID | FK hostels(id), NOT NULL |
| name | VARCHAR(100) | NOT NULL |
| created_at | TIMESTAMPTZ | DEFAULT now() |

### rooms
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| block_id | UUID | FK blocks(id), NOT NULL |
| room_number | VARCHAR(20) | NOT NULL |
| capacity | INTEGER | DEFAULT 2 |
| created_at | TIMESTAMPTZ | DEFAULT now() |
| UNIQUE(block_id, room_number) | | |

### beds
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| room_id | UUID | FK rooms(id), NOT NULL |
| bed_number | INTEGER | NOT NULL |
| is_occupied | BOOLEAN | DEFAULT false |
| UNIQUE(room_id, bed_number) | | |

### students
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK users(id), UNIQUE, NOT NULL |
| hostel_id | UUID | FK hostels(id), NOT NULL |
| bed_id | UUID | FK beds(id), UNIQUE |
| roll_number | VARCHAR(50) | UNIQUE |
| parent_user_id | UUID | FK users(id) (for parent link) |
| created_at | TIMESTAMPTZ | DEFAULT now() |
| updated_at | TIMESTAMPTZ | DEFAULT now() |

### wardens
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK users(id), UNIQUE, NOT NULL |
| hostel_id | UUID | FK hostels(id), NOT NULL |
| designation | VARCHAR(100) | |
| created_at | TIMESTAMPTZ | DEFAULT now() |

### parents
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK users(id), UNIQUE, NOT NULL |
| created_at | TIMESTAMPTZ | DEFAULT now() |

### attendance
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| student_id | UUID | FK students(id), NOT NULL |
| hostel_id | UUID | FK hostels(id), NOT NULL |
| marked_at | TIMESTAMPTZ | NOT NULL |
| latitude | DECIMAL(10,8) | |
| longitude | DECIMAL(11,8) | |
| confidence_score | DECIMAL(5,4) | |
| device_info | JSONB | |
| anti_spoof_passed | BOOLEAN | DEFAULT false |
| geo_valid | BOOLEAN | DEFAULT false |
| created_at | TIMESTAMPTZ | DEFAULT now() |

### face_data
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK users(id), UNIQUE, NOT NULL |
| embedding_store_ref | VARCHAR(500) | e.g. path or key in object store |
| image_store_ref | VARCHAR(500) | |
| created_at | TIMESTAMPTZ | DEFAULT now() |
| updated_at | TIMESTAMPTZ | DEFAULT now() |

### leaves
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| student_id | UUID | FK students(id), NOT NULL |
| from_date | DATE | NOT NULL |
| to_date | DATE | NOT NULL |
| reason | TEXT | |
| status | VARCHAR(20) | PENDING, APPROVED, REJECTED |
| approved_by | UUID | FK users(id) |
| approved_at | TIMESTAMPTZ | |
| created_at | TIMESTAMPTZ | DEFAULT now() |
| updated_at | TIMESTAMPTZ | DEFAULT now() |

### complaints
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| student_id | UUID | FK students(id), NOT NULL |
| subject | VARCHAR(255) | NOT NULL |
| description | TEXT | NOT NULL |
| category | VARCHAR(50) | e.g. MAINTENANCE, CLEANLINESS |
| priority | VARCHAR(20) | LOW, MEDIUM, HIGH |
| status | VARCHAR(20) | OPEN, IN_PROGRESS, RESOLVED, CLOSED |
| assigned_to | UUID | FK users(id) (warden) |
| created_at | TIMESTAMPTZ | DEFAULT now() |
| updated_at | TIMESTAMPTZ | DEFAULT now() |
| resolved_at | TIMESTAMPTZ | |

### notifications
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK users(id), NOT NULL |
| title | VARCHAR(255) | NOT NULL |
| body | TEXT | |
| type | VARCHAR(50) | ATTENDANCE, LEAVE, COMPLAINT, BROADCAST |
| read_at | TIMESTAMPTZ | |
| created_at | TIMESTAMPTZ | DEFAULT now() |

### audit_log (optional)
| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK users(id) |
| action | VARCHAR(100) | NOT NULL |
| resource_type | VARCHAR(50) | |
| resource_id | UUID | |
| payload | JSONB | |
| ip_address | VARCHAR(45) | |
| created_at | TIMESTAMPTZ | DEFAULT now() |

## Indexes (for performance)

- users(email), users(is_active)
- attendance(student_id, marked_at), attendance(hostel_id, marked_at)
- leaves(student_id, status), leaves(from_date, to_date)
- complaints(student_id, status), complaints(assigned_to)
- notifications(user_id, read_at)

## Vector Store (Chatbot)

- Separate collection/index for hostel knowledge (rules, FAQs, leave/complaint procedures).
- Embeddings via same LLM or dedicated embedding model; metadata for filtering by hostel/role.
