CREATE TABLE share_benefit_rule_modify_record (
  id INT NOT NULL AUTO_INCREMENT COMMENT '主键,自增长',
  ctime DATETIME NOT NULL COMMENT '添加时间',
  utime DATETIME DEFAULT NULL COMMENT '更新时间',
  rule_id VARCHAR(50) NOT NULL COMMENT '分润规则ID',
  sys_user_id INT NOT NULL COMMENT '修改者',
  PRIMARY KEY (id)
) COMMENT '分润规则修改记录';
