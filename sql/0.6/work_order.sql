CREATE TABLE `work_order` (
  `id` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '工单id',
  `status` tinyint(3) NOT NULL COMMENT '工单状态：1待受理，2受理中，3已完成，4已关闭',
  `mac` text COLLATE utf8mb4_unicode_ci COMMENT '设备mac地址',
  `launch_area_id` int(11) NOT NULL COMMENT '投放点id',
  `launch_area_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '投放点名字',
  `type` tinyint(3) NOT NULL COMMENT '工单类型：1装机，2维护，3拆换',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户姓名',
  `user_mobile` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户手机',
  `address` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '地址',
  `maintainer_id` int(11) DEFAULT NULL COMMENT '维护人员id',
  `maintainer_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT ' 维护人员姓名',
  `maintainer_mobile` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT ' 维护人员电话',
  `description` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '详细描述',
  `source` tinyint(3) NOT NULL COMMENT '来源：1手工新建，2转化，3App上报',
  `creator_id` int(11) NOT NULL COMMENT '创建人id',
  `creator_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '创建人名称',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `utime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `del` bit(1) DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_creator_id` (`creator_id`,`status`,`type`),
  KEY `idx_maintainer_id` (`maintainer_id`,`status`,`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单';


alter table sys_message add column `message_type` tinyint(3) DEFAULT null COMMENT '消息类型：1工单';


