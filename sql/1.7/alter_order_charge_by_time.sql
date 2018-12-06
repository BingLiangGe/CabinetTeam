ALTER TABLE order_charge_by_time ADD COLUMN charge_end_time datetime COMMENT '充电结束时间';
ALTER TABLE order_charge_by_time ADD COLUMN free_storage_start_time datetime COMMENT '免费储物开始时间';
ALTER TABLE order_charge_by_time ADD COLUMN free_storage_end_time datetime COMMENT '免费储物结束时间';
ALTER TABLE order_charge_by_time ADD COLUMN free_storage_time double(5,2)COMMENT '闲时储物累计时长(小时)';
ALTER TABLE order_charge_by_time ADD COLUMN busy_storage_time double(5,2) COMMENT '忙时累计储物时长(小时)';
ALTER TABLE order_charge_by_time ADD COLUMN amount_busy_time double(6,2) COMMENT '忙时累计金额(元)';
