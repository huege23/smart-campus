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

 Date: 24/07/2025 09:27:55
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
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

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
INSERT INTO `message` VALUES (10, '测试2', '你好', 1, 32, 6, 0, '2025-07-21 15:37:14');
INSERT INTO `message` VALUES (11, '停水通知', '今晚20:00开始停水3小时', 0, 32, NULL, 0, '2025-07-21 18:50:44');
INSERT INTO `message` VALUES (12, '测试', '向所有人发布公告', 0, 32, 6, 0, '2025-07-21 20:41:30');
INSERT INTO `message` VALUES (13, '测试', '向所有人发布公告', 0, 32, 7, 0, '2025-07-21 20:41:30');
INSERT INTO `message` VALUES (14, '测试', '向所有人发布公告', 0, 32, 32, 0, '2025-07-21 20:41:30');
INSERT INTO `message` VALUES (15, '测试', '对指定用户发布通知', 1, 32, 6, 0, '2025-07-21 20:42:21');
INSERT INTO `message` VALUES (16, '测试', '对指定用户发布通知', 1, 32, 7, 0, '2025-07-21 20:42:21');
INSERT INTO `message` VALUES (17, '测试2', '所有用户发布公告', 0, 32, 6, 0, '2025-07-21 20:45:22');
INSERT INTO `message` VALUES (18, '测试2', '所有用户发布公告', 0, 32, 7, 0, '2025-07-21 20:45:22');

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
INSERT INTO `trade_category` VALUES (55, '学习用品', '期末复习资料', 1, 0, '2025-07-24 11:01:36');

SET FOREIGN_KEY_CHECKS = 1;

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
