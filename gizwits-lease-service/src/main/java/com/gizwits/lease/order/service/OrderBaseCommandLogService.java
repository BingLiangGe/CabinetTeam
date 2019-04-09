package com.gizwits.lease.order.service;

import com.gizwits.lease.order.entity.OrderBaseCommandLog;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 订单表command，用户操作日志 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-04-01
 */
public interface OrderBaseCommandLogService extends IService<OrderBaseCommandLog> {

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
    void savaCommandLog(String orderNo, Integer type, String cabinetMac, Integer cabinetDoor, String errCode, String message, String dataInfo);
}
