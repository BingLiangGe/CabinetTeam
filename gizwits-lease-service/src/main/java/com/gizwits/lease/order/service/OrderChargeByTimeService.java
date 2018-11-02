package com.gizwits.lease.order.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import com.gizwits.lease.order.entity.OrderExtByTime;

/**
 * <p>
 * 订单扩展表(按时) 服务类
 * syh 充电时长服务
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
public interface OrderChargeByTimeService extends IService<OrderChargeByTime> {

    OrderChargeByTime findOrderChargeInfo(String orderNo);
	
}
