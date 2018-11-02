ALTER TABLE `operator`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `cover_level`;

ALTER TABLE `operator_ext`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除，1已删除' AFTER `recharge_promotion`;
