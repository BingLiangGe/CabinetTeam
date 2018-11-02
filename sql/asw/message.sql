ALTER TABLE `sys_message`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `message_type`;

ALTER TABLE  `sys_message_to_user`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `is_send`;

ALTER TABLE `feedback_user`
ADD COLUMN `user_id` INT(11) NULL COMMENT '用户id' AFTER `utime`;

CREATE TABLE `advertisement_display` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键,自增长',
  `ctime` datetime NOT NULL COMMENT '添加时间',
  `utime` datetime DEFAULT NULL COMMENT '更新时间',
  `picture` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '广告图片',
  `show_time` int(10) NOT NULL COMMENT '展示时间，单位（秒）',
  `sys_user_id` int(11) NOT NULL COMMENT '创建人',
  `sys_user_name` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人名称',
  `is_deleted` int(1) NOT NULL DEFAULT '0' COMMENT '是否删除：0,否；1,是',
  `url` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '跳转链接',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='广告展示表';

CREATE TABLE `message_template` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键,自增长',
  `ctime` datetime NOT NULL COMMENT '添加时间',
  `utime` datetime DEFAULT NULL COMMENT '更新时间',
  `title` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标题',
  `content` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息模版内容',
  `command` varchar(450) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '触发条件',
  `type` int(1) NOT NULL COMMENT '消息模版类型：2故障消息  4设备消息 5 租赁消息',
  `product_id` int(11) NOT NULL COMMENT '产品id',
  `sys_user_id` int(11) NOT NULL COMMENT '创建人',
  `sys_user_name` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人名称',
  `is_deleted` int(1) NOT NULL DEFAULT '0' COMMENT '是否删除：0,否；1,是',
  `service_id` int(11) DEFAULT NULL COMMENT '当提醒类型为租赁类型时：填写收费模式id',
  `service_name` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '当提醒类型为租赁类型时：填写收费模式名称',
  `depend_on_data_point` int(1) NOT NULL DEFAULT '0' COMMENT '是否依靠数据点上报：0不依靠，1依靠',
  `rate` double DEFAULT '0' COMMENT '当不依靠数据点时所设判断条件:百分比/数值',
  `rate_type` int(1) DEFAULT '1' COMMENT '当不依靠数据点时所设判断条件: 1 百分比 2数值',
  PRIMARY KEY (`id`),
  KEY `index_productId` (`product_id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息模版表';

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



