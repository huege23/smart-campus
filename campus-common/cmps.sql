CREATE DATABASE IF NOT EXISTS smart_campus DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE smart_campus;

-- -- 用户信息导入
-- CREATE TABLE user_info (
--     id INT AUTO_INCREMENT PRIMARY KEY,
--     student_id VARCHAR(20) UNIQUE NOT NULL,
--     name VARCHAR(50) NOT NULL,
--     registered BOOLEAN DEFAULT FALSE,
--     created_at DATETIME DEFAULT CURRENT_TIMESTAMP
-- );
--
-- -- 用户个人信息
-- CREATE TABLE user_account (
--     id INT AUTO_INCREMENT PRIMARY KEY,
--     student_id VARCHAR(20) NOT NULL,
--     email VARCHAR(100),
--     password VARCHAR(255) NOT NULL,
--     avatar VARCHAR(255),
--     role VARCHAR(20) DEFAULT '0', -- 0:user, 1:admin
--     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
--     FOREIGN KEY (student_id) REFERENCES user_info(student_id)
-- );


-- 用户表（个人信息）
CREATE TABLE user (
                      id INT AUTO_INCREMENT PRIMARY KEY,
                      user_code VARCHAR(20) UNIQUE NOT NULL,   -- 学号/工号
                      name VARCHAR(50) NOT NULL,               -- 姓名
                      email VARCHAR(100),                      -- 注册绑定
                      password VARCHAR(255) NOT NULL,          -- 密码
                      avatar VARCHAR(255),
                      role INT DEFAULT 0,                      -- 0学生 1管理员
                      registered BOOLEAN DEFAULT FALSE,        -- 是否注册，仅学生用
                      created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 系统消息通知
CREATE TABLE message (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         title VARCHAR(100),
                         content TEXT,
                         type VARCHAR(50),
                         receiver_id INT,
                         read_flag BOOLEAN DEFAULT FALSE,
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (receiver_id) REFERENCES user(id)
);

-- 后勤报修
CREATE TABLE repair_request (
                                id INT AUTO_INCREMENT PRIMARY KEY,
                                user_id INT,                               -- 报修人
                                type VARCHAR(50),
                                description TEXT,
                                image_path VARCHAR(255),
                                location VARCHAR(100),
                                status VARCHAR(20) DEFAULT '未处理',
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                handler_id INT,                            -- 维修处理人
                                handled_at DATETIME,                       -- 处理时间
                                FOREIGN KEY (user_id) REFERENCES user(id),
                                FOREIGN KEY (handler_id) REFERENCES repair_person(id)
);

-- 投诉与反馈
CREATE TABLE complaint (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           user_id INT,
                           type VARCHAR(50),
                           content TEXT,
                           evidence_path VARCHAR(255),
                           anonymous BOOLEAN DEFAULT FALSE,
                           result TEXT,
                           satisfaction INT,
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           processed_at DATETIME,
                           FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 交易信息表
CREATE TABLE trade_item (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            user_id INT,
                            title VARCHAR(100),
                            description TEXT,
                            price DECIMAL(10,2),
                            contact VARCHAR(100),
                            photo_path VARCHAR(255),
                            category_id INT,
                            status VARCHAR(20) DEFAULT '出售中',
                            is_active BOOLEAN DEFAULT TRUE,
                            admin_remark TEXT,
                            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (user_id) REFERENCES user(id),
                            FOREIGN KEY (category_id) REFERENCES trade_category(id)
);

-- 商品分类表
CREATE TABLE trade_category (
                                id INT AUTO_INCREMENT PRIMARY KEY,
                                name VARCHAR(50),
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 管理员操作日志表
CREATE TABLE admin_log (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           admin_id INT,
                           action VARCHAR(100),
                           target_type VARCHAR(50),
                           target_id VARCHAR(50),
                           ip_address VARCHAR(50),
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           FOREIGN KEY (admin_id) REFERENCES user(id)
);

-- 维修人员信息表
CREATE TABLE repair_person (
                               id INT AUTO_INCREMENT PRIMARY KEY,
                               name VARCHAR(50) NOT NULL,         -- 维修人员姓名
                               phone VARCHAR(20),                 -- 电话（可选）
                               department VARCHAR(100),           -- 所属部门（可选）
                               created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
