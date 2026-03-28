-- Test data for integration tests
INSERT INTO roles (id, name, description, created_at) VALUES 
('550e8400-e29b-41d4-a716-446655440000', 'ADMIN', 'Administrador', NOW()),
('550e8400-e29b-41d4-a716-446655440001', 'LIBRARIAN', 'Bibliotecário', NOW());

-- Senha: admin123 (hash BCrypt válido)
INSERT INTO users (id, username, password_hash, email, active, email_verified, created_at, updated_at) VALUES 
('550e8400-e29b-41d4-a716-446655440100', 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@wisely.library', true, true, NOW(), NOW());

INSERT INTO user_roles (user_id, role_id) VALUES 
('550e8400-e29b-41d4-a716-446655440100', '550e8400-e29b-41d4-a716-446655440000');
