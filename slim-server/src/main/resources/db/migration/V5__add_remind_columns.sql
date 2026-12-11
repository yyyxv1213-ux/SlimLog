-- V5 给 user_profile 加饮水提醒相关字段
-- remind_enabled：是否开启提醒；remind_interval_min：提醒间隔（分钟）
ALTER TABLE `user_profile`
  ADD COLUMN `remind_enabled` TINYINT NOT NULL DEFAULT 0 COMMENT '饮水提醒开关：0关 1开';
ALTER TABLE `user_profile`
  ADD COLUMN `remind_interval_min` INT NOT NULL DEFAULT 60 COMMENT '饮水提醒间隔（分钟）';
