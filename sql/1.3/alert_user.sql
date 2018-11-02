ALTER TABLE user ADD COLUMN info_state INT COMMENT '用户信息状态 1:由用户编辑的用户信息 2:从第三方获取的用户信息';

ALTER TABLE user ADD COLUMN last_login_time DATETIME NOT NULL COMMENT '最后一次登录时间';
UPDATE user SET last_login_time = ctime;

ALTER TABLE `user`
ADD COLUMN `is_deleted` INT(1) NULL DEFAULT 0 COMMENT '是否删除：0未删除 1已删除' ;