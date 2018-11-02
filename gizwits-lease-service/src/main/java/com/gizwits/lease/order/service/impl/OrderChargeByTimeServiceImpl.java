package com.gizwits.lease.order.service.impl;

import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.order.dao.OrderChargeByTimeDao;
import com.gizwits.lease.order.dao.OrderExtByTimeDao;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import com.gizwits.lease.order.entity.OrderExtByTime;
import com.gizwits.lease.order.service.OrderChargeByTimeService;
import com.gizwits.lease.order.service.OrderExtByTimeService;
import com.gizwits.lease.user.dao.MtUserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单扩展表(按时) 服务实现类
 * </p>
 * syh 充电时长服务实现
 *
 * @author rongmc
 * @since 2017-06-30
 */
@Service
public class OrderChargeByTimeServiceImpl extends ServiceImpl<OrderChargeByTimeDao, OrderChargeByTime> implements OrderChargeByTimeService {


    private static Logger loggerOrder = LoggerFactory.getLogger("ORDER_CHARGE_LOGGER");

    @Autowired
    private OrderChargeByTimeDao orderChargeByTimeDao;

    @Override
    public OrderChargeByTime findOrderChargeInfo(String orderNo) {
        loggerOrder.info("Mybatis:" + orderNo);
        return orderChargeByTimeDao.findOrderChargeInfo(orderNo);
    }
}
