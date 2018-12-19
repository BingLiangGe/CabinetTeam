package com.gizwits.lease.order.job;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.data.job.DeviceDemoSchedule;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.enums.CabinetStatus;
import com.gizwits.lease.enums.DeviceCabinetDoorEnableStatus;
import com.gizwits.lease.order.dao.OrderAbnormalReasonDao;
import com.gizwits.lease.order.service.OrderAbnormalReasonService;
import com.gizwits.lease.report.entity.EntityMap;
import com.gizwits.lease.report.entity.OrderAbnormalReason;
import com.gizwits.lease.utils.CalendarUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.Wrapper;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class FaultWarehouseScheduler {

    private static Logger logger = LoggerFactory.getLogger(FaultWarehouseScheduler.class);

    @Autowired
    private OrderAbnormalReasonDao orderAbnormalReasonDao;

    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

    /**
     * 定时自动设置故障仓
     */
    @Scheduled(cron = "#{cronConfig.getOrderAnalysis()}")
    public void FaultWarehouse(){
        logger.info("定时任务FaultWarehouseScheduler开始执行，时间为："+ DateKit.getTimestampString(new Date()));
        //根据异常订单判断，一天有3个订单异常，则修改为故障仓
        //统计异常订单表order_abnormal_reason,规定时间内每个仓的异常订单数量，大于3，查询device_charge_cabinet_door，若为可用状态则修改表为故障，不可用

        //查询异常订单的sno,idx,counts(异常次数)
        List<EntityMap> list = orderAbnormalReasonDao.countBySno(CalendarUtils.getYesterday());
        if (!ParamUtil.isNullOrEmptyOrZero(list)){
            for (EntityMap entityMap :list) {
                //异常订单大于3(在数sql中做判断),先查询device_charge_cabinet_door，若can_use!=0、status!=1,则修改为故障仓
//                if (entityMap.getCounts()>3){
                    //查询表，判断仓门是否为故障仓
                    EntityWrapper<DeviceChargeCabinetDoor> entityWrapper = new EntityWrapper<>();
                    entityWrapper.eq("sno",entityMap.getSno()).eq("idx",entityMap.getIdx());
                    DeviceChargeCabinetDoor door = deviceChargeCabinetDoorService.selectOne(entityWrapper);
                    if(door.getCanUse() == 0 && door.getStatus() == 1){
                        //是故障仓，跳过
                        continue;
                    }
                    //修改仓门状态
                    DeviceChargeCabinetDoor deviceChargeCabinetDoor = new DeviceChargeCabinetDoor();
                    deviceChargeCabinetDoor.setSno(entityMap.getSno());
                    deviceChargeCabinetDoor.setIdx(entityMap.getIdx());
                    deviceChargeCabinetDoor.setCanUse(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                    deviceChargeCabinetDoor.setStatus(CabinetStatus.ERR.getCode());
                    if(!deviceChargeCabinetDoorService.updateById(deviceChargeCabinetDoor)){
                        logger.info("充电柜故障仓自动设置失败，充电柜序列号为" + entityMap.getSno() + "仓门编号为" + entityMap.getIdx());
                    }
//                }
            }
        }
        logger.info("定时任务FaultWarehouseScheduler执行结束，时间为："+ DateKit.getTimestampString(new Date()));


    }

}
