create table `time_package`(
  id int(11) auto_increment,
  name varchar(255) not null comment '名称',
  days int(11) not null comment '包多少天',
  fee decimal(8,2) not null comment '费用',
  city varchar(64) default null comment '适用城市',
  remark text comment '备注',
  ctime datetime DEFAULT now(),
  utime datetime DEFAULT now(),
  is_deleted bit(1) default 0,
  PRIMARY KEY (id)
) comment '包时套餐';

create table `time_package_order`(
  order_no varchar(20),
  status tinyint(2) not null comment '状态（参考订单状态）',
  user_id int(11) not null comment '用户id',
  package_id int(11) not null comment '套餐id',
  days int(11) not null comment '包多少天',
  fee decimal(8,2) not null comment '费用',
  valid_time datetime not null comment '当前有效期',
  pay_type tinyint(2) default null comment '支付类型',
  pay_time datetime default null comment '支付时间',
  pre_order_no varchar(20) default null comment '上一张订单id（续费时）',
  pre_valid_time datetime default null comment '上一张订单有效期（续费时）',
  ctime datetime DEFAULT now(),
  utime datetime DEFAULT now(),
  is_deleted bit(1) default 0,
  PRIMARY KEY (order_no)
) comment '包时套餐订单';

alter table time_package_order add index idx_user_id(user_id);
alter table time_package_order add index idx_package_id(package_id);
alter table time_package_order add index idx_pre_order_no(pre_order_no);
alter table time_package_order add city varchar(64) default null comment '适用城市';
alter table time_package add city varchar(64) default null comment '适用城市';
