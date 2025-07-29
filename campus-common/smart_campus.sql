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

 Date: 29/07/2025 17:54:39
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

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
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (19, '停水通知', '因管道施工，雨母校区将于今晚20:00开始停水，持续一小时左右。', 0, 32, 6, 0, '2025-07-29 17:06:04');
INSERT INTO `message` VALUES (20, '停水通知', '因管道施工，雨母校区将于今晚20:00开始停水，持续一小时左右。', 0, 32, 7, 0, '2025-07-29 17:06:04');
INSERT INTO `message` VALUES (21, '停水通知', '因管道施工，雨母校区将于今晚20:00开始停水，持续一小时左右。', 0, 32, 30, 0, '2025-07-29 17:06:04');
INSERT INTO `message` VALUES (22, '宿舍违规电器排查', '今晚校领导将随机抽查宿舍，排查违规电器。', 0, 32, 6, 0, '2025-07-29 17:06:54');
INSERT INTO `message` VALUES (23, '宿舍违规电器排查', '今晚校领导将随机抽查宿舍，排查违规电器。', 0, 32, 7, 0, '2025-07-29 17:06:54');
INSERT INTO `message` VALUES (24, '宿舍违规电器排查', '今晚校领导将随机抽查宿舍，排查违规电器。', 0, 32, 30, 0, '2025-07-29 17:06:54');
INSERT INTO `message` VALUES (25, '个人信息修改', '您好，由于您在本学期转专业，个人信息即将更新。', 1, 32, 30, 0, '2025-07-29 17:08:12');
INSERT INTO `message` VALUES (26, '注销账号通知', '由于您即将毕业，智慧校园系统即将注销您的账号，谢谢配合！', 1, 32, 6, 0, '2025-07-29 17:09:25');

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
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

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
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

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
INSERT INTO `repair_progress` VALUES (25, 9, 1, '您的报修已派工给维修人员：王建国（电话：13472629380），正在等待处理，请保持您的电话畅通。', '2025-07-27 21:52:18');
INSERT INTO `repair_progress` VALUES (27, 35, 0, '您的报修单已成功提交，将快马加鞭为您服务', '2025-07-29 17:31:18');
INSERT INTO `repair_progress` VALUES (29, 34, 1, '您的报修已派工给维修人员：李生（电话：18729873640），正在等待处理，请保持您的电话畅通。', '2025-07-29 17:51:18');
INSERT INTO `repair_progress` VALUES (30, 34, 2, '维修人员：[李生] 开始处理您的报修，请保持电话畅通。', '2025-07-29 17:51:21');
INSERT INTO `repair_progress` VALUES (31, 34, 3, '维修人员：[李生] 已完成您的报修，感谢您的耐心等待。', '2025-07-29 17:51:28');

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
) ENGINE = InnoDB AUTO_INCREMENT = 36 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '报修单表（含校区+详细地址）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_request
-- ----------------------------
INSERT INTO `repair_request` VALUES (6, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', NULL, 0, '2025-07-25 19:28:09', '2025-07-25 19:28:09');
INSERT INTO `repair_request` VALUES (7, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', NULL, 0, '2025-07-25 19:28:15', '2025-07-25 19:28:15');
INSERT INTO `repair_request` VALUES (8, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', NULL, 0, '2025-07-25 19:29:02', '2025-07-25 19:29:02');
INSERT INTO `repair_request` VALUES (9, 6, 7, '叶一', '15876539875', 1, '笃行园215', '风扇坏了', 1, 1, '2025-07-25 19:30:04', '2025-07-27 21:52:18');
INSERT INTO `repair_request` VALUES (10, 6, 7, '叶一', '15865729865', 1, '笃行园215', '风扇坏了', NULL, 0, '2025-07-25 19:32:52', '2025-07-25 19:32:52');
INSERT INTO `repair_request` VALUES (11, 6, 6, '方思', '13472657630', 1, '雨母楼1111', '左边第二个风扇坏了', NULL, 0, '2025-07-25 19:41:06', '2025-07-25 19:41:06');
INSERT INTO `repair_request` VALUES (12, 6, 4, '王五', '18273845930', 0, '三省园6栋', '屋顶漏水', NULL, 0, '2025-07-25 20:17:58', '2025-07-25 20:17:58');
INSERT INTO `repair_request` VALUES (13, 6, 7, '刘六六', '15432873409', 0, '求是园2栋123', '风扇炸了', NULL, 0, '2025-07-25 20:34:25', '2025-07-25 20:34:25');
INSERT INTO `repair_request` VALUES (14, 6, 10, '王王', '17629837540', 0, '操场', '秃噜皮了', NULL, 0, '2025-07-25 20:38:50', '2025-07-25 20:38:50');
INSERT INTO `repair_request` VALUES (15, 6, 4, '刘一', '13948374590', 1, '崇义楼107', '屋顶漏水', NULL, 0, '2025-07-25 20:43:04', '2025-07-25 20:43:04');
INSERT INTO `repair_request` VALUES (28, 6, 2, '亚黑', '18273654739', 0, '土木楼222', '桌子坏了', NULL, 0, '2025-07-25 22:22:51', '2025-07-25 22:22:51');
INSERT INTO `repair_request` VALUES (29, 7, 9, '马安', '15638726530', 1, '三省园三栋211', '厕所堵了', NULL, 0, '2025-07-26 09:05:23', '2025-07-26 09:05:23');
INSERT INTO `repair_request` VALUES (30, 7, 6, '陈思', '18374958493', 0, '化工楼101', '两台风扇坏了', 1, 3, '2025-07-26 09:09:26', '2025-07-27 21:05:20');
INSERT INTO `repair_request` VALUES (31, 7, 9, '王蕾', '18739827360', 1, '崇德楼一楼', '厕所堵了', NULL, 0, '2025-07-26 09:22:22', '2025-07-27 20:56:00');
INSERT INTO `repair_request` VALUES (32, 7, 3, '马安', '18709873920', 0, '求是园3栋457', '宿舍柜子烂了', NULL, 0, '2025-07-26 10:50:51', '2025-07-27 21:02:09');
INSERT INTO `repair_request` VALUES (33, 30, 2, '陈韩', '13764739820', 1, '雨母楼301', '后排空调坏了', NULL, 0, '2025-07-27 08:56:50', '2025-07-27 20:58:42');
INSERT INTO `repair_request` VALUES (34, 30, 8, '陈李', '19382983947', 0, '致远园2栋三楼', '三号饮水机坏了不出水', 6, 3, '2025-07-27 09:14:09', '2025-07-29 17:51:28');
INSERT INTO `repair_request` VALUES (35, 7, 7, '马逆', '18783648730', 0, '致远园230', '风扇掉下来了', NULL, 0, '2025-07-29 17:31:18', '2025-07-29 17:31:18');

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
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of repair_staff
-- ----------------------------
INSERT INTO `repair_staff` VALUES (1, '王建国', '13472629380', '1', '2025-07-25 15:15:17');
INSERT INTO `repair_staff` VALUES (2, '谢东', '19283904382', '2', '2025-07-25 15:15:35');
INSERT INTO `repair_staff` VALUES (3, '刘爱才', '14382947590', '1', '2025-07-25 15:16:07');
INSERT INTO `repair_staff` VALUES (4, '万一', '19384708320', '2', '2025-07-25 15:16:25');
INSERT INTO `repair_staff` VALUES (5, '方里', '19384750395', '1', '2025-07-25 15:16:42');
INSERT INTO `repair_staff` VALUES (6, '李生', '18729873640', '1', '2025-07-29 16:56:27');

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
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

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
  `created_at` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 56 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '校园二手交易商品分类表' ROW_FORMAT = DYNAMIC;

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
INSERT INTO `trade_category` VALUES (55, '学习用品', '期末复习资料', 1, 1, '2025-07-24 09:19:30');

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
) ENGINE = InnoDB AUTO_INCREMENT = 35 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (4, '20220404', '赵六', '网络工程2204班', '', 'placeholder', NULL, 0, 0, '2025-07-16 16:05:59', NULL);
INSERT INTO `user` VALUES (5, '20220505', '钱七', '软件工程2205班', '', 'placeholder', NULL, 0, 0, '2025-07-16 16:05:59', NULL);
INSERT INTO `user` VALUES (6, '20214390221', '叶二', '设艺2101班', '1759071940@qq.com', '1234567', NULL, 0, 1, '2025-07-16 20:58:18', '2025-07-18 11:48:26');
INSERT INTO `user` VALUES (7, '20223450129', '马安', '智联2201班', '1378472627@qq.com', '111111', '../../upload/ae248d21a8874f968ece483d487d65a4.jpg', 0, 1, '2025-07-17 10:47:33', '2025-07-20 14:17:04');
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
INSERT INTO `user` VALUES (18, '20248730123', '陈就', '管理2401班', '', 'placeholder', NULL, 0, 0, '2025-07-17 15:53:26', NULL);
INSERT INTO `user` VALUES (19, '20235940102', '秋可', '英语2301班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:08:14', NULL);
INSERT INTO `user` VALUES (20, '20223040201', '陈一', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (21, '20223040202', '刘亚', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (22, '20223040203', '杨苏里', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (23, '20223040204', '邓开而', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (24, '20223040205', '李将', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (25, '20223040206', '王苏可', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (26, '20223040207', '阚小思', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (27, '20223040208', '爱尔丁', '会计2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (28, '20223040209', '赵又', '物流2201班', '', 'placeholder', NULL, 0, 0, '2025-07-17 17:13:43', NULL);
INSERT INTO `user` VALUES (29, '20233040101', '邓爱玲', '汉语言2301班', '', 'placeholder', NULL, 0, 0, '2025-07-18 11:15:15', NULL);
INSERT INTO `user` VALUES (30, '20233040102', '陈韩', '汉语言2301班', '1759071940@qq.com', '111111', NULL, 0, 1, '2025-07-18 11:15:15', '2025-07-27 08:55:14');
INSERT INTO `user` VALUES (31, '20233040103', '宋为', '汉语言2301班', '', 'placeholder', NULL, 0, 0, '2025-07-18 11:15:15', NULL);
INSERT INTO `user` VALUES (32, 'A0001', 'admin', '信息部', 'admin@edu.edu', 'admin123', NULL, 1, 1, '2025-07-18 12:21:14', '2025-07-18 12:21:14');
INSERT INTO `user` VALUES (33, '20239840123', '于辰', '土木2301班', '', 'placeholder', NULL, 0, 0, '2025-07-19 16:40:04', NULL);
INSERT INTO `user` VALUES (34, '20203190203', '蒋西', '建筑2002班', '', 'placeholder', NULL, 0, 0, '2025-07-20 23:50:52', NULL);

SET FOREIGN_KEY_CHECKS = 1;
