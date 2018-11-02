ALTER TABLE stat_device_order_widget ADD COLUMN online_device_count INT COMMENT '在线设备数';
ALTER TABLE stat_device_order_widget ADD COLUMN activated_device_count INT COMMENT '已激活设备数';
ALTER TABLE stat_device_order_widget ADD COLUMN activated_device_count_today INT COMMENT '今日新激活设备数';
