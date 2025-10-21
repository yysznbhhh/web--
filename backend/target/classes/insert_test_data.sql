-- ============================================
-- 测试数据初始化脚本
-- 请在Navicat或MySQL Workbench中执行此脚本
-- 确保连接编码设置为 UTF-8
-- ============================================

USE library_management;

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- ============================================
-- 1. 插入用户数据（密码都是: 123456）
-- ============================================

INSERT INTO users (username, password, email, phone, role, enabled) VALUES
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'admin@library.com', '13800138000', 'ADMIN', TRUE),
('zhangsan', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'zhangsan@example.com', '13800138001', 'USER', TRUE),
('lisi', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'lisi@example.com', '13800138002', 'USER', TRUE),
('wangwu', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'wangwu@example.com', '13800138003', 'USER', TRUE),
('zhaoliu', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'zhaoliu@example.com', '13800138004', 'USER', TRUE),
('sunqi', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'sunqi@example.com', '13800138005', 'USER', TRUE);

-- ============================================
-- 2. 插入图书数据
-- ============================================

-- 文学类
INSERT INTO books (title, author, description, category, isbn, stock, total_stock) VALUES
('活着', '余华', '讲述了一个人和他命运之间的友情', '文学', '9787506365437', 3, 5),
('平凡的世界', '路遥', '展现了普通人在大时代历史进程中所走过的艰难曲折的道路', '文学', '9787530216781', 4, 5),
('围城', '钱钟书', '描写了抗战初期知识分子的群像', '文学', '9787020024759', 2, 5),
('百年孤独', '加西亚·马尔克斯', '魔幻现实主义文学的代表作', '文学', '9787544253994', 5, 5),
('红楼梦', '曹雪芹', '中国古典四大名著之首', '文学', '9787020002207', 3, 5),
('西游记', '吴承恩', '中国古典四大名著之一', '文学', '9787020008735', 4, 5),
('水浒传', '施耐庵', '中国古典四大名著之一', '文学', '9787020015016', 3, 5),
('三国演义', '罗贯中', '中国古典四大名著之一', '文学', '9787020015023', 4, 5);

-- 科技类
INSERT INTO books (title, author, description, category, isbn, stock, total_stock) VALUES
('三体', '刘慈欣', '地球文明向宇宙发出第一声啼鸣', '科技', '9787536692930', 2, 5),
('算法导论', 'Thomas H. Cormen', '计算机算法经典教材', '科技', '9787111407010', 5, 5),
('深入理解计算机系统', 'Randal E. Bryant', '从程序员的视角理解计算机系统', '科技', '9787111544937', 4, 5),
('代码大全', 'Steve McConnell', '软件构建实践指南', '科技', '9787121022982', 3, 5),
('设计模式', 'Erich Gamma', '可复用面向对象软件的基础', '科技', '9787111211266', 5, 5),
('人工智能', 'Stuart Russell', 'AI领域的经典教材', '科技', '9787115293534', 4, 5),
('机器学习', '周志华', '机器学习入门教材', '科技', '9787302423287', 6, 6),
('Python编程', 'Eric Matthes', 'Python入门经典', '科技', '9787115428028', 5, 5),
('Java核心技术', 'Cay S. Horstmann', 'Java开发必备', '科技', '9787111544938', 4, 5);

-- 历史类
INSERT INTO books (title, author, description, category, isbn, stock, total_stock) VALUES
('人类简史', '尤瓦尔·赫拉利', '从动物到上帝', '历史', '9787508647357', 3, 6),
('未来简史', '尤瓦尔·赫拉利', '从智人到智神', '历史', '9787508672069', 5, 5),
('明朝那些事儿', '当年明月', '明朝历史通俗读物', '历史', '9787505715646', 4, 5),
('万历十五年', '黄仁宇', '大历史观的经典之作', '历史', '9787101054491', 3, 5);

-- 艺术类
INSERT INTO books (title, author, description, category, isbn, stock, total_stock) VALUES
('艺术的故事', '贡布里希', '艺术史入门经典', '艺术', '9787549588800', 4, 5),
('美的历程', '李泽厚', '中国美学史经典著作', '艺术', '9787108009982', 3, 5);

-- ============================================
-- 3. 插入借阅记录
-- ============================================

-- 已归还的记录
INSERT INTO borrowings (user_id, book_id, borrow_date, return_date, status) VALUES
(2, 1, '2024-09-01', '2024-09-15', 'RETURNED'),
(2, 2, '2024-09-10', '2024-09-25', 'RETURNED'),
(3, 3, '2024-09-15', '2024-09-30', 'RETURNED'),
(3, 9, '2024-09-20', '2024-10-05', 'RETURNED'),
(4, 10, '2024-10-01', '2024-10-10', 'RETURNED'),
(5, 11, '2024-10-05', '2024-10-15', 'RETURNED');

-- 当前借出中的记录
INSERT INTO borrowings (user_id, book_id, borrow_date, return_date, status) VALUES
(2, 4, '2024-10-10', NULL, 'BORROWED'),
(3, 5, '2024-10-12', NULL, 'BORROWED'),
(4, 6, '2024-10-14', NULL, 'BORROWED'),
(5, 7, '2024-10-15', NULL, 'BORROWED'),
(6, 8, '2024-10-16', NULL, 'BORROWED');

-- 超期记录
INSERT INTO borrowings (user_id, book_id, borrow_date, return_date, status) VALUES
(2, 18, '2024-08-01', '2024-09-10', 'OVERDUE'),
(3, 19, '2024-08-15', '2024-10-01', 'OVERDUE');

-- 查看插入结果
SELECT '用户数据:' as '';
SELECT id, username, email, role FROM users;

SELECT '图书数据:' as '';
SELECT id, title, author, category, stock FROM books;

SELECT '借阅记录:' as '';
SELECT id, user_id, book_id, borrow_date, status FROM borrowings;
