ALTER TABLE user ADD tencent_unionid VARCHAR(128) NULL COMMENT '腾讯用户ID';
ALTER TABLE user ADD tencent_nickname VARCHAR(128) NULL COMMENT '腾讯用户昵称';
ALTER TABLE user ADD wx_nickname VARCHAR(128) NULL COMMENT '微信用户昵称';