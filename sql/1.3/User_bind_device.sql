ALTER TABLE `user_bind_device`
CHANGE COLUMN `username` `account_num` VARCHAR(64) CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_unicode_ci' NULL DEFAULT NULL COMMENT '用户账号' ,
ADD COLUMN `is_manage` INT(1) NULL DEFAULT 1 COMMENT '是否是管理员：0不是 1是' AFTER `is_deleted`,
ADD COLUMN `mobile` VARCHAR(45) NULL COMMENT '手机号' AFTER `is_manage`;
