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

 Date: 21/07/2025 15:13:56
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
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (2, 'Test Title', 'Test Content', 1, 32, 6, 0, '2025-07-20 20:04:04');
INSERT INTO `message` VALUES (3, 'Test Title', 'Test Content', 1, 32, NULL, 0, '2025-07-20 20:04:21');
INSERT INTO `message` VALUES (4, '1', '1', 1, 32, 6, 0, '2025-07-20 20:21:59');
INSERT INTO `message` VALUES (5, '1', '1', 1, 32, 7, 0, '2025-07-20 20:21:59');
INSERT INTO `message` VALUES (6, '2', '2', 0, 32, NULL, 0, '2025-07-20 20:22:40');
INSERT INTO `message` VALUES (7, '登录通知', '欢迎登录', 1, 32, 6, 0, '2025-07-20 23:49:49');
INSERT INTO `message` VALUES (8, 'test', '测试1', 1, 32, 6, 0, '2025-07-21 00:07:50');
INSERT INTO `message` VALUES (9, 'test', '测试1', 1, 32, 7, 0, '2025-07-21 00:07:50');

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
INSERT INTO `user` VALUES (7, '20223450129', '马安', '智联2201班', '1759071940@qq.com', '123456', NULL, 0, 1, '2025-07-17 10:47:33', '2025-07-20 14:17:04');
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
INSERT INTO `user` VALUES (30, '20233040102', '陈韩', '汉语言2301班', '', 'placeholder', NULL, 0, 0, '2025-07-18 11:15:15', NULL);
INSERT INTO `user` VALUES (31, '20233040103', '宋为', '汉语言2301班', '', 'placeholder', NULL, 0, 0, '2025-07-18 11:15:15', NULL);
INSERT INTO `user` VALUES (32, 'A0001', 'admin', '信息部', 'admin@edu.edu', 'admin123', NULL, 1, 1, '2025-07-18 12:21:14', '2025-07-18 12:21:14');
INSERT INTO `user` VALUES (33, '20239840123', '于辰', '土木2301班', '', 'placeholder', NULL, 0, 0, '2025-07-19 16:40:04', NULL);
INSERT INTO `user` VALUES (34, '20203190203', '蒋西', '建筑2002班', '', 'placeholder', NULL, 0, 0, '2025-07-20 23:50:52', NULL);

SET FOREIGN_KEY_CHECKS = 1;
