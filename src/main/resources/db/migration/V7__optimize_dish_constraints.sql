-- 菜品与分组表的设计微调（V6 已执行，故不改动 V6，新增 V7）。
--
-- 本脚本只改数据库表结构，不涉及任何 Java 代码。两处低风险调整：
--   1. dish 增加 (stall_id, name) 唯一约束：同一摊位下菜品名不可重复。
--      菜单里出现两道同名菜通常是录入重复；unique 同时也给 upsert 提供了冲突键。
--      （执行时 dish 表为空，加约束安全。）
--   2. 删除 dish_category 的 idx_dish_category_stall_id：它与唯一键
--      uk_dish_category_stall_name(stall_id, name) 的最左前缀（stall_id）完全重复，
--      属于冗余索引，只会增加写入维护成本，查询用唯一键即可。

-- 1. 同一摊位下菜品名唯一
ALTER TABLE `dish`
    ADD UNIQUE KEY `uk_dish_stall_name` (`stall_id`, `name`);

-- 2. 删除与唯一键前缀重复的冗余索引
ALTER TABLE `dish_category`
    DROP INDEX `idx_dish_category_stall_id`;
