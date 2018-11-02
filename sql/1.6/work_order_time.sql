create table work_time
(
  `id` int(11) auto_increment,
  `start_time` time not null comment '开始时间',
  `end_time` time not null comment '结束时间',
  `sys_user_id` int(11) not null comment '创建人id',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `utime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `del` bit(1) DEFAULT b'0' COMMENT '是否删除',
  primary key (id),
  key idx_sys_user_id(sys_user_id)
)ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='上门时段';

alter table work_order add `work_date` date DEFAULT NULL COMMENT '上门日期',
 add `work_start_time` time DEFAULT null comment '上门时段开始时间',
 add `work_end_time` time DEFAULT null comment '上门时段结束时间';

alter table device add owner_name varchar(45) CHARACTER SET utf8mb4 DEFAULT NULL;