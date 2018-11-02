CREATE TABLE order_ext_cabinet (
    order_no VARCHAR(20) NOT NULL COMMENT '订单号',
    battery_sno VARCHAR(64) NOT NULL COMMENT '电池设备序列号',
    battery_bar_code VARCHAR(64) NOT NULL COMMENT '电池设备条码',
    rental_time DATETIME NOT NULL COMMENT '租借时间',
    rental_cabinet_sno VARCHAR(64) NOT NULL COMMENT '租借电池柜设备序列号',
    return_time DATETIME COMMENT '归还时间',
    return_cabinet_sno VARCHAR(64) COMMENT '归还电池柜设备序列号',
    return_door_serial TINYINT(3) UNSIGNED COMMENT '归还电池柜门编号',
    PRIMARY KEY (order_no)
) COMMENT '订单的电池柜扩展信息';

alter table order_ext_cabinet add index idx_battery_sno(battery_sno);
alter table order_ext_cabinet add index idx_rental_cabinet_sno(rental_cabinet_sno);
alter table order_ext_cabinet add index idx_return_cabinet_sno(return_cabinet_sno);
alter table order_ext_cabinet add column battery_bar_code VARCHAR(64) NOT NULL COMMENT '电池设备条码';
alter table order_ext_cabinet drop column rental_door_serial;

