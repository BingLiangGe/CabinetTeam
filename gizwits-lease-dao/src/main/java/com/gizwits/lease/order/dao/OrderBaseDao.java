package com.gizwits.lease.order.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.order.dto.OrderBaseListDto;
import com.gizwits.lease.order.dto.OrderQueryDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单表 Mapper 接口
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
public interface OrderBaseDao extends BaseMapper<OrderBase> {
    OrderBase findByTradeNo(String tradeNo);


    Map<String, Number> findForStatOrder(@Param("sno") String sno, @Param("date") Date date, @Param("status") List<Integer> status);

    List<OrderBase> findByUserIdAndStatus(@Param("userId") Integer userId, @Param("orderStatus") Integer orderStatus);

    OrderBase findByDeviceIdAndStatus(@Param("deviceId") String deviceId, @Param("orderStatus") Integer orderStatus);

    OrderBase findByDeviceIdAndIdx(@Param("deviceMac") String deviceMac, @Param("Idx") Integer Idx);

    Integer getOrderCount(@Param("sysUserId") Integer sysUserId, @Param("productId") Integer productId, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("status") List<Integer> orderStatus);

    List<OrderBaseListDto> listPage(OrderQueryDto orderQueryDto);

    List<OrderBaseListDto> appListPage(OrderQueryDto orderQueryDto);

    Integer findTotalSize(OrderQueryDto orderQueryDto);

    Integer findAppListTotalSize(OrderQueryDto orderQueryDto);

    List<OrderBase> listReadyForShareBenefitOrder(@Param("lastExecuteTime") Date lastExecuteTime, @Param("sno") String sno);


    Integer countUsingOrderByUserIdAndProductId(@Param("userId") Integer userId, @Param("productId") Integer productId);

    Double appListPaySum(OrderQueryDto orderQueryDto);

    //syh 0830
    Double findTotalAmountByUserIdAndDate(@Param("userId") Integer userId, @Param("queryDate") String queryDate);

    Date earliestOrderTime();

    OrderBase findUsingOrderByUserIdAndProductId(@Param("userId") Integer userId, @Param("productId") Integer productId);

    /**
     * @param orderNo
     * @param refundMoney   需要减少的金额refund=refund-refundMoney
     * @param refundVersion 当前版本号
     * @return
     */
    int addRefundMoney(@Param("orderNo") String orderNo,
                       @Param("refundMoney") BigDecimal refundMoney,
                       @Param("refundVersion") Integer refundVersion);


    int updateAmountByCardDiscount(@Param("orderNo") String orderNo,
                                   @Param("cardId") String cardId,
                                   @Param("cardCode") String cardCode,
                                   @Param("cardDiscount") BigDecimal cardDiscount);

    int updateByRemovingCardDiscount(@Param("orderNo") String orderNo);

    /**
     * 查询设备的最新订单
     *
     * @param orderStatusList 过滤订单状态
     * @param userId          过滤订单用户
     * @param snoList         过滤设备
     * @return
     */
    List<OrderBase> selectDeviceLastOrder(@Param("orderStatusList") List<Integer> orderStatusList, @Param("userId") Integer userId, @Param("snoList") List<String> snoList);

    /**
     * 查询使用人数
     * @param orderStatu
     * @param sno
     * @param time
     * @return
     */
    Integer countPeople(@Param("orderStatu")Integer orderStatu,@Param("sno")String sno,@Param("time")String time);


}