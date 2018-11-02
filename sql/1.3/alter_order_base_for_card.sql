ALTER TABLE order_base ADD COLUMN original_price DECIMAL(12,2) COMMENT '订单(商品)原价，优惠前的价格';
ALTER TABLE order_base ADD COLUMN card_id VARCHAR(32) COMMENT '使用的卡券ID';
ALTER TABLE order_base ADD COLUMN card_code VARCHAR(32) COMMENT '使用的卡券Code';
ALTER TABLE order_base ADD COLUMN card_discount DECIMAL(12,2) COMMENT '卡券优惠金额';
