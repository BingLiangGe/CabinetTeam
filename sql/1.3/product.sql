ALTER TABLE `product_category`
ADD COLUMN `is_deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `sys_user_name`;

ALTER TABLE `product_data_point`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `device_alarm_rank`;

