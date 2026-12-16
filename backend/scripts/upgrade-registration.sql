-- Run once on the existing local mbti database. New installs use schema.sql.
ALTER TABLE mbti.app_user ADD COLUMN user_role VARCHAR(12) NOT NULL DEFAULT 'USER'
    CHECK (user_role IN ('USER', 'EDITOR', 'ADMIN'));
GRANT INSERT (username, email, password_hash) ON mbti.app_user TO 'planet_app'@'127.0.0.1';
