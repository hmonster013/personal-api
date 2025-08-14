-- Insert default roles
INSERT INTO roles (name, description) VALUES 
('ADMIN', 'Administrator with full access'),
('USER', 'Regular user with limited access'),
('MODERATOR', 'Moderator with content management access');

-- Insert default permissions
INSERT INTO permissions (name, description, resource, action) VALUES 
-- User permissions
('USER_READ', 'Read user information', 'USER', 'READ'),
('USER_CREATE', 'Create new users', 'USER', 'CREATE'),
('USER_UPDATE', 'Update user information', 'USER', 'UPDATE'),
('USER_DELETE', 'Delete users', 'USER', 'DELETE'),

-- Role permissions
('ROLE_READ', 'Read role information', 'ROLE', 'READ'),
('ROLE_CREATE', 'Create new roles', 'ROLE', 'CREATE'),
('ROLE_UPDATE', 'Update role information', 'ROLE', 'UPDATE'),
('ROLE_DELETE', 'Delete roles', 'ROLE', 'DELETE'),

-- Permission permissions
('PERMISSION_READ', 'Read permission information', 'PERMISSION', 'READ'),
('PERMISSION_CREATE', 'Create new permissions', 'PERMISSION', 'CREATE'),
('PERMISSION_UPDATE', 'Update permission information', 'PERMISSION', 'UPDATE'),
('PERMISSION_DELETE', 'Delete permissions', 'PERMISSION', 'DELETE'),

-- Content permissions
('CONTENT_READ', 'Read content', 'CONTENT', 'READ'),
('CONTENT_CREATE', 'Create content', 'CONTENT', 'CREATE'),
('CONTENT_UPDATE', 'Update content', 'CONTENT', 'UPDATE'),
('CONTENT_DELETE', 'Delete content', 'CONTENT', 'DELETE'),
('CONTENT_MODERATE', 'Moderate content', 'CONTENT', 'MODERATE');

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
INSERT INTO users (username, email, password, first_name, last_name, is_active, is_email_verified) 
VALUES ('admin', 'admin@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', true, true);

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'ADMIN';
