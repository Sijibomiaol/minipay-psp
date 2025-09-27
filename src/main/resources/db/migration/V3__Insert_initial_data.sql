-- Insert default roles
INSERT INTO roles (name) VALUES ('ADMIN');
INSERT INTO roles (name) VALUES ('MAKER');
INSERT INTO roles (name) VALUES ('CHECKER');
INSERT INTO roles (name) VALUES ('MERCHANT_USER');

-- Insert default admin user (password: admin123)
INSERT INTO users (username, password_hash, email, status) 
VALUES ('admin', '$2a$10$dummy.hash.for.admin.user', 'admin@minipay.com', 'ACTIVE');

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'ADMIN';