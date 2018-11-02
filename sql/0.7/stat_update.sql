alter table stat_device_order_widget add COLUMN `order_total_count` int(11) comment '所有订单数量';
alter table stat_device_order_widget add COLUMN `order_finish_count` int(11) comment '所有已完成的订单数量';

alter table stat_user_widget add COLUMN `ordered_count` int(11) comment '所有使用过租赁服务的用户总数';
alter table stat_user_widget add COLUMN `new_ordered_count` int(11) comment '新增使用过租赁服务的用户数';