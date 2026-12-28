-- =============================================================
-- 无尽原野 数据库 v3 增量脚本
-- 对应设计：手账配图（去过 → 手账页可上传图片）
-- 已建库的环境执行一次即可；schema.sql 已同步包含该字段，
-- 全新部署无需执行本文件。
-- =============================================================

USE wujinyuanye;

ALTER TABLE `journal`
  ADD COLUMN `image_path` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '手账配图（uploads/ 下的相对路径）' AFTER `duration`;
