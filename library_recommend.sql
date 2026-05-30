/*
Navicat MySQL Data Transfer
Source Host     : localhost:3306
Source Database : library_recommend
Target Host     : localhost:3306
Target Database : library_recommend
Date: 2026-05-16 18:27:00
*/

SET FOREIGN_KEY_CHECKS=0;
-- ----------------------------
-- Table structure for books
-- ----------------------------
DROP TABLE IF EXISTS `books`;
CREATE TABLE `books` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `isbn` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'ISBN号',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '书名',
  `author` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '作者',
  `publisher` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '出版社',
  `pub_year` year DEFAULT NULL COMMENT '出版年份',
  `price` decimal(8,2) DEFAULT NULL COMMENT '定价',
  `cover_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '封面图片URL',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '图书简介',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `isbn` (`isbn`),
  KEY `idx_isbn` (`isbn`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书信息表';

-- ----------------------------
-- Records of books
-- ----------------------------
INSERT INTO `books` VALUES ('1', '9787111213826', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '2007', '108.00', null, null, '2026-05-16 13:02:38');
INSERT INTO `books` VALUES ('2', '9787302423287', '深入理解计算机系统', 'Randal E.Bryant', '机械工业出版社', '2016', '139.00', null, null, '2026-05-16 13:02:38');
INSERT INTO `books` VALUES ('3', '9787115428028', 'Python编程：从入门到实践', 'Eric Matthes', '人民邮电出版社', '2016', '89.00', null, null, '2026-05-16 13:02:38');
INSERT INTO `books` VALUES ('4', '9787111213854', 'Recome', 'me', 'me', null, null, null, null, '2026-05-16 16:11:13');

-- ----------------------------
-- Table structure for recommendations
-- ----------------------------
DROP TABLE IF EXISTS `recommendations`;
CREATE TABLE `recommendations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '推荐人ID',
  `book_id` bigint NOT NULL COMMENT '图书ID',
  `reason` text COLLATE utf8mb4_unicode_ci COMMENT '推荐理由',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0=待审核 1=已采购 2=已拒绝',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `recommendations_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `recommendations_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推荐记录表（同一本书可多人推荐）';

-- ----------------------------
-- Records of recommendations
-- ----------------------------
INSERT INTO `recommendations` VALUES ('1', '2', '1', '这本书对Java学习非常有帮助，适合深入学习', '0', '2026-05-16 13:02:39');
INSERT INTO `recommendations` VALUES ('2', '3', '1', '经典教材，强烈推荐图书馆购入', '0', '2026-05-16 13:02:39');
INSERT INTO `recommendations` VALUES ('3', '2', '2', '计算机系必读书目，现有馆藏不足', '1', '2026-05-16 13:02:39');
INSERT INTO `recommendations` VALUES ('4', '3', '3', 'Python入门首选，建议多购几本', '0', '2026-05-16 13:02:39');
INSERT INTO `recommendations` VALUES ('5', '2', '4', '', '2', '2026-05-16 16:11:13');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（加密存储）',
  `role` tinyint NOT NULL DEFAULT '0' COMMENT '0=读者 1=管理员',
  `real_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '真实姓名',
  `student_id` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '学号/工号',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES ('1', 'admin', 'admin123', '1', '图书管理员', 'LIB001', '2026-05-16 13:02:38');
INSERT INTO `users` VALUES ('2', 'reader1', 'admin123', '0', '张三', '2021001', '2026-05-16 13:02:38');
INSERT INTO `users` VALUES ('3', 'reader2', 'admin123', '0', '李四', '2021002', '2026-05-16 13:02:38');
