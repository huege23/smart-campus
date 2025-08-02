/*
 Navicat Premium Data Transfer

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80024 (8.0.24)
 Source Host           : localhost:3306
 Source Schema         : smart_campus

 Target Server Type    : MySQL
 Target Server Version : 80024 (8.0.24)
 File Encoding         : 65001

 Date: 02/08/2025 11:50:18
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for comment_favorite
-- ----------------------------
DROP TABLE IF EXISTS `comment_favorite`;
CREATE TABLE `comment_favorite`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `goods_id` int NOT NULL COMMENT '关联的商品ID',
  `commenter_id` int NOT NULL COMMENT '评论者ID(关联user表)',
  `receiver_id` int NULL DEFAULT NULL COMMENT '被评论者ID(关联user表)',
  `is_favorite` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否收藏：0-未收藏，1-已收藏',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_goods`(`goods_id` ASC) USING BTREE,
  INDEX `idx_commenter`(`commenter_id` ASC) USING BTREE,
  INDEX `idx_receiver`(`receiver_id` ASC) USING BTREE,
  CONSTRAINT `fk_comment_commenter` FOREIGN KEY (`commenter_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_receiver` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论收藏表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of comment_favorite
-- ----------------------------
INSERT INTO `comment_favorite` VALUES (1, 2, 6, 7, 1, '2025-07-30 15:40:23', '2025-08-01 14:16:43');
INSERT INTO `comment_favorite` VALUES (2, 2, 7, 7, 1, '2025-07-30 16:15:42', '2025-07-31 15:41:39');
INSERT INTO `comment_favorite` VALUES (3, 3, 6, 6, 0, '2025-07-30 10:20:35', '2025-07-31 09:13:39');
INSERT INTO `comment_favorite` VALUES (4, 5, 6, 6, 1, '2025-07-29 14:05:18', '2025-07-31 09:08:13');
INSERT INTO `comment_favorite` VALUES (5, 2, 7, 6, 1, '2025-07-28 09:30:55', '2025-07-30 15:51:30');
INSERT INTO `comment_favorite` VALUES (6, 1, 6, 6, 0, '2025-07-30 19:21:57', '2025-07-31 09:51:56');
INSERT INTO `comment_favorite` VALUES (7, 25, 6, 6, 1, '2025-07-30 19:29:28', '2025-07-31 09:52:09');
INSERT INTO `comment_favorite` VALUES (8, 25, 7, 6, 1, '2025-07-30 19:31:58', '2025-07-31 09:52:16');
INSERT INTO `comment_favorite` VALUES (9, 5, 7, 6, 0, '2025-07-30 19:33:00', '2025-07-31 09:52:45');
INSERT INTO `comment_favorite` VALUES (10, 3, 7, 6, 1, '2025-07-30 19:33:10', '2025-07-31 11:40:42');
INSERT INTO `comment_favorite` VALUES (11, 35, 6, 6, 0, '2025-07-31 08:49:28', '2025-08-01 15:15:47');
INSERT INTO `comment_favorite` VALUES (12, 6, 6, 6, 1, '2025-07-31 09:33:09', '2025-07-31 09:53:20');
INSERT INTO `comment_favorite` VALUES (13, 7, 6, 7, 1, '2025-07-31 09:34:39', '2025-07-31 09:53:29');
INSERT INTO `comment_favorite` VALUES (14, 35, 7, 6, 1, '2025-07-31 09:48:28', '2025-07-31 09:53:42');
INSERT INTO `comment_favorite` VALUES (15, 4, 7, 7, 1, '2025-07-31 09:48:29', '2025-07-31 09:54:08');
INSERT INTO `comment_favorite` VALUES (18, 1, 7, 6, 1, '2025-07-31 16:21:59', '2025-07-31 16:21:59');
INSERT INTO `comment_favorite` VALUES (19, 21, 6, 6, 1, '2025-08-01 15:14:47', '2025-08-01 15:14:47');
INSERT INTO `comment_favorite` VALUES (20, 21, 30, 6, 1, '2025-08-01 15:53:18', '2025-08-01 15:53:18');
INSERT INTO `comment_favorite` VALUES (21, 36, 7, 30, 1, '2025-08-02 09:42:24', '2025-08-02 09:42:24');

-- ----------------------------
-- Table structure for goods
-- ----------------------------
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '闲置物品ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物品标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '物品描述',
  `price` decimal(10, 2) NOT NULL COMMENT '物品价格',
  `images` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物品图片(可存储多个图片URL，用逗号分隔)',
  `category_id` int NOT NULL COMMENT '商品分类ID(关联trade_category表)',
  `seller_id` int NOT NULL COMMENT '卖家ID(关联user表)',
  `status` tinyint NOT NULL DEFAULT 2 COMMENT '出售状态：0-已售出，1-出售中，2-待审核',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览数',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `audit_status` tinyint NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过，2-审核拒绝',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category`(`category_id` ASC) USING BTREE,
  INDEX `idx_seller`(`seller_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `fk_goods_category` FOREIGN KEY (`category_id`) REFERENCES `trade_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_goods_user` FOREIGN KEY (`seller_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '闲置物品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of goods
-- ----------------------------
INSERT INTO `goods` VALUES (1, '高等数学教材', '几乎全新的高等数学教材，第七版，有少量笔记', 25.00, '/images/math_book1.jpg,/images/math_book2.jpg', 1, 6, 1, 1, '2025-07-25 21:01:32', '2025-07-31 10:41:28', 1);
INSERT INTO `goods` VALUES (2, 'iPhone 12 二手手机', '九成新iPhone 12，128GB，电池健康度88%，具备 IP68 级防水防尘能力，日常的泼溅、淋雨等场景下能提供一定的保护。手机已完成重置，无 ID 锁，可正常激活使用，支持升级到最新的 iOS 系统，能持续获得苹果的系统更新支持', 2200.00, '/images/iphone12_front.jpg,/images/iphone12_back.jpg,/images/iphone12_more.jpg', 4, 7, 1, 1, '2025-07-25 21:01:32', '2025-07-31 15:41:39', 1);
INSERT INTO `goods` VALUES (3, '宿舍用台灯', 'LED护眼台灯，三档调光，毕业转让', 50.00, '/images/desk_lamp.jpg', 7, 6, 1, 0, '2025-07-25 21:01:32', '2025-08-02 09:42:24', 1);
INSERT INTO `goods` VALUES (4, '考研英语全套资料', '包含近10年真题及解析，附带词汇手册', 80.00, '/images/eng_kaoyan1.jpg,/images/eng_kaoyan2.jpg', 3, 7, 1, 1, '2025-07-25 21:01:32', '2025-07-31 09:48:29', 1);
INSERT INTO `goods` VALUES (5, '联想小新Pro13', 'i5十代/16GB/512GB，2.5K屏，使用一年', 3800.00, '/images/lenovo_pro13_1.jpg,/images/lenovo_pro13_2.jpg', 5, 6, 1, 1, '2025-07-25 21:01:32', '2025-07-31 09:06:39', 1);
INSERT INTO `goods` VALUES (6, '线性代数教材', '线性代数第七版，同济大学出版，无笔记', 30.00, '/images/linear_algebra.jpg', 1, 6, 1, 1, '2025-07-25 21:01:32', '2025-07-31 09:33:09', 1);
INSERT INTO `goods` VALUES (7, '数据结构与算法', '清华大学出版，有少量笔记，附带习题解答', 45.00, '/images/data_structure.jpg', 1, 7, 1, 1, '2025-07-25 21:01:32', '2025-07-31 09:34:39', 1);
INSERT INTO `goods` VALUES (21, '四大名著其二', '毕业出二手正版书籍', 21.00, '../../upload/896d7abe9551409ea969569f3cefa73a.jpg,../../upload/6c6a96662a5245669881d1dc465d25da.jpg', 1, 6, 1, 3, '2025-07-29 16:37:09', '2025-08-01 15:53:17', 1);
INSERT INTO `goods` VALUES (25, '计算机书籍', '二手书籍欢迎滴滴', 10.00, '../../upload/c477d9cb30a84ed285467baaa3fabc98.jpg,../../upload/774e9be93682401fb62f0bc4905368cd.jpg', 1, 6, 1, 2, '2025-07-29 20:54:59', '2025-07-31 09:48:28', 1);
INSERT INTO `goods` VALUES (35, '头像', '11111', 1.00, '../../upload/3ba573edc0074a00a5237746fc3f4d1d.jpg', 7, 6, 1, 0, '2025-07-30 18:57:02', '2025-08-01 15:15:47', 1);
INSERT INTO `goods` VALUES (36, '二手书籍生命3.0', '科幻书籍，99新。', 5.00, '../../upload/436d9121f9be47a880c19e14e0c8bd8a.jpg', 1, 30, 1, 1, '2025-08-01 16:03:53', '2025-08-02 09:42:24', 1);
INSERT INTO `goods` VALUES (37, '风扇', '风扇居家可用，8成新', 50.00, '../../upload/dd2d48a1a74c4734a55497fc5d1a4245.png', 7, 7, 2, 0, '2025-08-02 09:42:48', '2025-08-02 09:51:28', 2);

-- ----------------------------
-- Table structure for judge
-- ----------------------------
DROP TABLE IF EXISTS `judge`;
CREATE TABLE `judge`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `goods_id` int NOT NULL COMMENT '关联的商品ID',
  `judge_id` int NOT NULL COMMENT '评价者ID(关联user表)',
  `judge_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评价内容',
  `judge_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_judge_goods`(`goods_id` ASC) USING BTREE,
  INDEX `fk_judge_judge_id`(`judge_id` ASC) USING BTREE,
  CONSTRAINT `fk_judge_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_judge_judge_id` FOREIGN KEY (`judge_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品评价表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of judge
-- ----------------------------
INSERT INTO `judge` VALUES (1, 1, 7, '性价比不错，使用体验良好，给个好评~', '2025-07-31 10:25:11', '2025-07-31 10:25:11');
INSERT INTO `judge` VALUES (2, 1, 6, 'good！给个好评~', '2025-07-31 10:25:57', '2025-07-31 10:25:57');
INSERT INTO `judge` VALUES (3, 2, 7, 'wonderful!', '2025-07-31 11:46:11', '2025-07-31 11:46:11');
INSERT INTO `judge` VALUES (4, 2, 7, 'great!', '2025-07-31 11:46:42', '2025-07-31 19:48:41');
INSERT INTO `judge` VALUES (5, 2, 7, '点赞！', '2025-07-31 11:47:15', '2025-07-31 19:49:19');
INSERT INTO `judge` VALUES (6, 2, 7, 'wonderful', '2025-07-31 11:48:27', '2025-07-31 11:48:27');
INSERT INTO `judge` VALUES (7, 1, 7, '爱了爱了！', '2025-07-31 11:50:59', '2025-07-31 11:50:59');
INSERT INTO `judge` VALUES (11, 7, 7, '还不错！', '2025-07-31 11:55:35', '2025-07-31 11:55:35');
INSERT INTO `judge` VALUES (12, 7, 7, '好！', '2025-07-31 11:56:17', '2025-07-31 19:49:24');
INSERT INTO `judge` VALUES (13, 7, 7, '不错！', '2025-07-31 11:56:33', '2025-07-31 19:49:28');
INSERT INTO `judge` VALUES (14, 1, 7, '还可以！', '2025-07-31 11:58:43', '2025-07-31 19:49:35');
INSERT INTO `judge` VALUES (15, 3, 7, 'brilliant!', '2025-07-31 11:59:12', '2025-07-31 19:50:04');
INSERT INTO `judge` VALUES (16, 1, 7, '物美价廉！', '2025-07-31 14:05:30', '2025-07-31 19:50:24');
INSERT INTO `judge` VALUES (17, 1, 7, '推荐！', '2025-07-31 14:06:39', '2025-07-31 19:50:28');
INSERT INTO `judge` VALUES (18, 1, 7, '看起来可以！', '2025-07-31 14:07:13', '2025-07-31 19:50:36');
INSERT INTO `judge` VALUES (19, 2, 6, 'good!', '2025-07-31 16:28:57', '2025-07-31 16:28:57');
INSERT INTO `judge` VALUES (20, 2, 6, '哇！', '2025-08-01 14:16:38', '2025-08-01 14:16:38');
INSERT INTO `judge` VALUES (21, 36, 7, '我想要这本书！', '2025-08-02 09:41:24', '2025-08-02 09:41:24');
INSERT INTO `judge` VALUES (22, 21, 7, '几成新', '2025-08-02 09:41:45', '2025-08-02 09:41:45');

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `type` tinyint(1) NOT NULL,
  `sender_id` int NOT NULL,
  `receiver_id` int NULL DEFAULT NULL,
  `read_flag` tinyint(1) NULL DEFAULT 0,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `sender_id`(`sender_id` ASC) USING BTREE,
  INDEX `receiver_id`(`receiver_id` ASC) USING BTREE,
  CONSTRAINT `message_ibfk_1` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `message_ibfk_2` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (19, '停水通知', '因管道施工，雨母校区将于今晚20:00开始停水，持续一小时左右。', 0, 32, 6, 0, '2025-07-29 17:06:04');
INSERT INTO `message` VALUES (20, '停水通知', '因管道施工，雨母校区将于今晚20:00开始停水，持续一小时左右。', 0, 32, 7, 1, '2025-08-01 00:03:44');
INSERT INTO `message` VALUES (21, '停水通知', '因管道施工，雨母校区将于今晚20:00开始停水，持续一小时左右。', 0, 32, 30, 0, '2025-07-29 17:06:04');
INSERT INTO `message` VALUES (22, '宿舍违规电器排查', '今晚校领导将随机抽查宿舍，排查违规电器。', 0, 32, 6, 0, '2025-07-29 17:06:54');
INSERT INTO `message` VALUES (23, '宿舍违规电器排查', '今晚校领导将随机抽查宿舍，排查违规电器。', 0, 32, 7, 1, '2025-08-01 00:03:44');
INSERT INTO `message` VALUES (24, '宿舍违规电器排查', '今晚校领导将随机抽查宿舍，排查违规电器。', 0, 32, 30, 0, '2025-07-29 17:06:54');
INSERT INTO `message` VALUES (25, '个人信息修改', '您好，由于您在本学期转专业，个人信息即将更新。', 1, 32, 30, 0, '2025-07-29 17:08:12');
INSERT INTO `message` VALUES (26, '注销账号通知', '由于您即将毕业，智慧校园系统即将注销您的账号，谢谢配合！', 1, 32, 6, 0, '2025-07-29 17:09:25');
INSERT INTO `message` VALUES (27, '【报修结果】', '您的报修已完成，感谢反馈', 1, 32, 23, 0, '2025-07-31 11:06:22');
INSERT INTO `message` VALUES (28, '审核通过', '', 1, 32, 7, 1, '2025-08-01 00:04:09');
INSERT INTO `message` VALUES (29, '图书馆试营业', '图书馆将于明日（2025.8.02）8：00 - 20:00开放。', 0, 32, 6, 0, '2025-08-01 00:01:51');
INSERT INTO `message` VALUES (30, '图书馆试营业', '图书馆将于明日（2025.8.02）8：00 - 20:00开放。', 0, 32, 7, 1, '2025-08-01 00:02:56');
INSERT INTO `message` VALUES (31, '图书馆试营业', '图书馆将于明日（2025.8.02）8：00 - 20:00开放。', 0, 32, 23, 0, '2025-08-01 00:01:51');
INSERT INTO `message` VALUES (32, '图书馆试营业', '图书馆将于明日（2025.8.02）8：00 - 20:00开放。', 0, 32, 30, 0, '2025-08-01 00:01:51');
INSERT INTO `message` VALUES (40, '审核拒绝', '风扇不允许在学校售卖', 1, 32, 7, 0, '2025-08-02 09:51:28');

-- ----------------------------
-- Table structure for repair_image
-- ----------------------------
DROP TABLE IF EXISTS `repair_image`;
CREATE TABLE `repair_image`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `request_id` int NOT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `uploaded_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_request_img`(`request_id` ASC) USING BTREE,
  CONSTRAINT `fk_request_img` FOREIGN KEY (`request_id`) REFERENCES `repair_request` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_image
-- ----------------------------
INSERT INTO `repair_image` VALUES (8, 28, '../../upload/e9e38986fcb14aa180fae7ecde92db4e.jpg', '2025-07-25 22:22:51');
INSERT INTO `repair_image` VALUES (9, 29, '../../upload/a005e66240444dbd8065edd6141afc1f.png', '2025-07-26 09:05:23');
INSERT INTO `repair_image` VALUES (10, 30, '../../upload/2a8014de0c7e49369b4659f5dd7b8512.png', '2025-07-26 09:09:26');
INSERT INTO `repair_image` VALUES (11, 30, '../../upload/c3a575655a8d4dfc9abe7ae427f79b24.png', '2025-07-26 09:09:26');
INSERT INTO `repair_image` VALUES (12, 31, '../../upload/34d546b3cc954fc997944a807554ed59.png', '2025-07-26 09:22:22');
INSERT INTO `repair_image` VALUES (13, 32, '../../upload/3d5b41fe01d74680b8e971d20e97d988.png', '2025-07-26 10:50:51');
INSERT INTO `repair_image` VALUES (14, 33, '../../upload/25011422515d4180a3f2d4eb9dbc56f8.png', '2025-07-27 08:56:50');
INSERT INTO `repair_image` VALUES (15, 34, '../../upload/10f4ac7c58b445a3bd47a8b5325a6610.png', '2025-07-27 09:14:09');
INSERT INTO `repair_image` VALUES (16, 34, '../../upload/2d8daab0603147c793cbd467fabf75e5.png', '2025-07-27 09:14:09');
INSERT INTO `repair_image` VALUES (17, 35, '../../upload/4df3e9be348e4f06b18b6f8345e00b7f.png', '2025-07-29 17:31:18');
INSERT INTO `repair_image` VALUES (18, 36, '../../upload/b277ac0dc2a94551b09294e529349b10.png', '2025-07-31 11:00:31');
INSERT INTO `repair_image` VALUES (19, 36, '../../upload/0cb0aa1de79246d9acba9c1a7696f32b.png', '2025-07-31 11:00:31');
INSERT INTO `repair_image` VALUES (20, 37, '../../upload/0363bd3716b84b55a8d948f0977767ab.png', '2025-08-01 16:47:27');
INSERT INTO `repair_image` VALUES (21, 39, '../../upload/bca471bce14545429a77354abd649264.png', '2025-08-02 11:34:29');
INSERT INTO `repair_image` VALUES (22, 40, '../../upload/a39fb98548a9452eb3297225071d25d6.png', '2025-08-02 11:37:41');

-- ----------------------------
-- Table structure for repair_progress
-- ----------------------------
DROP TABLE IF EXISTS `repair_progress`;
CREATE TABLE `repair_progress`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `request_id` int NOT NULL,
  `status_id` tinyint NOT NULL,
  `message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_prog_req`(`request_id` ASC) USING BTREE,
  INDEX `fk_prog_status`(`status_id` ASC) USING BTREE,
  CONSTRAINT `fk_prog_req` FOREIGN KEY (`request_id`) REFERENCES `repair_request` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_prog_status` FOREIGN KEY (`status_id`) REFERENCES `repair_status` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 82 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_progress
-- ----------------------------
INSERT INTO `repair_progress` VALUES (1, 31, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-07-26 09:22:22');
INSERT INTO `repair_progress` VALUES (2, 32, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-07-26 10:50:51');
INSERT INTO `repair_progress` VALUES (3, 33, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-07-27 08:56:50');
INSERT INTO `repair_progress` VALUES (4, 34, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-07-27 09:14:09');
INSERT INTO `repair_progress` VALUES (19, 30, 1, '您的报修已派工给维修人员：王建国（电话：13472629380），正在等待处理，请保持您的电话畅通。', '2025-07-27 20:47:02');
INSERT INTO `repair_progress` VALUES (20, 30, 2, '维修人员：[未指派] 开始处理您的报修，请保持电话畅通。', '2025-07-27 20:47:14');
INSERT INTO `repair_progress` VALUES (24, 30, 3, '维修人员：[王建国] 已完成您的报修，感谢您的耐心等待。', '2025-07-27 21:05:20');
INSERT INTO `repair_progress` VALUES (27, 35, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-07-29 17:31:18');
INSERT INTO `repair_progress` VALUES (35, 34, 1, '您的报修已派工给维修人员：刘爱才（电话：14382947590），正在等待处理，请保持您的电话畅通。', '2025-07-30 14:25:39');
INSERT INTO `repair_progress` VALUES (36, 34, 2, '维修人员：[刘爱才] 开始处理您的报修，请保持电话畅通。', '2025-07-30 14:25:42');
INSERT INTO `repair_progress` VALUES (37, 34, 3, '维修人员：[刘爱才] 已完成您的报修，感谢您的耐心等待。', '2025-07-30 14:25:44');
INSERT INTO `repair_progress` VALUES (38, 33, 1, '您的报修已派工给维修人员：王建国（电话：13472629380），正在等待处理，请保持您的电话畅通。', '2025-07-30 14:25:56');
INSERT INTO `repair_progress` VALUES (39, 33, 2, '维修人员：[王建国] 开始处理您的报修，请保持电话畅通。', '2025-07-30 14:25:58');
INSERT INTO `repair_progress` VALUES (40, 33, 3, '维修人员：[王建国] 已完成您的报修，感谢您的耐心等待。', '2025-07-30 14:26:01');
INSERT INTO `repair_progress` VALUES (44, 31, 1, '您的报修已派工给维修人员：李生（电话：18729873640），正在等待处理，请保持您的电话畅通。', '2025-07-30 16:08:50');
INSERT INTO `repair_progress` VALUES (45, 31, 2, '维修人员：[李生] 开始处理您的报修，请保持电话畅通。', '2025-07-30 16:08:58');
INSERT INTO `repair_progress` VALUES (46, 31, 3, '维修人员：[李生] 已完成您的报修，感谢您的耐心等待。', '2025-07-30 16:09:02');
INSERT INTO `repair_progress` VALUES (47, 29, 1, '您的报修已派工给维修人员：李生（电话：18729873640），正在等待处理，请保持您的电话畅通。', '2025-07-30 16:28:43');
INSERT INTO `repair_progress` VALUES (48, 29, 2, '维修人员：[李生] 开始处理您的报修，请保持电话畅通。', '2025-07-30 16:28:48');
INSERT INTO `repair_progress` VALUES (49, 29, 3, '维修人员：[李生] 已完成您的报修，感谢您的耐心等待。', '2025-07-30 16:29:09');
INSERT INTO `repair_progress` VALUES (50, 28, 1, '您的报修已派工给维修人员：王建国（电话：13472629380），正在等待处理，请保持您的电话畅通。', '2025-07-30 16:29:22');
INSERT INTO `repair_progress` VALUES (51, 32, 1, '您的报修已派工给维修人员：王建国（电话：13472629380），正在等待处理，请保持您的电话畅通。', '2025-07-30 16:29:27');
INSERT INTO `repair_progress` VALUES (52, 32, 2, '维修人员：[王建国] 开始处理您的报修，请保持电话畅通。', '2025-07-30 16:29:31');
INSERT INTO `repair_progress` VALUES (53, 32, 3, '维修人员：[王建国] 已完成您的报修，感谢您的耐心等待。', '2025-07-30 16:29:33');
INSERT INTO `repair_progress` VALUES (54, 28, 2, '维修人员：[王建国] 开始处理您的报修，请保持电话畅通。', '2025-07-30 16:30:09');
INSERT INTO `repair_progress` VALUES (55, 28, 3, '维修人员：[王建国] 已完成您的报修，感谢您的耐心等待。', '2025-07-30 16:30:12');
INSERT INTO `repair_progress` VALUES (59, 35, 1, '您的报修已派工给维修人员：王建国（电话：13472629380），正在等待处理，请保持您的电话畅通。', '2025-07-31 09:23:05');
INSERT INTO `repair_progress` VALUES (60, 35, 2, '维修人员：[王建国] 开始处理您的报修，请保持电话畅通。', '2025-07-31 09:23:07');
INSERT INTO `repair_progress` VALUES (61, 35, 3, '维修人员：[王建国] 已完成您的报修，感谢您的耐心等待。', '2025-07-31 09:28:48');
INSERT INTO `repair_progress` VALUES (62, 9, 1, '您的报修已派工给维修人员：谢东（电话：19726397480），正在等待处理，请保持您的电话畅通。', '2025-07-31 10:40:35');
INSERT INTO `repair_progress` VALUES (63, 9, 2, '维修人员：[谢东] 开始处理您的报修，请保持电话畅通。', '2025-07-31 10:40:39');
INSERT INTO `repair_progress` VALUES (64, 9, 3, '维修人员：[谢东] 已完成您的报修，感谢您的耐心等待。', '2025-07-31 10:40:56');
INSERT INTO `repair_progress` VALUES (65, 7, 1, '您的报修已派工给维修人员：杨鑫（电话：17629837480），正在等待处理，请保持您的电话畅通。', '2025-07-31 10:44:11');
INSERT INTO `repair_progress` VALUES (66, 7, 2, '维修人员：[杨鑫] 开始处理您的报修，请保持电话畅通。', '2025-07-31 10:44:15');
INSERT INTO `repair_progress` VALUES (67, 7, 3, '维修人员：[杨鑫] 已完成您的报修，感谢您的耐心等待。', '2025-07-31 10:44:18');
INSERT INTO `repair_progress` VALUES (68, 6, 1, '您的报修已派工给维修人员：方里（电话：19384750395），正在等待处理，请保持您的电话畅通。', '2025-07-31 10:45:09');
INSERT INTO `repair_progress` VALUES (69, 6, 2, '维修人员：[方里] 开始处理您的报修，请保持电话畅通。', '2025-07-31 10:45:12');
INSERT INTO `repair_progress` VALUES (70, 6, 3, '维修人员：[方里] 已完成您的报修，感谢您的耐心等待。', '2025-07-31 10:45:16');
INSERT INTO `repair_progress` VALUES (71, 36, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-07-31 11:00:31');
INSERT INTO `repair_progress` VALUES (72, 36, 1, '您的报修已派工给维修人员：杨鑫（电话：17629837480），正在等待处理，请保持您的电话畅通。', '2025-07-31 11:02:21');
INSERT INTO `repair_progress` VALUES (73, 37, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-08-01 16:47:27');
INSERT INTO `repair_progress` VALUES (74, 37, 1, '您的报修已派工给维修人员：杨鑫（电话：17629837480），正在等待处理，请保持您的电话畅通。', '2025-08-01 19:46:24');
INSERT INTO `repair_progress` VALUES (75, 37, 2, '维修人员：[杨鑫] 开始处理您的报修，请保持电话畅通。', '2025-08-01 19:46:26');
INSERT INTO `repair_progress` VALUES (76, 37, 3, '维修人员：[杨鑫] 已完成您的报修，感谢您的耐心等待。', '2025-08-01 19:46:29');
INSERT INTO `repair_progress` VALUES (77, 38, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-08-02 09:44:55');
INSERT INTO `repair_progress` VALUES (78, 39, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-08-02 11:34:29');
INSERT INTO `repair_progress` VALUES (79, 40, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-08-02 11:37:41');
INSERT INTO `repair_progress` VALUES (80, 8, 1, '您的报修已派工给维修人员：刘爱才（电话：14382947590），正在等待处理，请保持您的电话畅通。', '2025-08-02 11:39:38');
INSERT INTO `repair_progress` VALUES (81, 8, 2, '维修人员：[刘爱才] 开始处理您的报修，请保持电话畅通。', '2025-08-02 11:40:32');

-- ----------------------------
-- Table structure for repair_request
-- ----------------------------
DROP TABLE IF EXISTS `repair_request`;
CREATE TABLE `repair_request`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `type_id` int NOT NULL,
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `campus` tinyint NOT NULL DEFAULT 0 COMMENT '校区：0=红湘校区，1=雨母校区',
  `location_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址，如：教学楼A座302',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `assigned_staff_id` int NULL DEFAULT NULL,
  `status_id` tinyint NOT NULL DEFAULT 0 COMMENT '当前状态（见 repair_status 表）',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_req_user`(`user_id` ASC) USING BTREE,
  INDEX `fk_req_type`(`type_id` ASC) USING BTREE,
  INDEX `fk_req_staff`(`assigned_staff_id` ASC) USING BTREE,
  INDEX `fk_req_status`(`status_id` ASC) USING BTREE,
  CONSTRAINT `fk_req_staff` FOREIGN KEY (`assigned_staff_id`) REFERENCES `repair_staff` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_req_status` FOREIGN KEY (`status_id`) REFERENCES `repair_status` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_req_type` FOREIGN KEY (`type_id`) REFERENCES `repair_type` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_req_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '报修单表（含校区+详细地址）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_request
-- ----------------------------
INSERT INTO `repair_request` VALUES (6, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', 5, 3, '2025-07-25 19:28:09', '2025-07-31 10:45:16');
INSERT INTO `repair_request` VALUES (7, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', 9, 3, '2025-07-25 19:28:15', '2025-07-31 10:44:18');
INSERT INTO `repair_request` VALUES (8, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', 3, 2, '2025-07-25 19:29:02', '2025-08-02 11:40:32');
INSERT INTO `repair_request` VALUES (9, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', 8, 3, '2025-07-25 19:30:04', '2025-07-31 10:40:56');
INSERT INTO `repair_request` VALUES (10, 6, 7, '叶一', '15865729865', 1, '笃行园215', '风扇坏了', NULL, 0, '2025-07-25 19:32:52', '2025-07-25 19:32:52');
INSERT INTO `repair_request` VALUES (11, 6, 6, '方思', '13472657630', 1, '雨母楼1111', '左边第二个风扇坏了', NULL, 0, '2025-07-25 19:41:06', '2025-07-25 19:41:06');
INSERT INTO `repair_request` VALUES (12, 6, 4, '王五', '18273845930', 0, '三省园6栋', '屋顶漏水', NULL, 0, '2025-07-25 20:17:58', '2025-07-25 20:17:58');
INSERT INTO `repair_request` VALUES (13, 6, 7, '刘六六', '15432873409', 0, '求是园2栋123', '风扇炸了', NULL, 0, '2025-07-25 20:34:25', '2025-07-25 20:34:25');
INSERT INTO `repair_request` VALUES (14, 6, 10, '王王', '17629837540', 0, '操场', '秃噜皮了', NULL, 0, '2025-07-25 20:38:50', '2025-07-25 20:38:50');
INSERT INTO `repair_request` VALUES (15, 6, 4, '刘一', '13948374590', 1, '崇义楼107', '屋顶漏水', NULL, 0, '2025-07-25 20:43:04', '2025-07-25 20:43:04');
INSERT INTO `repair_request` VALUES (28, 6, 2, '亚黑', '18273654739', 0, '土木楼222', '桌子坏了', 1, 3, '2025-07-25 22:22:51', '2025-07-30 16:30:12');
INSERT INTO `repair_request` VALUES (29, 7, 9, '马安', '15638726530', 1, '三省园三栋211', '厕所堵了', 6, 3, '2025-07-26 09:05:23', '2025-07-30 16:29:09');
INSERT INTO `repair_request` VALUES (30, 7, 6, '陈思', '18374958493', 0, '化工楼101', '两台风扇坏了', 1, 3, '2025-07-26 09:09:26', '2025-07-27 21:05:20');
INSERT INTO `repair_request` VALUES (31, 7, 9, '王蕾', '18739827360', 1, '崇德楼一楼', '厕所堵了', 6, 3, '2025-07-26 09:22:22', '2025-07-30 16:09:02');
INSERT INTO `repair_request` VALUES (32, 7, 3, '马安', '18709873920', 0, '求是园3栋457', '宿舍柜子烂了', 1, 3, '2025-07-26 10:50:51', '2025-07-30 16:29:33');
INSERT INTO `repair_request` VALUES (33, 30, 2, '陈韩', '13764739820', 1, '雨母楼301', '后排空调坏了', 1, 3, '2025-07-27 08:56:50', '2025-07-30 14:26:01');
INSERT INTO `repair_request` VALUES (34, 30, 8, '陈李', '19382983947', 0, '致远园2栋三楼', '三号饮水机坏了不出水', 3, 3, '2025-07-27 09:14:09', '2025-07-30 14:25:44');
INSERT INTO `repair_request` VALUES (35, 7, 7, '马逆', '18783648730', 0, '致远园230', '风扇掉下来了', 1, 3, '2025-07-29 17:31:18', '2025-07-31 09:28:48');
INSERT INTO `repair_request` VALUES (36, 23, 4, '邓开而', '19837462730', 1, '尚学园2栋333', '屋顶漏水了', 9, 1, '2025-07-31 11:00:31', '2025-07-31 11:02:21');
INSERT INTO `repair_request` VALUES (37, 7, 5, '马安', '18728374953', 0, '三省园五栋231', '洗衣机爆炸了', 9, 3, '2025-08-01 16:47:27', '2025-08-01 19:46:29');
INSERT INTO `repair_request` VALUES (38, 7, 8, '马安', '19283640592', 1, '笃行园2栋439', '热水器不出热水', NULL, 0, '2025-08-02 09:44:55', '2025-08-02 09:44:55');
INSERT INTO `repair_request` VALUES (39, 7, 2, '石分', '16527384610', 1, '崇业楼211', '教室多媒体坏了，关不掉', NULL, 0, '2025-08-02 11:34:29', '2025-08-02 11:34:29');
INSERT INTO `repair_request` VALUES (40, 33, 2, '于辰', '19328349203', 0, '核电楼111', '教室空调坏了', NULL, 0, '2025-08-02 11:37:41', '2025-08-02 11:37:41');

-- ----------------------------
-- Table structure for repair_staff
-- ----------------------------
DROP TABLE IF EXISTS `repair_staff`;
CREATE TABLE `repair_staff`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` enum('0','1','2') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_staff
-- ----------------------------
INSERT INTO `repair_staff` VALUES (1, '王建国', '13472629380', '1', '2025-07-25 15:15:17');
INSERT INTO `repair_staff` VALUES (2, '谢东', '19283904382', '2', '2025-07-25 15:15:35');
INSERT INTO `repair_staff` VALUES (3, '刘爱才', '14382947590', '1', '2025-07-25 15:16:07');
INSERT INTO `repair_staff` VALUES (4, '万一', '19384708281', '2', '2025-07-25 15:16:25');
INSERT INTO `repair_staff` VALUES (5, '方里', '19384750395', '1', '2025-07-25 15:16:42');
INSERT INTO `repair_staff` VALUES (6, '李生', '18729873640', '1', '2025-07-29 16:56:27');
INSERT INTO `repair_staff` VALUES (7, '王建平', '18726352763', '0', '2025-07-31 10:38:28');
INSERT INTO `repair_staff` VALUES (8, '谢东', '19726397480', '1', '2025-07-31 10:38:48');
INSERT INTO `repair_staff` VALUES (9, '杨鑫', '17629837480', '1', '2025-07-31 10:39:03');
INSERT INTO `repair_staff` VALUES (11, '方芳', '17384729380', '0', '2025-08-02 09:54:11');

-- ----------------------------
-- Table structure for repair_status
-- ----------------------------
DROP TABLE IF EXISTS `repair_status`;
CREATE TABLE `repair_status`  (
  `id` tinyint NOT NULL,
  `name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `remark` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '状态字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_status
-- ----------------------------
INSERT INTO `repair_status` VALUES (0, '待处理', '已提交，等待派单');
INSERT INTO `repair_status` VALUES (1, '已派工', '已派工，等待处理');
INSERT INTO `repair_status` VALUES (2, '处理中', '处理中，等待完成');
INSERT INTO `repair_status` VALUES (3, '已完成', '维修完成，已确认');

-- ----------------------------
-- Table structure for repair_type
-- ----------------------------
DROP TABLE IF EXISTS `repair_type`;
CREATE TABLE `repair_type`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_type
-- ----------------------------
INSERT INTO `repair_type` VALUES (1, '水电类', '教室、宿舍水闸、电器故障相关问题', '2025-07-25 15:17:32');
INSERT INTO `repair_type` VALUES (2, '教室维修', '教室公共设备或公共区域管理维修', '2025-07-25 15:18:05');
INSERT INTO `repair_type` VALUES (3, '家具门窗', '家具门窗问题', '2025-07-25 15:18:27');
INSERT INTO `repair_type` VALUES (4, '屋顶漏水', '房屋漏水处理', '2025-07-25 15:18:45');
INSERT INTO `repair_type` VALUES (5, '洗衣机维修', '洗衣机问题', '2025-07-25 15:18:59');
INSERT INTO `repair_type` VALUES (6, '教室风扇', '教室风扇故障、损坏或掉落', '2025-07-25 15:19:25');
INSERT INTO `repair_type` VALUES (7, '宿舍风扇', '宿舍风扇损坏、故障或需要更换', '2025-07-25 15:19:51');
INSERT INTO `repair_type` VALUES (8, '热水系统维修', '热水故障、不出热水', '2025-07-25 15:20:13');
INSERT INTO `repair_type` VALUES (9, '厕所堵塞', '厕所堵塞疏通', '2025-07-25 15:20:33');
INSERT INTO `repair_type` VALUES (10, '其他', '其他类型问题欢迎咨询', '2025-07-25 15:20:54');
INSERT INTO `repair_type` VALUES (11, '教室媒体', '教室媒体故障等问题', '2025-08-02 09:55:06');

-- ----------------------------
-- Table structure for trade_category
-- ----------------------------
DROP TABLE IF EXISTS `trade_category`;
CREATE TABLE `trade_category`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `pname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '大类名称',
  `cname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '子类名称',
  `item_count` int NOT NULL DEFAULT 0 COMMENT '商品数量',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 57 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '校园二手交易商品分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of trade_category
-- ----------------------------
INSERT INTO `trade_category` VALUES (1, '学习用品', '教材', 0, 1, '2025-07-23 19:00:32');
INSERT INTO `trade_category` VALUES (2, '学习用品', '文具', 0, 1, '2025-07-23 19:00:34');
INSERT INTO `trade_category` VALUES (3, '学习用品', '考研资料', 0, 1, '2025-07-23 19:00:36');
INSERT INTO `trade_category` VALUES (4, '数码电子', '手机', 0, 1, '2025-07-23 19:00:40');
INSERT INTO `trade_category` VALUES (5, '数码电子', '电脑', 0, 1, '2025-07-23 19:00:42');
INSERT INTO `trade_category` VALUES (6, '数码电子', '耳机', 0, 1, '2025-07-23 19:00:44');
INSERT INTO `trade_category` VALUES (7, '生活用品', '宿舍用品', 0, 1, '2025-07-23 19:00:46');
INSERT INTO `trade_category` VALUES (8, '生活用品', '清洁用品', 0, 1, '2025-07-23 19:00:48');
INSERT INTO `trade_category` VALUES (9, '生活用品', '收纳工具', 0, 1, '2025-07-23 19:08:42');
INSERT INTO `trade_category` VALUES (10, '服饰鞋包', '衣服', 0, 1, '2025-07-23 19:08:44');
INSERT INTO `trade_category` VALUES (11, '服饰鞋包', '鞋子', 0, 1, '2025-07-23 19:08:45');
INSERT INTO `trade_category` VALUES (12, '服饰鞋包', '包包', 0, 1, '2025-07-23 19:08:47');
INSERT INTO `trade_category` VALUES (13, '运动户外', '球类', 0, 1, '2025-07-23 19:08:49');
INSERT INTO `trade_category` VALUES (14, '运动户外', '健身器材', 0, 1, '2025-07-23 19:08:51');
INSERT INTO `trade_category` VALUES (15, '运动户外', '骑行装备', 0, 1, '2025-07-23 19:08:53');
INSERT INTO `trade_category` VALUES (16, '美妆护肤', '护肤品', 0, 1, '2025-07-23 19:08:55');
INSERT INTO `trade_category` VALUES (17, '美妆护肤', '化妆品', 0, 1, '2025-07-23 19:00:54');
INSERT INTO `trade_category` VALUES (18, '美妆护肤', '香水', 0, 1, '2025-07-23 19:00:56');
INSERT INTO `trade_category` VALUES (19, '其他类别', '杂物', 0, 1, '2025-07-23 19:00:59');
INSERT INTO `trade_category` VALUES (20, '其他类别', '礼品', 1, 1, '2025-07-23 19:01:01');
INSERT INTO `trade_category` VALUES (47, '实习/毕业专区', '正装套装', 0, 1, '2025-07-23 18:50:32');
INSERT INTO `trade_category` VALUES (48, '实习/毕业专区', '求职用品', 0, 1, '2025-07-23 18:52:10');
INSERT INTO `trade_category` VALUES (49, '实习/毕业专区', '办公用品', 0, 1, '2025-07-23 18:52:36');
INSERT INTO `trade_category` VALUES (50, '海外交流区', '外语学习资料', 0, 1, '2025-07-23 18:53:15');
INSERT INTO `trade_category` VALUES (51, '海外交流区', '旅行用品', 0, 1, '2025-07-23 18:53:40');
INSERT INTO `trade_category` VALUES (52, '兴趣交流区', '动漫周边', 0, 1, '2025-07-23 18:54:38');
INSERT INTO `trade_category` VALUES (54, '兴趣交流区', '收藏品', 1, 1, '2025-07-23 18:55:36');
INSERT INTO `trade_category` VALUES (55, '学习用品', '期末复习资料', 1, 0, '2025-07-24 11:01:36');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `class_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `role` int NULL DEFAULT 0,
  `registered` tinyint(1) NULL DEFAULT 0,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `register_time` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_code`(`user_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (4, '20220404', '赵六', '网络工程2204班', '', 'placeholder', NULL, 0, 0, '2025-07-16 16:05:59', NULL);
INSERT INTO `user` VALUES (5, '20220505', '钱七', '软件工程2205班', '', 'placeholder', NULL, 0, 0, '2025-07-16 16:05:59', NULL);
INSERT INTO `user` VALUES (6, '20214390221', '叶二', '设艺2101班', '1759071940@qq.com', '$2a$10$PDl/IaO5O8lF0jWfqaO6s.A6Hc6xGD0IHA2kirmS/Se5j.vfZ1D8e', NULL, 0, 1, '2025-07-16 20:58:18', '2025-07-18 11:48:26');
INSERT INTO `user` VALUES (7, '20223450129', '马安', '智联2201班', '1759071940@qq.com', '$2a$10$lbgqf7y5t5IQy1bQd1PUZei/ZeG..NT3.rGtrN/RPdQF3V8t.GrCu', '../../upload/2611664dc3794c5da648b0de18e1b846.jpg', 0, 1, '2025-07-17 10:47:33', '2025-07-20 14:17:04');
INSERT INTO `user` VALUES (8, '20223920403', '何秋', '会计2204班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:15:14', NULL);
INSERT INTO `user` VALUES (9, '20223040101', '司李', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:41', NULL);
INSERT INTO `user` VALUES (10, '20223040102', '艾文', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:41', NULL);
INSERT INTO `user` VALUES (11, '20223040103', '陈发七', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:42', NULL);
INSERT INTO `user` VALUES (12, '20223040104', '克比克', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:42', NULL);
INSERT INTO `user` VALUES (13, '20223040105', '屈而今', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:42', NULL);
INSERT INTO `user` VALUES (14, '20223040106', '任加为', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:42', NULL);
INSERT INTO `user` VALUES (15, '20223040107', '蓝方可', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:42', NULL);
INSERT INTO `user` VALUES (16, '20223040108', '吴月', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:42', NULL);
INSERT INTO `user` VALUES (17, '20223040109', '刘为', '物流2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:28:42', NULL);
INSERT INTO `user` VALUES (18, '20248730123', '陈就', '管理2401班', '1759071940@qq.com', '$2a$10$/Y1J.z41In2K5c5z1qtQte5RNeOPujIFAsBn4dD/GwLRxyODpTNrW', NULL, 0, 1, '2025-07-17 15:53:26', '2025-08-01 20:21:12');
INSERT INTO `user` VALUES (19, '20235940102', '秋可', '英语2301班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:08:14', NULL);
INSERT INTO `user` VALUES (20, '20223040201', '陈一', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (21, '20223040202', '刘亚', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (22, '20223040203', '杨苏里', '会计2201班', '1759071940@qq.com', '111111', NULL, 0, 1, '2025-07-17 17:13:43', '2025-08-01 20:35:06');
INSERT INTO `user` VALUES (23, '20223040204', '邓开而', '会计2201班', '1378472627@qq.com', '111111', NULL, 0, 1, '2025-07-17 17:13:43', '2025-07-30 22:42:50');
INSERT INTO `user` VALUES (24, '20223040205', '李将', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (25, '20223040206', '王苏可', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (26, '20223040207', '阚小思', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (27, '20223040208', '爱尔丁', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (28, '20223040209', '赵又', '物流2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (29, '20233040101', '邓爱玲', '汉语言2301班', '', 'placeholder', NULL, 0, 0, '2025-07-18 11:15:15', NULL);
INSERT INTO `user` VALUES (30, '20233040102', '陈韩', '汉语言2301班', '1759071940@qq.com', '111111', NULL, 0, 1, '2025-07-18 11:15:15', '2025-07-27 08:55:14');
INSERT INTO `user` VALUES (31, '20233040103', '宋为', '汉语言2301班', '', 'placeholder', NULL, 0, 0, '2025-07-18 11:15:15', NULL);
INSERT INTO `user` VALUES (32, 'A0001', 'admin', '信息部', 'admin@edu.edu', 'admin123', NULL, 1, 1, '2025-07-18 12:21:14', '2025-07-18 12:21:14');
INSERT INTO `user` VALUES (33, '20239840123', '于辰', '土木2301班', '1759071940@qq.com', '$2a$10$CfgXTDFz9HK.wlOcVO024Okl6dXjiFmOMPfoALIWma540oglkgbby', '../../upload/0ab0da56b5b04f09be63f9b8e280574b.jpg', 0, 1, '2025-07-19 16:40:04', '2025-08-01 20:43:12');
INSERT INTO `user` VALUES (34, '20203190203', '蒋西', '建筑2002班', '', 'placeholder', NULL, 0, 0, '2025-07-20 23:50:52', NULL);

-- ----------------------------
-- Table structure for user_follow
-- ----------------------------
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `follower_user_id` int NOT NULL COMMENT '关注人ID（主动关注的用户，关联user表）',
  `followed_user_id` int NOT NULL COMMENT '被关注人ID（被关注的用户，关联user表）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（如取消关注时更新）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_follow_relation`(`follower_user_id` ASC, `followed_user_id` ASC) USING BTREE,
  INDEX `idx_followed`(`followed_user_id` ASC) USING BTREE,
  CONSTRAINT `fk_followed_user` FOREIGN KEY (`followed_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_follower_user` FOREIGN KEY (`follower_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户关注表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_follow
-- ----------------------------
INSERT INTO `user_follow` VALUES (1, 6, 7, '2025-08-01 14:58:54', '2025-08-01 14:58:54');
INSERT INTO `user_follow` VALUES (12, 7, 6, '2025-08-01 15:44:25', '2025-08-01 15:44:25');
INSERT INTO `user_follow` VALUES (13, 30, 6, '2025-08-01 15:53:00', '2025-08-01 15:53:00');
INSERT INTO `user_follow` VALUES (14, 6, 30, '2025-08-01 15:53:04', '2025-08-01 21:16:01');

-- ----------------------------
-- Table structure for user_sign_redis
-- ----------------------------
DROP TABLE IF EXISTS `user_sign_redis`;
CREATE TABLE `user_sign_redis`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID（关联user表）',
  `sign_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Redis中的Bitmap键（格式：user:sign:{user_id}:{year_month}）',
  `sign_bitmap` bigint UNSIGNED NOT NULL DEFAULT 0 COMMENT '签到位图（与Redis中对应键的Bitmap值一致，64位足够存储31天）',
  `year_month` char(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '年月（格式：YYYYMM，如202410，用于快速定位月份）',
  `total_days` int NOT NULL DEFAULT 0 COMMENT '当月累计签到天数（冗余字段，加速统计）',
  `max_continuous_days` int NOT NULL DEFAULT 0 COMMENT '当月最大连续签到天数（冗余字段）',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间（与Redis同步时间）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_month`(`user_id` ASC, `year_month` ASC) USING BTREE COMMENT '唯一索引：用户+年月，确保每月只存一条记录',
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE COMMENT '用户ID索引，用于查询用户历史签到'
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户签到表（与Redis Bitmap同步）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_sign_redis
-- ----------------------------
INSERT INTO `user_sign_redis` VALUES (9, 6, 'user:sign:6:202507', 1073741824, '202507', 1, 1, '2025-07-31 16:46:31');
INSERT INTO `user_sign_redis` VALUES (10, 6, 'user:sign:6:202508', 3, '202508', 2, 2, '2025-08-02 09:18:53');
INSERT INTO `user_sign_redis` VALUES (11, 7, 'user:sign:7:202508', 3, '202508', 2, 2, '2025-08-02 09:40:43');
INSERT INTO `user_sign_redis` VALUES (12, 30, 'user:sign:30:202508', 1, '202508', 1, 1, '2025-08-01 15:53:59');

SET FOREIGN_KEY_CHECKS = 1;
