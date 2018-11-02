alter table order_base add refund decimal(12, 2) not null default 0.0 comment '退款金额';
alter table order_base add refund_version int not null default 0 comment '退款版本号';

create table refund_base
(
refund_no varchar(20) primary key,
amount decimal(12, 2) not null comment '退款金额',
ctime datetime not null comment '退款时间',
order_no varchar(20) not null comment '订单号',
trade_no varchar(31) not null comment '支付交易号',
refund_method tinyint not null comment '退款方式：1微信，2：支付宝，3：充值卡'
);

drop index index_order_no on trade_base;
