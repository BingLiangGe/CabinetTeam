alter table order_base add COLUMN `launch_area_id` int(11) DEFAULT null comment '投放点id';
alter table order_base add COLUMN `launch_area_name` VARCHAR (50) DEFAULT null comment '投放点名称';
alter table order_ext_by_quantity add COLUMN `service_type` VARCHAR (20) DEFAULT null comment '服务类型';

create table order_data_flow(
id int(11) auto_increment,
order_no VARCHAR(20) not null comment '对应的订单id',
sno VARCHAR(64) not null comment '对应的设备sno',
mac VARCHAR(64) not null comment '对应的设备mac',
route int(1) not null comment '数据方向：1业务云到设备，2设备到业务云',
type int(2) not null comment '类型：1设备原状态，2下发的指令，3设备使用中，4设备异常，5设备结束使用，6设备其他上报',
`data` text DEFAULT null comment '数据内容',
remark varchar(50) DEFAULT null comment '备注',
sys_user_id int(11) not null comment '设备拥有者',
ctime datetime DEFAULT now() comment '创建时间',
PRIMARY KEY (id),
KEY idx_order_no(order_no)
)ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单指令跟踪表';

ALTER TABLE `order_ext_by_quantity`
ADD COLUMN `last_rest` DOUBLE(7,2) NULL COMMENT '如果存在续费单：上个订单剩余量' ,
ADD COLUMN `last_used` DOUBLE(7,2) NULL COMMENT '如果存在续费单：上个订单已使用量' ;


--分润单增加不同类型订单的合计
ALTER TABLE `share_benefit_sheet`
ADD COLUMN `wx_total_money` DOUBLE(11,2) NULL COMMENT '微信订单合计' ,
ADD COLUMN `card_total_money` DOUBLE(11,2) NULL COMMENT '刷卡订单合计' ,
ADD COLUMN `alipay_total_money` DOUBLE(11,2) NULL COMMENT '支付宝订单合计' ,
ADD COLUMN `other_total_money` DOUBLE(11,2) NULL COMMENT '其他订单合计' ;