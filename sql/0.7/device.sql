alter table device add column install_user_name varchar(64) DEFAULT NULL comment '安装用户姓名',
add column install_user_province varchar(64) DEFAULT NULL comment '安装用户所在省',
add column install_user_city varchar(64) DEFAULT NULL comment '安装用户所在市',
add column install_user_area varchar(64) DEFAULT NULL comment '安装用户所在区',
add column install_user_address varchar(256) DEFAULT NULL comment '安装用户详细地址',
add column install_user_mobile varchar(16) DEFAULT NULL comment '安装用户手机号';