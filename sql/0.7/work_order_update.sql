-- 1.2
alter table work_order add column `handler_id` int(11) DEFAULT NULL COMMENT '处理人id';
alter table work_order add column `handler_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理人名称';
create index idx_handler_id on work_order (`handler_id`);

alter table work_order add column `picture_url` text COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '照片url';

-- 1.3
alter table work_order add column `user_description` text COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户描述';

alter table work_order modify column `launch_area_id` int(11) DEFAULT NULL COMMENT '投放点id';
alter table work_order modify column `launch_area_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '投放点名字';
alter table work_order modify column `address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '地址';
alter table work_order modify column `description` text COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '工单描述';

update work_order set handler_id = creator_id where handler_id is null;