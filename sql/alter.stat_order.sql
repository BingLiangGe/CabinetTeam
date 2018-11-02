alter table order_base add COLUMN `launch_area_id` int(11) DEFAULT null comment '投放点id';
alter table order_base add COLUMN `launch_area_name` VARCHAR (50) DEFAULT null comment '投放点名称';
alter table order_ext_by_quantity add COLUMN `service_type` VARCHAR (20) DEFAULT null comment '服务类型';

alter table `stat_order` add COLUMN `product_id` int(11) DEFAULT null comment '产品id';
alter table `stat_order` add COLUMN `agent_id` int(11) DEFAULT null comment '代理商id';
alter table `stat_order` add COLUMN `operator_id` int(11) DEFAULT null comment '运营商id';
alter table `stat_order` add COLUMN `launch_area_id` int(11) DEFAULT null comment '投放点id';
alter table `stat_order` add COLUMN `refund_count` int(11) DEFAULT null comment '退款数';
alter table `stat_order` add COLUMN `refund_amount` double(12,2) DEFAULT null comment '退款金额';
alter table `stat_order` add COLUMN `generated_share_amount` double(12,2) DEFAULT null comment '已生成分润单的分润金额';
alter table `stat_order` add COLUMN `ungenerate_share_order_amount` double(12,2) DEFAULT null comment '未生成分润单的订单金额';

CREATE index idx_product_id on stat_order (product_id);
CREATE index idx_agent_id on stat_order (agent_id);
CREATE index idx_operator_id on stat_order (operator_id);
CREATE index idx_launch_area_id on stat_order (launch_area_id);

update order_base o left join device d on o.sno = d.sno set o.launch_area_name = d.launch_area_name,
o.launch_area_id = d.launch_area_id where o.launch_area_id is null;

update share_benefit_sheet_order so left join share_benefit_sheet s on s.sheet_no = so.sheet_no
set so.sys_account_id = s.sys_account_id where so.sys_account_id <> s.sys_account_id ;