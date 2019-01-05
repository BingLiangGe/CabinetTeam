package com.gizwits.lease.order.job;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderTimer;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderTimerService;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by GaGi on 2017/8/26.
 */
@Component
public class OrderScheduler {
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private OrderTimerService orderTimerService;
    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    protected static Logger logger = LoggerFactory.getLogger(OrderScheduler.class);

    //@Scheduled(cron = "#{cronConfig.getEveryFiveMin()}")
    public void startOrderChangeExpired() {
        //查询订单状态为init和paying的订单
        List<Integer> status = new ArrayList<>();
        status.add(OrderStatus.INIT.getCode());
        status.add(OrderStatus.PAYING.getCode());
        List<OrderBase> list = orderBaseService.selectList(new EntityWrapper<OrderBase>().in("order_status", status));
        List<UserWalletChargeOrder> chargeOrderlist = userWalletChargeOrderService.selectList(new EntityWrapper<UserWalletChargeOrder>().in("status",status));
        Date now = new Date();
        for (int i = 0; i < list.size(); ++i) {
            OrderBase orderBase = list.get(i);
            Date orderTime = orderBase.getUtime();
            Date expiredTime = DateKit.addMinute(orderTime, 60);
            if (now.after(expiredTime)) {
                orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.EXPIRE.getCode());
                List<OrderTimer> orderTimerList = orderTimerService.getOrderTimersByOrderNo(orderBase.getOrderNo());
                for (OrderTimer orderTimer : orderTimerList) {
                    logger.info(orderBase.getOrderNo() + "的定时器失效");
                    orderTimer.setIsExpire(1);
                    orderTimerService.updateById(orderTimer);
                }
            }
        }

        for (int i = 0; i < chargeOrderlist.size(); ++i) {
            UserWalletChargeOrder orderBase = chargeOrderlist.get(i);
            Date orderTime = orderBase.getCtime();
            Date expiredTime = DateKit.addMinute(orderTime, 60);
            if (now.after(expiredTime)) {
                userWalletChargeOrderService.updateChargeOrderStatus(orderBase.getChargeOrderNo(), OrderStatus.EXPIRE.getCode());

            }
        }
    }
}
