ALTER TABLE card ADD COLUMN receive_limit INT COMMENT '每人可领券的数量限制';
ALTER TABLE card ADD COLUMN time_limit TEXT COMMENT '可用时段 JSON数组';
