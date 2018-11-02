CREATE TABLE sys_user_share_data (
	id int(11) NOT NULL AUTO_INCREMENT, 
	sys_user_id int(11) NOT NULL COMMENT '系统用户ID', 
	share_data varchar(100) NOT NULL COMMENT '共享给下级的数据', 
	ctime datetime NOT NULL COMMENT '添加时间', 
	PRIMARY KEY (id), 
	UNIQUE KEY (sys_user_id, share_data) 
) COMMENT '系统用户共享数据表';