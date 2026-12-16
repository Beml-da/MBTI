INSERT INTO app_user (username, email, password_hash)
SELECT 'planet_test', 'planet@example.com', '$2a$12$MW4yzw4hxBMvgs27.QXvoOyA4NJE3h9k9GbHkXCyCIe4eanDWvnqO'
WHERE NOT EXISTS (
    SELECT 1 FROM app_user WHERE username = 'planet_test' OR email = 'planet@example.com'
);
