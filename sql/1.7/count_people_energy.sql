CREATE TABLE `count_people_energy` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `name` varchar(20) DEFAULT NULL COMMENT '站点名称',
  `count_people` int(3) DEFAULT NULL COMMENT '站点每天使用人数',
  `count_use` int(3) DEFAULT NULL COMMENT '站点每天使用次数',
  `energy` double(5,2) DEFAULT NULL COMMENT '用电量(kwh)',
  `time_str` varchar(9) DEFAULT NULL COMMENT '当前时间串',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4;