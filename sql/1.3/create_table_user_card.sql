CREATE TABLE user_card (
  id INT NOT NULL AUTO_INCREMENT,
  user_id INT NOT NULL COMMENT '用户ID',
  card_id VARCHAR(32) NOT NULL COMMENT '卡券ID',
  code VARCHAR(32) NOT NULL COMMENT '卡券code',
  receive_channel INT NOT NULL COMMENT '领取渠道 1:微信 2:app',
  status INT NOT NULL COMMENT '卡券状态 1:正常 2:已使用 3:已失效',
  received_time DATETIME COMMENT '卡券领取时间',
  consumed_time DATETIME COMMENT '卡券使用时间',
  begin_time DATETIME COMMENT '卡券生效时间',
  end_time DATETIME COMMENT '卡券过期时间',
  ctime DATETIME NOT NULL COMMENT '数据创建时间',
  PRIMARY KEY (id),
  UNIQUE (card_id, code),
  INDEX (user_id, status)
) COMMENT '用户的卡券';
