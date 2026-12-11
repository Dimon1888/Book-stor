INSERT IGNORE INTO roles (id, name) VALUES (1, 'ROLE_USER');

INSERT IGNORE INTO users (id, email, password, first_name, last_name, is_deleted)
VALUES (1, 'test@example.com', '$2a$10$123456789012345678901u', 'Test', 'User', false);

INSERT INTO users_roles (user_id, role_id)
VALUES (1, (SELECT id FROM roles WHERE name = 'ROLE_USER'));
