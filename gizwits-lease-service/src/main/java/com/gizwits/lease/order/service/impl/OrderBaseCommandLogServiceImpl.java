package com.gizwits.lease.order.service.impl;

import com.gizwits.lease.order.entity.OrderBaseCommandLog;
import com.gizwits.lease.order.dao.OrderBaseCommandLogDao;
import com.gizwits.lease.order.service.OrderBaseCommandLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.BoliweiUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <p>
 * 订单表command，用户操作日志 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-04-01
 */
@Service
@Slf4j
public class OrderBaseCommandLogServiceImpl extends ServiceImpl<OrderBaseCommandLogDao, OrderBaseCommandLog> implements OrderBaseCommandLogService {


    /**
     * 创建操作日志
     *
     * @param orderNo     订单号
     * @param type        上报类型 借/还 操作   1 充电  2 取电
     * @param cabinetMac  柜子Mac
     * @param cabinetDoor 仓门
     * @param errCode     错误码
     * @param message     错误内容
     * @param dataInfo    原始数据
     */
    @Override
    public void savaCommandLog(String orderNo, Integer type, String cabinetMac, Integer cabinetDoor, String errCode, String message, String dataInfo) {
        OrderBaseCommandLog commandLog = new OrderBaseCommandLog();
        commandLog.setCtime(new Date());
        //log.error("订单长度：{}",orderNo.length());
        if (orderNo.length() > 19) {
            orderNo = BoliweiUtil.parseCtrlNumber(orderNo);
        }
        commandLog.setOrderNo(orderNo);
        commandLog.setCabinetMac(cabinetMac);
        commandLog.setCabinetDoor(cabinetDoor);
        commandLog.setType(type);
        commandLog.setErrCode(errCode);
        commandLog.setMessage(message);
        commandLog.setDataInfo(dataInfo);
        insert(commandLog);
    }
}
