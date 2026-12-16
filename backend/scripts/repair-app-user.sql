-- MySQL 8.0.45 | 人格星球 | 修复已有的 mbti.app_user
-- 在同一连接中执行整个文件。全新数据库请先执行 src/main/resources/schema.sql。
-- 只补缺失的 user_role，不删除数据，不重置密码，不修改数据库账号和权限。
USE mbti;

SET @planet_role_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = 'mbti'
          AND TABLE_NAME = 'app_user'
          AND COLUMN_NAME = 'user_role'
    ),
    'SELECT ''user_role already exists'' AS result',
    'ALTER TABLE mbti.app_user ADD COLUMN user_role VARCHAR(12) NOT NULL DEFAULT ''USER'' CHECK (user_role IN (''USER'', ''EDITOR'', ''ADMIN''))'
);

PREPARE planet_add_role FROM @planet_role_sql;
EXECUTE planet_add_role;
DEALLOCATE PREPARE planet_add_role;

-- 验证登录查询依赖的五列。LIMIT 0 只检查字段，不显示用户数据。
SELECT id, username, email, password_hash, user_role
FROM mbti.app_user LIMIT 0;
SHOW COLUMNS FROM mbti.app_user;
