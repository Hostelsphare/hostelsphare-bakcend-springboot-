-- HostelSphere initial schema (PostgreSQL, Supabase compatible)
-- Run with Flyway/Liquibase or psql

-- Roles (reference data)
CREATE TABLE IF NOT EXISTS roles (
    id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(50) NOT NULL UNIQUE
);
INSERT INTO roles (id, name) VALUES
    (gen_random_uuid(), 'STUDENT'),
    (gen_random_uuid(), 'WARDEN'),
    (gen_random_uuid(), 'PARENT'),
    (gen_random_uuid(), 'ADMIN')
ON CONFLICT (name) DO NOTHING;

-- Users
CREATE TABLE IF NOT EXISTS users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(255) NOT NULL,
    phone         VARCHAR(50),
    is_active     BOOLEAN DEFAULT true,
    created_at    TIMESTAMPTZ DEFAULT now(),
    updated_at    TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_is_active ON users(is_active);

-- User-Role mapping
CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

-- Hostels
CREATE TABLE IF NOT EXISTS hostels (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name              VARCHAR(255) NOT NULL,
    address           TEXT,
    geo_center_lat    DECIMAL(10, 8),
    geo_center_lng    DECIMAL(11, 8),
    geo_radius_meters INTEGER DEFAULT 200,
    is_active         BOOLEAN DEFAULT true,
    created_at        TIMESTAMPTZ DEFAULT now(),
    updated_at        TIMESTAMPTZ DEFAULT now()
);

-- Blocks
CREATE TABLE IF NOT EXISTS blocks (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hostel_id  UUID NOT NULL REFERENCES hostels(id) ON DELETE CASCADE,
    name       VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_blocks_hostel ON blocks(hostel_id);

-- Rooms
CREATE TABLE IF NOT EXISTS rooms (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    block_id    UUID NOT NULL REFERENCES blocks(id) ON DELETE CASCADE,
    room_number VARCHAR(20) NOT NULL,
    capacity    INTEGER DEFAULT 2,
    created_at  TIMESTAMPTZ DEFAULT now(),
    UNIQUE (block_id, room_number)
);
CREATE INDEX idx_rooms_block ON rooms(block_id);

-- Beds
CREATE TABLE IF NOT EXISTS beds (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    room_id      UUID NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
    bed_number   INTEGER NOT NULL,
    is_occupied  BOOLEAN DEFAULT false,
    created_at   TIMESTAMPTZ DEFAULT now(),
    UNIQUE (room_id, bed_number)
);
CREATE INDEX idx_beds_room ON beds(room_id);

-- Parents (user profile)
CREATE TABLE IF NOT EXISTS parents (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- Wardens
CREATE TABLE IF NOT EXISTS wardens (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    hostel_id    UUID NOT NULL REFERENCES hostels(id) ON DELETE CASCADE,
    designation  VARCHAR(100),
    created_at   TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_wardens_hostel ON wardens(hostel_id);

-- Students
CREATE TABLE IF NOT EXISTS students (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    hostel_id       UUID NOT NULL REFERENCES hostels(id) ON DELETE CASCADE,
    bed_id          UUID UNIQUE REFERENCES beds(id) ON DELETE SET NULL,
    roll_number     VARCHAR(50) UNIQUE,
    parent_user_id  UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_students_hostel ON students(hostel_id);
CREATE INDEX idx_students_user ON students(user_id);

-- Face data (reference to stored embeddings/images)
CREATE TABLE IF NOT EXISTS face_data (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    embedding_store_ref VARCHAR(500),
    image_store_ref     VARCHAR(500),
    created_at          TIMESTAMPTZ DEFAULT now(),
    updated_at          TIMESTAMPTZ DEFAULT now()
);

-- Attendance
CREATE TABLE IF NOT EXISTS attendance (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id         UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    hostel_id          UUID NOT NULL REFERENCES hostels(id) ON DELETE CASCADE,
    marked_at          TIMESTAMPTZ NOT NULL,
    latitude           DECIMAL(10, 8),
    longitude          DECIMAL(11, 8),
    confidence_score   DECIMAL(5, 4),
    device_info        JSONB,
    anti_spoof_passed  BOOLEAN DEFAULT false,
    geo_valid          BOOLEAN DEFAULT false,
    created_at         TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_attendance_student_marked ON attendance(student_id, marked_at);
CREATE INDEX idx_attendance_hostel_marked ON attendance(hostel_id, marked_at);

-- Leaves
CREATE TABLE IF NOT EXISTS leaves (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id   UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    from_date    DATE NOT NULL,
    to_date      DATE NOT NULL,
    reason       TEXT,
    status       VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    approved_by  UUID REFERENCES users(id),
    approved_at  TIMESTAMPTZ,
    created_at   TIMESTAMPTZ DEFAULT now(),
    updated_at   TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_leaves_student ON leaves(student_id);
CREATE INDEX idx_leaves_status ON leaves(status);

-- Complaints
CREATE TABLE IF NOT EXISTS complaints (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id   UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    subject      VARCHAR(255) NOT NULL,
    description  TEXT NOT NULL,
    category     VARCHAR(50),
    priority     VARCHAR(20) DEFAULT 'MEDIUM',
    status       VARCHAR(20) DEFAULT 'OPEN',
    assigned_to  UUID REFERENCES users(id),
    created_at   TIMESTAMPTZ DEFAULT now(),
    updated_at   TIMESTAMPTZ DEFAULT now(),
    resolved_at  TIMESTAMPTZ
);
CREATE INDEX idx_complaints_student ON complaints(student_id);
CREATE INDEX idx_complaints_assigned ON complaints(assigned_to);
CREATE INDEX idx_complaints_status ON complaints(status);

-- Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title      VARCHAR(255) NOT NULL,
    body       TEXT,
    type       VARCHAR(50),
    read_at    TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_notifications_user_read ON notifications(user_id, read_at);

-- Audit log (optional)
CREATE TABLE IF NOT EXISTS audit_log (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID REFERENCES users(id),
    action        VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50),
    resource_id   UUID,
    payload       JSONB,
    ip_address    VARCHAR(45),
    created_at    TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_audit_log_user_created ON audit_log(user_id, created_at);
