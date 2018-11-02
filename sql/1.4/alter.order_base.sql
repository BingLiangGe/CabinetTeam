ALTER TABLE `order_base`
ADD COLUMN `renew_order_no` VARCHAR(45) NULL COMMENT '续费单号' AFTER `card_discount`;
