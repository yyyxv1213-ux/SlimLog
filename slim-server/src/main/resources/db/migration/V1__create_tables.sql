-- ============================================================
-- V1 初始化数据库结构
-- 轻记体重健康管理系统
-- 说明：兼容 MySQL 5.7/8.x 与 H2（测试库 MODE=MySQL）
--       营养值单位：热量 kcal、宏量营养素 g、钠 mg（均为每 100g 可食部）
-- ============================================================

-- ----------------------------
-- 1. 用户表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(64)  NOT NULL COMMENT '登录用户名',
  `password`    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
  `email`       VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `nickname`    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
  `status`      INT          NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `version`     INT          NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除：0正常 1已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  UNIQUE KEY `uk_sys_user_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 角色表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `sys_role` (
  `id`   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code` VARCHAR(64) NOT NULL COMMENT '角色编码：ADMIN/USER',
  `name` VARCHAR(64) NOT NULL COMMENT '角色名称',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 3. 权限点表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `sys_permission` (
  `id`   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code` VARCHAR(128) NOT NULL COMMENT '权限编码',
  `name` VARCHAR(64)  NOT NULL COMMENT '权限名称',
  `type` VARCHAR(16)  NOT NULL DEFAULT 'api' COMMENT '类型：menu/api',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_permission_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限点表';

-- ----------------------------
-- 4. 用户-角色关联
-- ----------------------------
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ----------------------------
-- 5. 角色-权限关联
-- ----------------------------
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
  `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id`       BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ----------------------------
-- 6. 用户基础信息（与用户一对一）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user_profile` (
  `user_id`          BIGINT       NOT NULL COMMENT '用户ID',
  `gender`           VARCHAR(8)   DEFAULT NULL COMMENT '性别：male/female',
  `birthday`         DATE         DEFAULT NULL COMMENT '生日',
  `height_cm`        DECIMAL(5,1) DEFAULT NULL COMMENT '身高 cm',
  `activity_level`   VARCHAR(16)  DEFAULT NULL COMMENT '活动水平：sedentary/light/moderate/active/extra',
  `goal_type`        VARCHAR(16)  DEFAULT NULL COMMENT '目标类型：lose减脂/gain增肌/maintain维持',
  `target_weight`    DECIMAL(5,1) DEFAULT NULL COMMENT '目标体重 kg',
  `target_deadline`  DATE         DEFAULT NULL COMMENT '目标达成日期',
  `water_goal_ml`    INT          NOT NULL DEFAULT 1800 COMMENT '每日饮水目标 ml',
  `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户基础信息表';

-- ----------------------------
-- 7. 身体指标记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `body_metric_record` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT       NOT NULL COMMENT '用户ID',
  `record_date`    DATE         NOT NULL COMMENT '记录日期',
  `weight_kg`      DECIMAL(5,1) NOT NULL COMMENT '体重 kg',
  `body_fat_rate`  DECIMAL(4,1) DEFAULT NULL COMMENT '体脂率 %',
  `muscle_mass`    DECIMAL(5,1) DEFAULT NULL COMMENT '肌肉量 kg',
  `visceral_fat`   DECIMAL(4,1) DEFAULT NULL COMMENT '内脏脂肪等级',
  `waist_cm`       DECIMAL(5,1) DEFAULT NULL COMMENT '腰围 cm',
  `note`           VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `version`        INT          NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`        INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_metric_user_date` (`user_id`, `record_date`),
  KEY `idx_metric_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='身体指标记录表';

-- ----------------------------
-- 8. 食物分类表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `food_category` (
  `id`   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(64) NOT NULL COMMENT '分类名称',
  `sort` INT         NOT NULL DEFAULT 0 COMMENT '排序号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食物分类表';

-- ----------------------------
-- 9. 食物营养库表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `food_item` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_id`   BIGINT        DEFAULT NULL COMMENT '分类ID',
  `name`          VARCHAR(128)  NOT NULL COMMENT '食物名称',
  `name_pinyin`   VARCHAR(64)   DEFAULT NULL COMMENT '拼音首字母（用于搜索）',
  `calories`      DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '热量 kcal/100g',
  `protein`       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '蛋白质 g/100g',
  `fat`           DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '脂肪 g/100g',
  `carb`          DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '碳水 g/100g',
  `fiber`         DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '膳食纤维 g/100g',
  `sodium`        DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '钠 mg/100g',
  `unit_desc`     VARCHAR(32)   DEFAULT NULL COMMENT '常见单位描述（如 1碗/1个）',
  `unit_grams`    DECIMAL(8,2)  DEFAULT NULL COMMENT '常见单位对应克重',
  `edible_ratio`  DECIMAL(4,3)  NOT NULL DEFAULT 1.000 COMMENT '可食部比例 0~1',
  `is_common`     INT           NOT NULL DEFAULT 0 COMMENT '是否常见食物：1是 0否',
  `create_by`     BIGINT        DEFAULT NULL COMMENT '创建人（管理员）',
  `version`       INT           NOT NULL DEFAULT 0 COMMENT '乐观锁',
  `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`       INT           NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_food_category` (`category_id`),
  KEY `idx_food_name` (`name`),
  KEY `idx_food_pinyin` (`name_pinyin`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食物营养库表';

-- ----------------------------
-- 10. 饮食记录表（按餐次）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `diet_record` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT      NOT NULL COMMENT '用户ID',
  `record_date` DATE        NOT NULL COMMENT '记录日期',
  `meal_type`   VARCHAR(16) NOT NULL COMMENT '餐次：breakfast/lunch/dinner/snack',
  `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_diet_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录表';

-- ----------------------------
-- 11. 饮食记录明细表
--    营养字段做快照冗余：食物库后续编辑不影响历史记录的营养值
-- ----------------------------
CREATE TABLE IF NOT EXISTS `diet_record_item` (
  `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `diet_record_id`   BIGINT        NOT NULL COMMENT '饮食记录ID',
  `food_item_id`     BIGINT        DEFAULT NULL COMMENT '食物ID（自定义食物可为空）',
  `food_name`        VARCHAR(128)  NOT NULL COMMENT '食物名称快照',
  `quantity_g`       DECIMAL(10,2) NOT NULL COMMENT '摄入克重',
  `unit`             VARCHAR(16)   DEFAULT NULL COMMENT '单位',
  `calories`         DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '热量 kcal',
  `protein`          DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '蛋白质 g',
  `fat`              DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '脂肪 g',
  `carb`             DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '碳水 g',
  `fiber`            DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '膳食纤维 g',
  `sodium`           DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '钠 mg',
  `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_item_record` (`diet_record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录明细表';

-- ----------------------------
-- 12. 运动类型表（含 MET 值）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `exercise_type` (
  `id`       BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`     VARCHAR(64)   NOT NULL COMMENT '运动名称',
  `met`      DECIMAL(5,2)  NOT NULL COMMENT 'MET 值（代谢当量）',
  `category` VARCHAR(32)   DEFAULT NULL COMMENT '分类：有氧/力量/柔韧',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动类型表';

-- ----------------------------
-- 13. 运动记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `exercise_record` (
  `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`          BIGINT        NOT NULL COMMENT '用户ID',
  `record_date`      DATE          NOT NULL COMMENT '记录日期',
  `exercise_type_id` BIGINT        NOT NULL COMMENT '运动类型ID',
  `duration_min`     INT           NOT NULL COMMENT '时长 分钟',
  `calories_burned`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '消耗 kcal（MET×体重×时长/60）',
  `note`             VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`          INT           NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_exercise_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动记录表';

-- ----------------------------
-- 14. 饮水记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `water_record` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
  `record_date` DATE     NOT NULL COMMENT '记录日期',
  `amount_ml`   INT      NOT NULL COMMENT '饮水量 ml',
  `record_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '饮水时间',
  PRIMARY KEY (`id`),
  KEY `idx_water_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮水记录表';

-- ----------------------------
-- 15. 每日营养目标表（动态生成，历史不覆盖）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `nutrition_target` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`        BIGINT        NOT NULL COMMENT '用户ID',
  `effective_date` DATE          NOT NULL COMMENT '生效日期',
  `calories`       DECIMAL(10,2) NOT NULL COMMENT '推荐热量 kcal',
  `protein`        DECIMAL(10,2) NOT NULL COMMENT '蛋白质 g',
  `fat`            DECIMAL(10,2) NOT NULL COMMENT '脂肪 g',
  `carb`           DECIMAL(10,2) NOT NULL COMMENT '碳水 g',
  `fiber`          DECIMAL(10,2) NOT NULL DEFAULT 25 COMMENT '膳食纤维 g',
  `sodium`         DECIMAL(10,2) NOT NULL DEFAULT 2000 COMMENT '钠 mg',
  `water_ml`       INT           NOT NULL DEFAULT 1800 COMMENT '饮水 ml',
  `source`         VARCHAR(16)   NOT NULL DEFAULT 'calc' COMMENT '来源：calc计算/manual手动',
  `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_target_user_date` (`user_id`, `effective_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日营养目标表';

-- ----------------------------
-- 16. 饮食建议快照表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `diet_suggestion` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
  `record_date` DATE     NOT NULL COMMENT '对应日期',
  `content`     TEXT     NOT NULL COMMENT '建议内容（JSON）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  PRIMARY KEY (`id`),
  KEY `idx_suggestion_user_date` (`user_id`, `record_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食建议快照表';

-- ----------------------------
-- 17. 健康周报表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `weekly_report` (
  `id`                  BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`             BIGINT        NOT NULL COMMENT '用户ID',
  `week_start`          DATE          NOT NULL COMMENT '周起始日（周一）',
  `avg_weight`          DECIMAL(5,1)  DEFAULT NULL COMMENT '平均体重 kg',
  `weight_delta`        DECIMAL(5,1)  DEFAULT NULL COMMENT '体重变化 kg（负为下降）',
  `nutrition_pass_rate` DECIMAL(5,2)  DEFAULT NULL COMMENT '营养达标率 %',
  `exercise_total`      DECIMAL(10,2) DEFAULT NULL COMMENT '运动总消耗 kcal',
  `water_pass_rate`     DECIMAL(5,2)  DEFAULT NULL COMMENT '饮水达标率 %',
  `summary`             VARCHAR(500)  DEFAULT NULL COMMENT '文字总结',
  `create_time`         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_report_user_week` (`user_id`, `week_start`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康周报表';

-- ----------------------------
-- 18. 用户成就表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user_achievement` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`       BIGINT      NOT NULL COMMENT '用户ID',
  `code`          VARCHAR(64) NOT NULL COMMENT '成就编码',
  `achieved_date` DATE        NOT NULL COMMENT '达成日期',
  `create_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_achievement_user_code` (`user_id`, `code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就表';

-- ----------------------------
-- 19. 登录日志表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `login_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT       DEFAULT NULL COMMENT '用户ID（失败时可能为空）',
  `username`    VARCHAR(64)  NOT NULL COMMENT '登录用户名',
  `ip`          VARCHAR(64)  DEFAULT NULL COMMENT '客户端IP',
  `success`     INT          NOT NULL DEFAULT 0 COMMENT '是否成功：1成功 0失败',
  `message`     VARCHAR(255) DEFAULT NULL COMMENT '结果说明',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_login_log_user` (`user_id`),
  KEY `idx_login_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';
