SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS university_platform;
USE university_platform;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    avatar VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS news (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    author_id BIGINT,
    view_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    user_id BIGINT NOT NULL,
    news_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (news_id) REFERENCES news(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    news_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_favorite (user_id, news_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (news_id) REFERENCES news(id) ON DELETE CASCADE
);

-- Insert admin user (password: 123456)
-- Note: In a real application, passwords should be hashed. This is for demonstration.
INSERT INTO users (username, password, role) VALUES ('admin', '123456', 'ADMIN');
INSERT INTO users (username, password, role) VALUES ('user', '123456', 'USER');

-- Insert sample news
INSERT INTO news (title, content, author_id) VALUES ('欢迎来到高校信息发布平台', '这是第一条高校新闻。', 1);

-- Additional Seed Data (10 records)
INSERT INTO news (title, content, author_id, created_at, updated_at) VALUES 
('2024年春季学期开学通知', '各位同学：\n2024年春季学期将于3月1日正式开学，请大家做好返校准备。', 1, NOW(), NOW()),
('图书馆闭馆维护公告', '图书馆将于本周末进行系统维护，届时将无法借阅图书，请相互转告。', 1, NOW(), NOW()),
('关于举办第十届校园歌手大赛的通知', '第十届校园歌手大赛即将开始报名，欢迎各位同学踊跃参加，展示风采！', 1, NOW(), NOW()),
('计算机学院学术讲座预告', '特邀某知名教授于下周三在报告厅进行人工智能前沿技术讲座。', 1, NOW(), NOW()),
('食堂新菜品上线优惠活动', '一食堂二楼新推出多款特色菜品，本周内凭学生证享受8折优惠。', 1, NOW(), NOW()),
('校运会志愿者招募', '为了保障校运会的顺利进行，现面向全校招募志愿者200名，志愿服务时长可计入综测。', 1, NOW(), NOW()),
('关于加强校园电动车管理的通知', '为维护校园交通秩序，请各位同学规范停放电动车，严禁违规充电。', 1, NOW(), NOW()),
('暑期社会实践成果展示会', '我校将于下周一在活动中心举办暑期社会实践优秀成果展示，欢迎观摩。', 1, NOW(), NOW()),
('奖学金评定工作启动', '本年度奖学金评定工作已正式启动，请符合条件的同学按时提交申请材料。', 1, NOW(), NOW()),
('校园网网络升级通知', '网络中心将于今晚凌晨对校园网核心设备进行升级，期间网络可能会出现短暂中断。', 1, NOW(), NOW());
