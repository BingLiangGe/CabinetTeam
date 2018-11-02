ALTER TABLE order_base ADD early_end BOOLEAN DEFAULT FALSE NOT NULL COMMENT '是否提前结束';
ALTER TABLE order_base ADD early_end_time DATETIME COMMENT '提前结束时间';
