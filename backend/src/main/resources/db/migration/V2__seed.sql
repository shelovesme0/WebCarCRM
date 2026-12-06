-- Seed data: the single dealership manager (managers are not self-registered).
--
-- DEVELOPMENT CREDENTIALS
--   email:    manager@webcarcrm.local
--   password: Manager123
--
-- The value below is a BCrypt hash of that password (cost 10).
-- In production, change the password right after the first deployment.
INSERT INTO users (first_name, last_name, email, phone, password_hash, role)
VALUES ('Олена', 'Менеджер', 'manager@webcarcrm.local', '+380441234567',
        '$2a$10$WeRkrU7gxbsyyppgmElAQubuidFw/RPoTt.v8/4jdaYh93EF2zyDW', 'MANAGER');
