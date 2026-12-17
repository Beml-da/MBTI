CREATE TABLE IF NOT EXISTS user_personal_info (
    user_id BIGINT NOT NULL PRIMARY KEY,
    nickname VARCHAR(32) NOT NULL,
    avatar MEDIUMTEXT NOT NULL,
    gender VARCHAR(8) NOT NULL,
    birthday DATE,
    bio VARCHAR(240) NOT NULL,
    interests_json VARCHAR(512) NOT NULL,
    goals_json VARCHAR(256) NOT NULL,
    revision BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES app_user(id)
) DEFAULT CHARSET=utf8mb4;
