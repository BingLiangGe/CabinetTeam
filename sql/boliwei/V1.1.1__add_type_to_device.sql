alter table device add type tinyint unsigned not null default 0 comment '设备类型，0：普通设备，1：电池柜，2：电池';

-- create table device_ext_cabinet
-- (
-- sno varchar(64) primary key not null comment '设备序列号',
-- doors tinyint unsigned not null default 0 comment '柜门数量',
-- batterys tinyint unsigned not null default 0 comment '电池数据',
-- show_in_client tinyint unsigned not null default 1 comment '显示在客户端，1：显示，0：不显示',
-- is_deleted tinyint unsigned not null default 0 comment '是否删除',
-- ctime datetime not null default now() comment '创建时间',
-- utime datetime not null default now() comment '更新时间'
-- ) comment '电池柜详细信息';

create table device_ext_battery
(
sno varchar(64) primary key not null comment '电池设备序列号',
bar_code varchar(64) not null comment '电池条码',
cabinet_sno varchar(64) comment '电池柜',
door_index tinyint unsigned default null comment '门编号',
is_deleted tinyint unsigned not null default 0 comment '是否删除',
ctime datetime not null default now() comment '创建时间',
utime datetime not null default now() comment '更新时间'
) comment '电池';

create index idx_cabinet_sno on device_ext_battery(cabinet_sno);
create index idx_bar_code on device_ext_battery(bar_code);

-- drop table device_ext_cabinet_door;
-- alter table device_ext_cabinet add column ctime datetime not null default now() comment '创建时间';
alter table device_ext_battery drop column power;
alter table device_ext_battery add column door_index tinyint unsigned default null comment '门编号';
alter table device_ext_battery add column ctime datetime not null default now() comment '创建时间';

alter table device add column doors tinyint unsigned not null default 0 comment '柜门数量';
alter table device add column show_in_client bit(1) not null default 1 comment '显示在客户端';


