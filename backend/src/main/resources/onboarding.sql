CREATE TABLE IF NOT EXISTS assessment_record (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_version VARCHAR(32) NOT NULL,
    rule_version VARCHAR(32) NOT NULL,
    status VARCHAR(12) NOT NULL CHECK (status IN ('DRAFT','PENDING','ACCEPTED','DECLINED')),
    score_ei INT, score_sn INT, score_tf INT, score_jp INT,
    suggested_type VARCHAR(4),
    final_type VARCHAR(4),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at DATETIME,
    decided_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES app_user(id)
);

CREATE TABLE IF NOT EXISTS assessment_answer (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    record_id BIGINT NOT NULL,
    question_no INT NOT NULL CHECK (question_no BETWEEN 1 AND 32),
    option_no INT NOT NULL CHECK (option_no BETWEEN 1 AND 5),
    UNIQUE (record_id, question_no),
    FOREIGN KEY (record_id) REFERENCES assessment_record(id)
);

CREATE TABLE IF NOT EXISTS user_profile (
    user_id BIGINT NOT NULL PRIMARY KEY,
    mbti_type VARCHAR(4),
    type_source VARCHAR(12) CHECK (type_source IN ('MANUAL','QUIZ','ADJUSTED')),
    active_record_id BIGINT,
    confirmed_at DATETIME,
    skipped BOOLEAN NOT NULL DEFAULT FALSE,
    revision BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES app_user(id),
    FOREIGN KEY (active_record_id) REFERENCES assessment_record(id)
);
