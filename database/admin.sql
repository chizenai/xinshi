USE xinshi;

INSERT IGNORE INTO users (username, password, email, role, is_active, bio, created_at) 
VALUES ('admin', '$2a$10$Eqo327Gk0VhR9K9Y0X9Z9eQw8e7r6t5y4u3i2o1p0a9s8d7f6g5h', 'admin@xinshi.com', 'ADMIN', TRUE, '系统管理员', NOW());

SELECT id, username, role FROM users WHERE username = 'admin';
