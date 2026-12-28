-- =============================================================
-- 无尽原野 数据库 v2 增量脚本
-- 对应设计：声音景观、停留时长、收藏
-- 已建库的环境执行一次即可；schema.sql 已同步包含这些结构，
-- 全新部署无需执行本文件。
-- =============================================================

USE wujinyuanye;

ALTER TABLE `spot`
  ADD COLUMN `audio_path` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '环境音路径' AFTER `bg_path`;

ALTER TABLE `journal`
  ADD COLUMN `duration` INT NOT NULL DEFAULT 0 COMMENT '停留时长（秒）';

ALTER TABLE `footprint`
  ADD COLUMN `duration` INT NOT NULL DEFAULT 0 COMMENT '停留时长（秒）';

CREATE TABLE IF NOT EXISTS `favorite` (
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

UPDATE `spot` SET `audio_path` = 'assets/audio/field-ambient.mp3' WHERE `audio_path` = '';
