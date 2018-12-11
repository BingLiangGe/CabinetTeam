package com.gizwits.lease.order.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.report.entity.EntityMap;
import com.gizwits.lease.report.entity.OrderAbnormalReason;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * 订单异常记录表 mapper 接口
 * @author zsy
 */
public interface OrderAbnormalReasonDao extends BaseMapper<OrderAbnormalReason> {

    /**
     *
     * @return COUNT(idx), idx
     */
    List<EntityMap> countBySno(@Param("date") Date date);

}
