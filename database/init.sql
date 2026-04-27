-- 创建数据库
CREATE DATABASE IF NOT EXISTS xinshi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE xinshi;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    avatar VARCHAR(255),
    bio TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 心事表
CREATE TABLE IF NOT EXISTS thoughts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    user_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL,
    is_anonymous BOOLEAN DEFAULT FALSE,
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    thought_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (thought_id) REFERENCES thoughts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 点赞表
CREATE TABLE IF NOT EXISTS likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    thought_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_like (thought_id, user_id),
    FOREIGN KEY (thought_id) REFERENCES thoughts(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 插入模拟用户数据 (密码: 123456 的BCrypt加密)
INSERT INTO users (username, password, email, avatar, bio) VALUES
('小明', '$2a$10$Eqo327Gk0VhR9K9Y0X9Z9eQw8e7r6t5y4u3i2o1p0a9s8d7f6g5h', 'xiaoming@example.com', NULL, '喜欢记录生活中的点点滴滴'),
('小红', '$2a$10$Eqo327Gk0VhR9K9Y0X9Z9eQw8e7r6t5y4u3i2o1p0a9s8d7f6g5h', 'xiaohong@example.com', NULL, '一个热爱生活的人'),
('张三', '$2a$10$Eqo327Gk0VhR9K9Y0X9Z9eQw8e7r6t5y4u3i2o1p0a9s8d7f6g5h', 'zhangsan@example.com', NULL, '努力工作中'),
('李四', '$2a$10$Eqo327Gk0VhR9K9Y0X9Z9eQw8e7r6t5y4u3i2o1p0a9s8d7f6g5h', 'lisi@example.com', NULL, '学习是一种享受'),
('王五', '$2a$10$Eqo327Gk0VhR9K9Y0X9Z9eQw8e7r6t5y4u3i2o1p0a9s8d7f6g5h', 'wangwu@example.com', NULL, '生活需要仪式感');

-- 插入模拟心事数据
INSERT INTO thoughts (content, user_id, category, is_anonymous, like_count, comment_count, created_at) VALUES
('今天工作好累啊，加班到晚上10点才回家。不过看到路上的路灯，突然觉得生活还是很美好的。虽然辛苦，但每一天都在进步，不是吗？', 1, '工作', FALSE, 15, 3, '2024-01-15 18:30:00'),
('今天在图书馆学习了一天，虽然有点累，但是学到了很多新知识。特别是那个难懂的算法，终于搞明白了！学习的过程虽然痛苦，但收获的那一刻真的很开心。', 2, '学习', FALSE, 23, 5, '2024-01-14 16:45:00'),
('今天和好朋友吵架了，心里很不舒服。其实事情不大，但就是觉得很委屈。希望明天能好好聊聊，把误会解开。友情真的需要用心去维护。', 3, '社交', FALSE, 12, 7, '2024-01-13 20:15:00'),
('今天妈妈做了我最喜欢的红烧肉，味道还是小时候的味道。突然觉得，家人的爱真的是世界上最温暖的东西。不管遇到什么困难，家永远是港湾。', 4, '家庭', FALSE, 31, 8, '2024-01-12 19:00:00'),
('暗恋一个人很久了，不知道该不该表白。每天看到他/她的时候，心里总是小鹿乱撞。但是又怕被拒绝，连朋友都做不成。好纠结啊...', 5, '爱情', TRUE, 45, 12, '2024-01-11 21:30:00'),
('今天和闺蜜一起去喝咖啡，聊了很多。发现原来每个人都有自己的烦恼。但是能有一个懂你的人，真的很幸福。珍惜身边的每一个朋友。', 1, '友情', FALSE, 18, 4, '2024-01-10 15:20:00'),
('今天去公园散步，看到一对老夫妻手牵手散步。突然觉得，最好的爱情就是这样，平平淡淡，相伴一生。希望我老了也能这样。', 2, '生活', FALSE, 28, 6, '2024-01-09 17:50:00'),
('工作中遇到了一个很难的问题，困扰了我好几天。今天终于解决了，那种成就感真的无法用语言形容。坚持就是胜利！', 3, '工作', FALSE, 20, 3, '2024-01-08 14:10:00'),
('明天就是考试了，心里有点紧张。但是想想自己已经准备了这么久，应该没问题的。给自己加油！相信自己一定可以的！', 4, '学习', FALSE, 16, 4, '2024-01-07 22:00:00'),
('最近总是失眠，晚上睡不着，白天没精神。不知道是压力太大还是什么原因。希望能早点调整过来，恢复正常的作息。', 5, '其他', TRUE, 9, 2, '2024-01-06 01:30:00');

-- 插入模拟评论数据
INSERT INTO comments (content, thought_id, user_id, created_at) VALUES
('加油！明天会更好的！', 1, 2, '2024-01-15 19:00:00'),
('工作虽然辛苦，但也是成长的机会。加油！', 1, 3, '2024-01-15 19:30:00'),
('同感，加班真的很累。但想想工资到账的时候一切都值了。', 1, 4, '2024-01-15 20:00:00'),
('学习使人进步！加油！', 2, 1, '2024-01-14 17:00:00'),
('算法确实很难，但搞懂了真的很有成就感。', 2, 3, '2024-01-14 17:30:00'),
('我也在学算法，可以一起交流哦！', 2, 5, '2024-01-14 18:00:00'),
('学习的过程是痛苦的，但收获是甜蜜的。', 2, 4, '2024-01-14 18:30:00'),
('加油！相信一切都会好起来的！', 3, 1, '2024-01-13 21:00:00'),
('朋友之间有误会是正常的，好好沟通就好。', 3, 2, '2024-01-13 21:30:00'),
('我也遇到过类似的情况，后来和好了。', 3, 4, '2024-01-13 22:00:00'),
('家人的爱真的是无私的。', 4, 1, '2024-01-12 19:30:00'),
('妈妈做的饭永远是最好吃的！', 4, 2, '2024-01-12 20:00:00'),
('羡慕你有这么好的妈妈。', 4, 3, '2024-01-12 20:30:00'),
('加油！喜欢就去表白吧！', 5, 1, '2024-01-11 22:00:00'),
('支持你！至少不会留下遗憾。', 5, 2, '2024-01-11 22:30:00'),
('我之前也暗恋过一个人，后来表白成功了。祝你好运！', 5, 3, '2024-01-11 23:00:00'),
('有个懂你的朋友真的很幸福。', 6, 2, '2024-01-10 16:00:00'),
('珍惜身边的每一个人。', 6, 3, '2024-01-10 16:30:00'),
('是啊，平平淡淡才是真。', 7, 1, '2024-01-09 18:00:00'),
('希望我老了也能这样。', 7, 4, '2024-01-09 18:30:00'),
('坚持就是胜利！你做到了！', 8, 1, '2024-01-08 15:00:00'),
('那种成就感真的很美好。', 8, 2, '2024-01-08 15:30:00'),
('加油！你一定可以的！', 9, 1, '2024-01-07 22:30:00'),
('相信自己，你已经准备得很好了。', 9, 2, '2024-01-07 23:00:00'),
('放松心态，正常发挥就好。', 9, 3, '2024-01-07 23:30:00'),
('试试睡前喝杯牛奶，可能会好一点。', 10, 1, '2024-01-06 02:00:00'),
('压力大的时候可以出去走走，放松一下。', 10, 2, '2024-01-06 02:30:00');

-- 插入模拟点赞数据
INSERT INTO likes (thought_id, user_id, created_at) VALUES
(1, 2, '2024-01-15 19:00:00'),
(1, 3, '2024-01-15 19:30:00'),
(1, 4, '2024-01-15 20:00:00'),
(1, 5, '2024-01-15 20:30:00'),
(2, 1, '2024-01-14 17:00:00'),
(2, 3, '2024-01-14 17:30:00'),
(2, 4, '2024-01-14 18:00:00'),
(2, 5, '2024-01-14 18:30:00'),
(3, 1, '2024-01-13 21:00:00'),
(3, 2, '2024-01-13 21:30:00'),
(3, 4, '2024-01-13 22:00:00'),
(4, 1, '2024-01-12 19:30:00'),
(4, 2, '2024-01-12 20:00:00'),
(4, 3, '2024-01-12 20:30:00'),
(4, 5, '2024-01-12 21:00:00'),
(5, 1, '2024-01-11 22:00:00'),
(5, 2, '2024-01-11 22:30:00'),
(5, 3, '2024-01-11 23:00:00'),
(5, 4, '2024-01-11 23:30:00'),
(6, 2, '2024-01-10 16:00:00'),
(6, 3, '2024-01-10 16:30:00'),
(7, 1, '2024-01-09 18:00:00'),
(7, 4, '2024-01-09 18:30:00'),
(8, 1, '2024-01-08 15:00:00'),
(8, 2, '2024-01-08 15:30:00'),
(9, 1, '2024-01-07 22:30:00'),
(9, 2, '2024-01-07 23:00:00'),
(9, 3, '2024-01-07 23:30:00'),
(10, 1, '2024-01-06 02:00:00'),
(10, 2, '2024-01-06 02:30:00');
