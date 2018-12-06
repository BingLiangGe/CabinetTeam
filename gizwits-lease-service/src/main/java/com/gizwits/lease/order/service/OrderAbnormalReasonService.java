package com.gizwits.lease.order.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.report.dto.DoorHttpReportDto;
import com.gizwits.lease.report.entity.OrderAbnormalReason;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单异常记录 interf
 *
 * @author zsy
 */
public interface OrderAbnormalReasonService extends IService<OrderAbnormalReason> {


    /**
     * 异常订单上报接口
     */
    void failureOpenDoor(DoorHttpReportDto dto);


}
