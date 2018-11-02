package com.gizwits.lease.packages.service;

import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.PayType;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.user.entity.User;

import java.util.Map;

/**
 * <p>
 * 包时套餐订单 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
public interface TimePackageOrderService extends IService<TimePackageOrder> {

	String add(Integer packageId);

	Map<String, Object> prePay(String orderNo, Integer payType);

	void finishPay(String orderNo);

	TimePackageOrder getValidOrder(Integer userId);

	void present(Integer userId, Integer days);

	boolean isFirstUse(User user);

}
