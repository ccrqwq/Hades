-- 添加 seller_id 和 buyer_id 字段到 itemchange 表
ALTER TABLE `itemchange` 
ADD COLUMN `seller_id` INT DEFAULT NULL COMMENT '卖家ID',
ADD COLUMN `buyer_id` INT DEFAULT NULL COMMENT '买家ID';

-- 为现有数据设置默认的 seller_id（如果有需要）
-- UPDATE `itemchange` SET `seller_id` = 1 WHERE `seller_id` IS NULL;
