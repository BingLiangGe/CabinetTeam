create table `test_user`(
id int(11) auto_increment,
nickname varchar(64) not null comment '昵称（支持正则）',
fee decimal(8,2) default null comment '已交费用',
join_time datetime not null comment '参加内测的时间',
time_package_valid_time datetime not null comment '套餐到期时间',
ctime datetime default now() comment '创建时间',
is_deleted bit(1) default 0 comment '是否删除',
remark varchar(64) default null comment '备注',
primary key(id)
)comment '内测用户';

alter table test_user add column remark varchar(64) default null comment '备注';