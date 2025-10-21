-- 更新现有用户的密码为 123456
-- BCrypt哈希值: $2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG

USE library_management;

-- 更新admin用户密码
UPDATE users SET password = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG' WHERE username = 'admin';

-- 更新所有测试用户密码
UPDATE users SET password = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG' WHERE username IN ('user1', 'user2', 'user3');

-- 查看更新结果
SELECT id, username, email, role FROM users;
