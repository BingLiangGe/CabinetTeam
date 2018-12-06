package com.gizwits.lease.order.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.dao.OrderAbnormalReasonDao;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderAbnormalReasonService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.report.dto.DoorHttpReportDto;
import com.gizwits.lease.report.entity.OrderAbnormalReason;
import com.gizwits.lease.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 异常记录服务实现
 *
 * @author zsy
 */

@Service
public class OrderAbnormalReasonServiceImpl extends ServiceImpl<OrderAbnormalReasonDao, OrderAbnormalReason> implements OrderAbnormalReasonService {

    @Autowired
    private OrderBaseService orderBaseService;

    /**
     * http上报开门失败
     *
     * @param dto
     * @return
     */
    public void failureOpenDoor(DoorHttpReportDto dto) {
        //参数非空校验
        /*if(ObjectUtils.isNullOrEmpty(dto.getOrderNo()) || ObjectUtils.isNullOrEmpty(dto.getCabinetDoors()) || ObjectUtils.isNullOrEmpty(dto.getMac()) ||
                (ObjectUtils.isNullOrEmpty(dto.getAbnormalCode()) || ObjectUtils.isNullOrEmpty(dto.getAbnormalReason())) ){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }*/

        //查询数据库，没有则插入
        EntityWrapper<OrderAbnormalReason> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("order_no", dto.getOrderNo());
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(dto.getOrderNo());
        OrderAbnormalReason report = new OrderAbnormalReason();
        if (ObjectUtils.isNullOrEmpty(selectOne(entityWrapper))) {
            report.setCtime(new Date());
            report.setUtime(new Date());
            report.setOrderNo(dto.getOrderNo());
            report.setType(dto.getType());
            report.setSno(orderBase.getSno());
            report.setMac(dto.getMac());
            report.setIdx(dto.getIdx());
            report.setOrderStatus(orderBase.getOrderStatus());
            if (!insert(report)) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_ABNORMAL_REASON_ERROR);
            }
        } else {
            report.setUtime(new Date());
            report.setType(dto.getType());
            report.setOrderStatus(orderBase.getOrderStatus());
            if (!updateById(report)) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_ABNORMAL_REASON_ERROR);
            }
        }
        //order_status为-2时表示订单异常
        orderBase.setOrderStatus(-2);
        orderBaseService.updateById(orderBase);
    }

}
