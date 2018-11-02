ALTER TABLE share_benefit_rule_detail MODIFY share_percentage DECIMAL(6,2) NOT NULL DEFAULT '0.00' COMMENT '分润比例，显示的是百分数';
ALTER TABLE share_benefit_rule_detail_device MODIFY share_percentage DECIMAL(6,2) COMMENT '上级为本运营商设置的分润比例';
ALTER TABLE share_benefit_rule_detail_device MODIFY children_percentage DECIMAL(6,2) DEFAULT '0.00' COMMENT '此设备在本运营商下级的分润比例';