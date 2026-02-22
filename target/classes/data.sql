-- Auth Module: seed default roles
-- This runs automatically on startup (spring.sql.init.mode=always)
-- Uses INSERT IGNORE so it's safe to run multiple times

INSERT IGNORE INTO auth_roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO auth_roles (id, name) VALUES (2, 'ROLE_USER');
