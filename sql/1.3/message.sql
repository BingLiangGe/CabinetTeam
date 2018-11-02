ALTER TABLE `sys_message`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `message_type`;

ALTER TABLE  `sys_message_to_user`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `is_send`;

ALTER TABLE `feedback_user`
ADD COLUMN `user_id` INT(11) NULL COMMENT '用户id' AFTER `utime`;

ALTER TABLE `sys_message`
CHANGE COLUMN `message_type` `message_type` TINYINT(3) NULL DEFAULT NULL COMMENT '消息类型：1工单消息 2设备消息 3分润账单 4 租赁消息' ,
ADD COLUMN `mac` VARCHAR(45) NULL COMMENT '设备Mac' AFTER `is_deleted`,
ADD COLUMN `is_fixed` INT(1) NULL COMMENT '是否解决：0未解决 1已解决' AFTER `mac`;

ALTER TABLE `sys_message`
CHANGE COLUMN `is_fixed` `is_fixed` INT(1) NULL DEFAULT 1 COMMENT '是否解决：0未解决 1已解决' ;

ALTER TABLE `sys_message`
ADD COLUMN `command` VARCHAR(450) NULL COMMENT '故障，滤芯，租赁消息的触发条件' AFTER `is_fixed`;

ALTER TABLE `sys_message`
CHANGE COLUMN `message_type` `message_type` TINYINT(3) NULL DEFAULT NULL COMMENT '消息类型：1工单消息 2设备消息 3分润账单 4 租赁消息' ;

ALTER TABLE `product_command_config`
ADD COLUMN `show_type` INT(1) NULL DEFAULT 1 COMMENT '展示形式：1 文本 2饼状图 3进度条' AFTER `ref_dp`;

ALTER TABLE `sys_message_to_user`
ADD COLUMN `user_type` INT(1) NULL DEFAULT 2 COMMENT '用户类型：1系统用户 2微信用户/app 用户' AFTER `is_deleted`;

ALTER TABLE `sys_message`
ADD COLUMN `is_send_all` INT(1) NULL DEFAULT 0 COMMENT '是否发送给全部用户：0不是全部用户 1全部系统用户 2全部微信用户 3全部app用户' AFTER `is_deleted`;



