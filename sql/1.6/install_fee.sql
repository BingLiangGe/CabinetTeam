create table install_fee_rule
(
  `id` int(11) auto_increment,
  `name` varchar(255) not null comment '规则名称',
  `product_id` int(11) not null comment '适应产品id',
  `fee` decimal(10,2) not null comment '装机金额',
  `sys_user_id` int(11) not null comment '创建人id',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `utime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `del` bit(1) DEFAULT b'0' COMMENT '是否删除',
  primary key (id),
  key idx_product_id(product_id),
  key idx_sys_user_id(sys_user_id)
)ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='初装费规则';

create table install_fee_rule_to_operator
(
  `id` int(11) auto_increment,
  `rule_id` int(11) not null comment '规则id',
  `operator_id` int(11) not null comment '运营商id',
  `sys_account_id` int(11) not null comment '运营商管理员id',
  `sys_user_id` int(11) not null comment '创建人id',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `utime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `del` bit(1) DEFAULT b'0' COMMENT '是否删除',
  primary key (id),
  key idx_rule_id(rule_id),
  key idx_operator_id(operator_id),
  key idx_sys_account_id(sys_account_id),
  key idx_sys_user_id(sys_user_id)
)ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='初装费规则关联运营商';

create table install_fee_rule_to_agent
(
  `id` int(11) auto_increment,
  `rule_id` int(11) not null comment '规则id',
  `agent_id` int(11) not null comment '代理商id',
  `sys_account_id` int(11) not null comment '代理商管理员id',
  `sys_user_id` int(11) not null comment '创建人id',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `utime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `del` bit(1) DEFAULT b'0' COMMENT '是否删除',
  primary key (id),
  key idx_rule_id(rule_id),
  key idx_agent_id(agent_id),
  key idx_sys_account_id(sys_account_id),
  key idx_sys_user_id(sys_user_id)
)ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='初装费规则关联代理商';

create table install_fee_order
(
  `order_no` varchar(20) not null,
  `sno` varchar(64) not null comment '设备sno',
  `mac` varchar(32) not null comment '设备mac',
  `rule_id` int(11) not null comment '规则id',
  `product_id` int(11) not null comment '适应产品id',
  `fee` decimal(10,2) not null comment '装机金额',
  `status` tinyint(2) not null comment '状态',
  `pay_type` tinyint(2) DEFAULT null comment '支付类型',
  `pay_time` datetime DEFAULT null comment '支付时间',
  `user_id` int(11) not null comment '用户id',
  `sys_user_id` int(11) not null comment '用户id',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `utime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `del` bit(1) DEFAULT b'0' COMMENT '是否删除',
  primary key (order_no),
  key idx_sno(sno),
  key idx_mac(mac),
  key idx_rule_id(rule_id),
  key idx_product_id(product_id),
  key idx_user_id(user_id),
  key idx_sys_user_id(sys_user_id)
)ENGINE=InnoDB  DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='初装费订单';