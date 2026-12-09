-- 菜品与菜品分组表。
--
-- 需求：老板需要管理摊位下的菜品，并把菜品归入分组（如「热销」「主食」）。
-- V1~V5 从未创建过菜品表，因此这里同时新建 dish 和 dish_category 两张表，
-- 而不是对一张不存在的 dish 表做 ALTER —— 原版 V6 的第二条语句会直接报
-- Table 'minishop.dish' doesn't exist，导致应用启动失败。
--
-- 沿用 V3 的约定：
--   - 主键统一 BIGINT UNSIGNED AUTO_INCREMENT；
--   - 时间字段 DATETIME(3)，毫秒精度保证同秒多次保存也能稳定排序；
--   - 不建物理外键，关联由业务层保证；
--   - 表名、列名统一加反引号，字符集 utf8mb4；
--   - 不灌种子数据：菜品和分组都由老板在后台添加（同 stall 表）。

-- 1. 菜品分组表：老板自定义分组，同一摊位内分组名不可重复。
CREATE TABLE `dish_category`
(
    `id`         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分组 ID',
    `stall_id`   BIGINT UNSIGNED NOT NULL COMMENT '所属摊位 ID，关联 stall.id；不建物理外键，由业务层保证',
    `name`       VARCHAR(50)     NOT NULL COMMENT '分组名称，如「热销」「主食」；同一摊位内不可重复',
    `sort_order` INT             NOT NULL DEFAULT 0 COMMENT '分组排序号，数字越小越靠前',
    `status`     TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1-显示，0-隐藏',
    `created_at` DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `updated_at` DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dish_category_stall_name` (`stall_id`, `name`),
    KEY `idx_dish_category_stall_id` (`stall_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='菜品分组';

-- 2. 菜品表：菜品必须归属一个分组，分组下才能挂菜品。
--    删除分组前需先转移或删除其下菜品（无物理外键，由业务层校验）。
CREATE TABLE `dish`
(
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '菜品 ID',
    `stall_id`    BIGINT UNSIGNED NOT NULL COMMENT '所属摊位 ID，关联 stall.id；冗余存储便于按摊位查询，须与分组所属摊位一致',
    `category_id` BIGINT UNSIGNED NOT NULL COMMENT '所属分组 ID，关联 dish_category.id；不建物理外键，由业务层保证',
    `name`        VARCHAR(50)     NOT NULL COMMENT '菜品名称',
    `description` VARCHAR(200)    DEFAULT NULL COMMENT '菜品描述，可为空',
    `price`       DECIMAL(10, 2)  NOT NULL COMMENT '菜品价格，保留两位小数；不用 FLOAT/DOUBLE 以避免精度误差',
    `sort_order`  INT             NOT NULL DEFAULT 0 COMMENT '分组内排序号，数字越小越靠前',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1-上架/显示，0-下架/隐藏',
    `created_at`  DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `updated_at`  DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_dish_stall_id` (`stall_id`),
    KEY `idx_dish_category_id` (`category_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='菜品';
