-- Test data for integration tests
-- H2 compatible SQL

-- Delete existing data to avoid conflicts
DELETE FROM user_roles WHERE user_id = '550e8400-e29b-41d4-a716-446655440100';
DELETE FROM users WHERE id = '550e8400-e29b-41d4-a716-446655440100';
DELETE FROM roles WHERE id IN ('550e8400-e29b-41d4-a716-446655440000', '550e8400-e29b-41d4-a716-446655440001');

-- Insert roles
INSERT INTO roles (id, name, description, created_at) VALUES 
('550e8400-e29b-41d4-a716-446655440000', 'ADMIN', 'Administrador', CURRENT_TIMESTAMP),
('550e8400-e29b-41d4-a716-446655440001', 'LIBRARIAN', 'Bibliotecário', CURRENT_TIMESTAMP);

-- Insert admin user (password: admin123)
INSERT INTO users (id, username, password_hash, email, active, email_verified, created_at, updated_at) VALUES 
('550e8400-e29b-41d4-a716-446655440100', 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@wisely.library', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Link user to role
INSERT INTO user_roles (user_id, role_id) VALUES 
('550e8400-e29b-41d4-a716-446655440100', '550e8400-e29b-41d4-a716-446655440000');
