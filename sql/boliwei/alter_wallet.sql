ALTER TABLE `user_wallet`
ADD COLUMN `user_id` INT(11) NULL COMMENT ' 用户id' ,
ADD COLUMN `sys_user_id` INT(11) NULL COMMENT '用户所属的运营商，暂时只针对“押金”类型' ;


ALTER TABLE `user_wallet_charge_order`
ADD COLUMN `user_id` INT(11) NULL COMMENT '用户id' ;

ALTER TABLE `user_wallet_use_record`
ADD COLUMN `user_id` INT(11) NULL COMMENT '用户id' ;

-- 博力威小程序可能还没获取到用户授权就去下单了，这时候用户昵称为空，所以这里去掉非空限制
ALTER TABLE user_wallet_charge_order MODIFY username VARCHAR(64) COMMENT '所属用户';
ALTER TABLE user_wallet_use_record MODIFY username VARCHAR(64) COMMENT '所属用户';