CREATE TABLE card_consume_record (
	id INT NOT NULL AUTO_INCREMENT,
	user_id INT NOT NULL COMMENT '用户ID',
	card_id VARCHAR(32) NOT NULL COMMENT '卡券ID',
	consume_count INT NOT NULL COMMENT '使用次数',
	PRIMARY KEY (id),
	UNIQUE (user_id, card_id)
) COMMENT '卡券使用次数记录';