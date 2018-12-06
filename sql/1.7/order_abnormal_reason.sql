CREATE TABLE `order_abnormal_reason` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键id，自增',
  `ctime` datetime DEFAULT NULL COMMENT '创建时间',
  `order_no` varchar(20) NOT NULL COMMENT '订单号',
  `type` varchar(64) DEFAULT NULL COMMENT '异常类型',
  `sno` varchar(32) DEFAULT NULL COMMENT '设备序列号',
  `idx` tinyint(3) NOT NULL COMMENT '柜子仓门编号',
  `mac` varchar(32) NOT NULL COMMENT 'MAC地址',
  `utime` datetime DEFAULT NULL COMMENT '修改时间',
  `order_status` int(2) DEFAULT NULL COMMENT '订单状态,-1:过期 0:创建 1:支付中 2:支付完成 3:支付失败 4:使用中 5:订单完成 6:退款中 7:已退款 8:退款失败',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8;

