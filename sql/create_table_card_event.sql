CREATE TABLE card_event (
    id INT NOT NULL AUTO_INCREMENT,
    wx_id VARCHAR(32) NOT NULL COMMENT '卡券的微信号',
    card_id VARCHAR(32) NOT NULL COMMENT '卡券ID',
    user_openid VARCHAR(32) NOT NULL COMMENT '领券用户的openid',
    code VARCHAR(32) NOT NULL COMMENT '卡券code',
    event_time DATETIME NOT NULL COMMENT '消息创建时间',
    is_give_by_friend INT NOT NULL COMMENT '是否为转赠领取，1代表是，0代表否',
    friend_openid VARCHAR(32) COMMENT '代表发起转赠用户的openid',
    old_code VARCHAR(32) COMMENT '代表转赠前的卡券code',
    PRIMARY KEY (id)
) COMMENT '微信卡券领取事件';


ALTER TABLE card ADD COLUMN receive_limit INT COMMENT '每人可领券的数量限制';
ALTER TABLE card ADD COLUMN time_limit TEXT COMMENT '可用时段 JSON数组';