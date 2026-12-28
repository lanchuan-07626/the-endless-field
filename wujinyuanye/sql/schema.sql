-- =============================================================
-- 无尽原野 —— 基于 JSP/Servlet + JDBC + MySQL 的原野手账系统
-- 数据库脚本（MySQL 8 / utf8mb4）
-- 执行方式：mysql -uroot -p < schema.sql
-- =============================================================

DROP DATABASE IF EXISTS wujinyuanye;
CREATE DATABASE wujinyuanye DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE wujinyuanye;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
CREATE TABLE `user` (
  `id`         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   VARCHAR(50)  NOT NULL COMMENT '登录名',
  `password`   VARCHAR(100) NOT NULL COMMENT '密码',
  `nickname`   VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '昵称',
  `role`       VARCHAR(20)  NOT NULL DEFAULT 'user' COMMENT '角色：user / admin',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ----------------------------
-- 2. 站点表（房屋 / 柏树 / 草坪）
-- ----------------------------
CREATE TABLE `spot` (
  `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(50)  NOT NULL COMMENT '站点名称',
  `subtitle`    VARCHAR(80)  NOT NULL DEFAULT '' COMMENT '英文副标题',
  `description` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '站点描述',
  `tags`        VARCHAR(200) NOT NULL DEFAULT '' COMMENT '标签，逗号分隔',
  `sketch_path` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '彩铅素描图路径',
  `bg_path`     VARCHAR(255) NOT NULL DEFAULT '' COMMENT '实景背景图路径',
  `audio_path`  VARCHAR(255) NOT NULL DEFAULT '' COMMENT '环境音路径',
  `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '推进顺序，越小越靠前',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '原野站点表';

-- ----------------------------
-- 3. 原野手账表
-- ----------------------------
CREATE TABLE `journal` (
  `id`         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    INT UNSIGNED NOT NULL COMMENT '作者',
  `spot_id`    INT UNSIGNED NOT NULL COMMENT '所属站点',
  `title`      VARCHAR(100) NOT NULL COMMENT '手账标题',
  `content`    TEXT         NOT NULL COMMENT '手账正文',
  `mood`       VARCHAR(20)  NOT NULL DEFAULT '安静' COMMENT '心情',
  `duration`   INT          NOT NULL DEFAULT 0 COMMENT '停留时长（秒）',
  `image_path` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '手账配图（uploads/ 下的相对路径）',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_journal_user` (`user_id`),
  KEY `idx_journal_spot` (`spot_id`),
  CONSTRAINT `fk_journal_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_journal_spot` FOREIGN KEY (`spot_id`) REFERENCES `spot` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '原野手账表';

-- ----------------------------
-- 4. 足迹表
-- ----------------------------
CREATE TABLE `footprint` (
  `id`         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    INT UNSIGNED NOT NULL COMMENT '用户',
  `spot_id`    INT UNSIGNED NOT NULL COMMENT '站点',
  `visited_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '抵达时间',
  `duration`   INT          NOT NULL DEFAULT 0 COMMENT '停留时长（秒）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_footprint_user_spot` (`user_id`, `spot_id`),
  KEY `idx_footprint_spot` (`spot_id`),
  CONSTRAINT `fk_footprint_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_footprint_spot` FOREIGN KEY (`spot_id`) REFERENCES `spot` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '抵达足迹表';

-- ----------------------------
-- 5. 收藏表
-- ----------------------------
CREATE TABLE `favorite` (
  `id`         INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    INT UNSIGNED NOT NULL COMMENT '用户',
  `spot_id`    INT UNSIGNED NOT NULL COMMENT '站点',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_favorite_user_spot` (`user_id`, `spot_id`),
  KEY `idx_favorite_spot` (`spot_id`),
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_favorite_spot` FOREIGN KEY (`spot_id`) REFERENCES `spot` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '站点收藏表';

-- ----------------------------
-- 初始数据：管理员 + 演示用户
-- ----------------------------
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
  ('admin', '123456', '原野管理员', 'admin'),
  ('wanderer', '123456', '漫游者', 'user');

-- ----------------------------
-- 初始数据：《无尽原野》三个站点
-- ----------------------------
INSERT INTO `spot` (`name`, `subtitle`, `description`, `tags`, `sketch_path`, `bg_path`, `sort_order`) VALUES
  ('房屋', 'THE CABIN', '树影落在旧木门上，山坡深处的小屋安静地守着四季与晨雾。', '原野风光,建筑', 'images/sketch-house.png', 'images/meadow.jpg', 1),
  ('柏树', 'THE CYPRESS', '风穿过柏树林，枝叶轻轻作响，带来属于山野的细语。', '花草树木,林木', 'images/sketch-cypress.png', 'images/meadow.jpg', 2),
  ('草坪', 'THE MEADOW', '阳光落在草尖，靠近一些，就能看见每一株草都在向着光生长。', '原野风光,草地', 'images/sketch-grass.png', 'images/meadow.jpg', 3);

-- 三个站点共用一段原野环境音（声音景观功能）
UPDATE `spot` SET `audio_path` = 'audio/field-ambient.mp3';

-- ----------------------------
-- 应用专用数据库账号（localhost，仅授权本库的增删改查）
-- 生产环境请为该账号设置密码，并通过环境变量 WUJINYUANYE_DB_PASSWORD 提供
-- ----------------------------
CREATE USER IF NOT EXISTS 'wujinyuanye_app'@'localhost' IDENTIFIED BY '';
GRANT SELECT, INSERT, UPDATE, DELETE ON wujinyuanye.* TO 'wujinyuanye_app'@'localhost';
FLUSH PRIVILEGES;
