package com.gizwits.lease.packages.service.impl;

import ch.qos.logback.classic.Logger;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.constant.TradeOrderType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackage;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.packages.service.TimePackageService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.user.entity.TestUser;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.TestUserService;
import com.gizwits.lease.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 包时套餐订单 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
@Service
@Slf4j
public class TimePackageOrderServiceImpl extends ServiceImpl<TimePackageOrderDao, TimePackageOrder> implements TimePackageOrderService {


    @Autowired
    private UserService userService;
    @Autowired
    private TimePackageService timePackageService;
    @Autowired
    private ProductService productService;
    @Autowired
    private SysUserExtService sysUserExtService;
    @Autowired
    private TestUserService testUserService;
    @Autowired
    private OrderBaseService orderBaseService;

    @Override
    public String add(Integer packageId) {
        User currentUser = userService.getCurrentUser();
        TimePackage timePackage = timePackageService.selectById(packageId);
        if (timePackage == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        TimePackageOrder order = new TimePackageOrder();
        order.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        order.setStatus(OrderStatus.INIT.getCode());
        order.setUserId(currentUser.getId());
        order.setPackageId(timePackage.getId());
        order.setDays(timePackage.getDays());
        order.setFee(timePackage.getFee());
        order.setCity(timePackage.getCity());
        TimePackageOrder validOrder = getValidOrder(currentUser.getId());
        Calendar c = Calendar.getInstance();
        if (validOrder != null) {
            order.setPreOrderNo(validOrder.getOrderNo());
            order.setPreValidTime(validOrder.getValidTime());
            c.setTime(validOrder.getValidTime());
        }


//		c.add(Calendar.DATE, order.getDays());
//		c.set(Calendar.HOUR_OF_DAY, 0);
//		c.set(Calendar.MINUTE, 0);
//		c.set(Calendar.SECOND, 0);

        c.add(Calendar.MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);


        c.set(Calendar.MILLISECOND, 0);
        order.setValidTime(c.getTime());
        log.info("购买月卡结束时间点：{}", c.getTime());
        insert(order);
        return order.getOrderNo();
    }

    @Override
    public Map<String, Object> prePay(String orderNo, Integer payType) {
        TimePackageOrder timePackageOrder = selectById(orderNo);
        if (timePackageOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("包月");
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", timePackageOrder.getOrderNo());
        map.put("fee", timePackageOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        map.put("subject", TradeOrderType.TIME_PACKAGE.getName());
        TimePackage timePackage = timePackageService.selectById(timePackageOrder.getPackageId());
        map.put("body", timePackage.getName());

        TimePackageOrder forUpdate = new TimePackageOrder();
        forUpdate.setOrderNo(timePackageOrder.getOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
        updateById(forUpdate);

        return map;
    }

    @Override
    public void finishPay(String orderNo) {
        Date now = new Date();
        TimePackageOrder forUpdate = new TimePackageOrder();
        forUpdate.setOrderNo(orderNo);
        forUpdate.setStatus(OrderStatus.PAYED.getCode());
        forUpdate.setPayTime(now);
        forUpdate.setUtime(now);
        updateById(forUpdate);
    }

    @Override
    public TimePackageOrder getValidOrder(Integer userId) {
        User user = userService.selectById(userId);
        if (StringUtils.isBlank(user.getCity())) {
            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_CITY);
        }
        TimePackageOrder validOrder = selectOne(new EntityWrapper<TimePackageOrder>()
                .eq("user_id", userId)
                .eq("status", OrderStatus.PAYED.getCode())
                .like("city", user.getCity().replace("市", ""))
                .gt("valid_time", new Date())
                .orderBy("pay_time", false).last("limit 1"));
        if (validOrder == null) {
            TestUser testUser = testUserService.getTestUser(user.getNickname());
            if (testUser != null) {

                log.info("套餐查询，查找到内测用户：{}，内测有效期到{}", user.getNickname(), testUser.getTimePackageValidTime());
                if (testUser.getTimePackageValidTime().before(new Date())) return null;
                validOrder = new TimePackageOrder();
                validOrder.setOrderNo("test_user:" + user.getNickname());
                validOrder.setValidTime(testUser.getTimePackageValidTime());
            }
        }
        return validOrder;
    }

    @Override
    public void present(Integer userId, Integer days) {
        User user = userService.selectById(userId);
        if (!isFirstUse(user)) {
            return;
        }

        if (StringUtils.isBlank(user.getCity())) {
            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_CITY);
        }

        TimePackageOrder order = new TimePackageOrder();
        order.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode()));
        order.setStatus(OrderStatus.PAYED.getCode());
        order.setUserId(user.getId());
        order.setPackageId(-1);
        order.setDays(days);
        order.setFee(BigDecimal.ZERO);
        order.setCity(user.getCity());
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, order.getDays());
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);

        order.setValidTime(c.getTime());
        log.info("月卡结束时间点：{}", c.getTime());
        insert(order);
    }

    @Override
    public boolean isFirstUse(User user) {
        int timePackageOrderCount = selectCount(new EntityWrapper<TimePackageOrder>()
                .eq("user_id", user.getId())
                .eq("status", OrderStatus.PAYED.getCode()));
        if (timePackageOrderCount > 0) {
            log.info("用户{}购买过套餐，不是第一次使用", user.getNickname());
            return false;
        }
        int orderCount = orderBaseService.selectCount(new EntityWrapper<OrderBase>()
                .eq("user_id", user.getId()));
        if (orderCount > 0) {
            log.info("用户{}租借过电池，不是第一次使用", user.getNickname());
            return false;
        }
        TestUser testUser = testUserService.getTestUser(user.getNickname());
        if (testUser != null) {
            log.info("用户{}是内测用户，不是第一次使用", user.getNickname());
            return false;
        }
        return true;
    }
}
