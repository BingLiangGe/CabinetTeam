package com.gizwits.lease.order.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import com.gizwits.lease.order.entity.OrderExtByTime;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
  * 订单扩展表(按时) Mapper 接口
 * </p>
 *
 * @author syh
 * @since 2017-06-30
 */
public interface OrderChargeByTimeDao extends BaseMapper<OrderChargeByTime> {

    OrderChargeByTime findOrderChargeInfo(@Param("orderNo")String orderNo);

}