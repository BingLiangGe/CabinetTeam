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
  `name` varchar(45) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '广告名',
  `sort` int(1) NOT NULL COMMENT '排序字段',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='广告展示表';