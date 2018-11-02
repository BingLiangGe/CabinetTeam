package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;

import java.util.List;


/**
 * <p>
 * 设备表 服务类
 * </p>
 *
 * @author syh 充电柜整柜信息服务
 * @since 2017-07-11
 */
public interface DeviceChargeCabinetDoorService extends IService<DeviceChargeCabinetDoor> {

    DeviceChargeCabinetDoor getInfoBySnoAndIdx(String deviceSno,Integer idx);

    List<DeviceChargeCabinetDoor> getAllDoorsInfo(String deviceSno); //获取所有柜子详情

    void updateDoorCanuseStatus(String deviceSno, Integer idx, Integer canUse); //更新是否能使用状态

    //syh-ver1023
    Integer getEmptyDoorsBySno(String deviceSno);

}
