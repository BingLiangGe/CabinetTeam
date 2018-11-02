package com.gizwits.lease.order.dao;

import com.gizwits.lease.order.dto.OrderExtCabinetDto;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
  * 订单的电池柜扩展信息 Mapper 接口
 * </p>
 *
 * @author 
 * @since 2018-04-24
 */
public interface OrderExtCabinetDao extends BaseMapper<OrderExtCabinet> {

    OrderExtCabinetDto selectLastOrderByBatteryBarCode(@Param("sn") String sn);

}