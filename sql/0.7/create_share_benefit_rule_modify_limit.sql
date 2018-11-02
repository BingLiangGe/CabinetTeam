CREATE TABLE share_benefit_rule_modify_limit (
  id INT NOT NULL AUTO_INCREMENT COMMENT '主键,自增长',
  ctime DATETIME NOT NULL COMMENT '添加时间',
  utime DATETIME DEFAULT NULL COMMENT '更新时间',
  sys_user_id INT NOT NULL COMMENT '创建人(厂商绑定的系统帐号)',
  before_bill_limit INT NOT NULL COMMENT '首次账单生成前可修改次数',
  period_unit INT NOT NULL COMMENT '周期单位 1:每年, 2:每月',
  period_limit INT NOT NULL COMMENT '周期内可修改次数',
  start_time DATETIME NOT NULL COMMENT '可允许修改时段 开始时间',
  end_time DATETIME NOT NULL COMMENT '可允许修改时段 结束时间',
  weekdays VARCHAR(20) NOT NULL DEFAULT '1,2,3,4,5,6,7' COMMENT '可允许修改时段 1:(星期一) ... 7:(星期日)',
  PRIMARY KEY (id),
  UNIQUE KEY (sys_user_id)
) COMMENT '分润规则修改次数限制';
