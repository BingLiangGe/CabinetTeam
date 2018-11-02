ALTER TABLE `device`
ADD COLUMN `activate_status` INT(1) NULL DEFAULT 1 COMMENT '激活状态：1未激活 2激活' AFTER `is_out_of_range`;

ALTER TABLE `device` ADD COLUMN `activated_time` DATETIME COMMENT '激活时间' AFTER `activate_status`;

ALTER TABLE `device`
ADD COLUMN `origin` INT(1) NULL DEFAULT 1 COMMENT '数据来源：1手工录入 2云端上报';


ALTER TABLE `device_group_to_device`
ADD COLUMN `is_deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' AFTER `device_sno`,
ADD COLUMN `utime` DATETIME NULL AFTER `ctime`;



CREATE TABLE  IF NOT EXISTS `device_ext_weather`(
  `sno` VARCHAR(64) NOT NULL COMMENT '设备序列号',
  `ctime` DATETIME NOT NULL COMMENT '添加时间',
  `utime` DATETIME COMMENT '更新时间',
  `longitude` DECIMAL(19,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(19,6) NOT NULL COMMENT '维度',
  `source` INT(2) NOT NULL COMMENT '来源，1：和风，2：阿里',
  `city_id` VARCHAR(50) COMMENT '城市ID',
  `tmp` VARCHAR(10) COMMENT '温度',
  `hum` VARCHAR(10) COMMENT '湿度',
  `pm25` VARCHAR(10) COMMENT 'pm2.5',
  `qlty` VARCHAR(10) COMMENT '空气质量',
  `province` VARCHAR(10) COMMENT '省',
  `city` VARCHAR(20) COMMENT '市',
  `area` VARCHAR(20) COMMENT '区',
  `product_id` INT(11) NOT NULL COMMENT '所属产品',
  PRIMARY KEY (`sno`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT '设备-天气拓展表';


create table product_data_point_ext
(
id int not null primary key auto_increment,
product_id int not null comment '产品id',
data_id int not null comment '数据点id，product_data_point.id',
name varchar(45) not null comment '指令名称',
identity_name varchar(60) not null comment '标志名称',
show_enable bit(1) not null default 1 comment '是否在后台展示：0,不展示；1,展示',
ctime datetime not null default now() comment '创建时间',
utime datetime not null default now() comment '更新时间',
vendor tinyint not null default 0 comment '第三方api提供商，0：无；1：和风；2：阿里',
param tinyint not null comment '1：温度；2：湿度；3：pm2.5；4：空气质量'
) comment '产品指令配置扩展表';

alter table product_data_point_ext add unique key prod_data_id(product_id,data_id);