-- Insert default roles
INSERT INTO roles (name, description, created_at, updated_at, version) VALUES
('ADMIN', 'Administrator with full access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('USER', 'Regular user with limited access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('MODERATOR', 'Moderator with content management access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Insert default permissions
INSERT INTO permissions (name, description, resource, action, created_at, updated_at, version) VALUES
-- User permissions
('USER_READ', 'Read user information', 'USER', 'READ', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('USER_CREATE', 'Create new users', 'USER', 'CREATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('USER_UPDATE', 'Update user information', 'USER', 'UPDATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('USER_DELETE', 'Delete users', 'USER', 'DELETE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

-- Role permissions
('ROLE_READ', 'Read role information', 'ROLE', 'READ', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('ROLE_CREATE', 'Create new roles', 'ROLE', 'CREATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('ROLE_UPDATE', 'Update role information', 'ROLE', 'UPDATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('ROLE_DELETE', 'Delete roles', 'ROLE', 'DELETE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

-- Permission permissions
('PERMISSION_READ', 'Read permission information', 'PERMISSION', 'READ', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('PERMISSION_CREATE', 'Create new permissions', 'PERMISSION', 'CREATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('PERMISSION_UPDATE', 'Update permission information', 'PERMISSION', 'UPDATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('PERMISSION_DELETE', 'Delete permissions', 'PERMISSION', 'DELETE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

-- Content permissions
('CONTENT_READ', 'Read content', 'CONTENT', 'READ', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('CONTENT_CREATE', 'Create content', 'CONTENT', 'CREATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('CONTENT_UPDATE', 'Update content', 'CONTENT', 'UPDATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('CONTENT_DELETE', 'Delete content', 'CONTENT', 'DELETE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('CONTENT_MODERATE', 'Moderate content', 'CONTENT', 'MODERATE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Assign permissions to roles
-- ADMIN role gets all permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id 
FROM roles r, permissions p 
WHERE r.name = 'ADMIN';

-- USER role gets basic read permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id 
FROM roles r, permissions p 
WHERE r.name = 'USER' 
AND p.name IN ('USER_READ', 'CONTENT_READ');

-- MODERATOR role gets content management permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id 
FROM roles r, permissions p 
WHERE r.name = 'MODERATOR' 
AND p.name IN ('USER_READ', 'CONTENT_READ', 'CONTENT_CREATE', 'CONTENT_UPDATE', 'CONTENT_DELETE', 'CONTENT_MODERATE');

-- Create default admin user (password: admin123)
INSERT INTO users (username, email, password, first_name, last_name, is_active, is_email_verified, created_at, updated_at, version)
VALUES ('admin', 'admin@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'ADMIN';
