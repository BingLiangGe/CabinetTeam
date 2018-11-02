ALTER TABLE stat_device_trend ADD COLUMN new_activated_count INT COMMENT '今日新激活设备数';

ALTER TABLE stat_device_trend ADD COLUMN fault_count INT COMMENT '故障设备数';
ALTER TABLE stat_device_trend ADD COLUMN alert_count INT COMMENT '报警设备数';
