CREATE TABLE `app_version` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键,自增长',
  `ctime` datetime NOT NULL COMMENT '添加时间',
  `utime` datetime DEFAULT NULL COMMENT '更新时间',
  `version` varchar(45) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '版本号',
  `url` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '下载地址',
  `type` int(1) DEFAULT '1' COMMENT 'app：1用户端 2管理端',
  `description` varchar(450) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '更新说明',
  `is_deleted` int(1) NOT NULL DEFAULT '0' COMMENT '是否删除：0未删除 1删除',
  `last_version` varchar(45) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '上个版本号',
  `sys_user_id` int(11) DEFAULT NULL COMMENT '创建人',
  `sys_user_name` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '创建人姓名',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='app版本记录表';


