-- HostelSphere – Sample test data (run after V1__initial_schema.sql)
-- Inserts roles (if not exists), one hostel, blocks/rooms/beds, and test users.

-- Ensure roles exist (id may differ; name is unique)
INSERT INTO roles (id, name)
SELECT gen_random_uuid(), n FROM (VALUES ('STUDENT'), ('WARDEN'), ('PARENT'), ('ADMIN')) AS t(n)
WHERE NOT EXISTS (SELECT 1 FROM roles r WHERE r.name = t.n);

-- Sample hostel (adjust geo for your location)
INSERT INTO hostels (id, name, address, geo_center_lat, geo_center_lng, geo_radius_meters, is_active)
VALUES (
  'a0000000-0000-0000-0000-000000000001',
  'Sample Hostel',
  '123 Campus Road',
  28.6139,
  77.2090,
  200,
  true
) ON CONFLICT DO NOTHING;

-- Block and rooms
INSERT INTO blocks (id, hostel_id, name)
VALUES ('b0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Block A');

INSERT INTO rooms (id, block_id, room_number, capacity)
VALUES
  ('r0000000-0000-0000-0000-000000000001', 'b0000000-0000-0000-0000-000000000001', '101', 2),
  ('r0000000-0000-0000-0000-000000000002', 'b0000000-0000-0000-0000-000000000001', '102', 2);

INSERT INTO beds (id, room_id, bed_number, is_occupied)
VALUES
  ('d0000000-0000-0000-0000-000000000001', 'r0000000-0000-0000-0000-000000000001', 1, false),
  ('d0000000-0000-0000-0000-000000000002', 'r0000000-0000-0000-0000-000000000001', 2, false);

-- Test users (password: password123 – use BCrypt hash in real seed)
-- Generate hash: BCrypt hash of "password123" (cost 12)
-- Example hash (replace with your generated one): $2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G2nNp7p.4QKz0O
-- For quick test you can use a known hash; in production always use strong unique passwords.

-- Admin user
INSERT INTO users (id, email, password_hash, full_name, phone, is_active)
VALUES (
  'u0000000-0000-0000-0000-000000000001',
  'admin@hostelsphere.test',
  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G2nNp7p.4QKz0O',
  'Admin User',
  NULL,
  true
) ON CONFLICT (email) DO NOTHING;

-- Link admin role (get role id by name)
INSERT INTO user_roles (user_id, role_id)
SELECT 'u0000000-0000-0000-0000-000000000001', id FROM roles WHERE name = 'ADMIN' LIMIT 1
ON CONFLICT DO NOTHING;

-- Student user
INSERT INTO users (id, email, password_hash, full_name, phone, is_active)
VALUES (
  'u0000000-0000-0000-0000-000000000002',
  'student@hostelsphere.test',
  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G2nNp7p.4QKz0O',
  'Test Student',
  NULL,
  true
) ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT 'u0000000-0000-0000-0000-000000000002', id FROM roles WHERE name = 'STUDENT' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO students (id, user_id, hostel_id, bed_id, roll_number)
VALUES (
  's0000000-0000-0000-0000-000000000001',
  'u0000000-0000-0000-0000-000000000002',
  'a0000000-0000-0000-0000-000000000001',
  'd0000000-0000-0000-0000-000000000001',
  'ROLL001'
) ON CONFLICT DO NOTHING;

-- Warden user
INSERT INTO users (id, email, password_hash, full_name, phone, is_active)
VALUES (
  'u0000000-0000-0000-0000-000000000003',
  'warden@hostelsphere.test',
  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.G2nNp7p.4QKz0O',
  'Test Warden',
  NULL,
  true
) ON CONFLICT (email) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT 'u0000000-0000-0000-0000-000000000003', id FROM roles WHERE name = 'WARDEN' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO wardens (id, user_id, hostel_id, designation)
VALUES (
  'w0000000-0000-0000-0000-000000000001',
  'u0000000-0000-0000-0000-000000000003',
  'a0000000-0000-0000-0000-000000000001',
  'Warden'
) ON CONFLICT DO NOTHING;

-- Note: The BCrypt hash above is a placeholder. Generate your own with:
-- e.g. in Java: new BCryptPasswordEncoder(12).encode("password123")
-- Or use a tool to generate and replace in this script.
