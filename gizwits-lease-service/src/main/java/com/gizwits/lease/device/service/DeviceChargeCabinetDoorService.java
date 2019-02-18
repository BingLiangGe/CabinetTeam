package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;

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

    void updateDoorFinshInfo(String deviceSno, Integer idx, Integer canUse, Integer tm); //订单完成，仓门打开成功，则更新数据信息
    //syh-ver1023
    Integer getEmptyDoorsBySno(String deviceSno);

    /**
     * 获取充电柜使用中总数
     * @param deviceSno
     * @return
     */
    Integer getUsingDoorsBySno(String deviceSno);
    Integer getCountDoorsBySno(String deviceSno);

    /**
     *
     *  修改仓门状态
     * @param sno
     * @param canUse
     * @return
     */
    boolean updateDoor(String sno, Integer canUse, Integer idx);

    Page<DeviceCabinetDoorDto> doorPage(Pageable<DeviceCabinetDoorQueryDto> pageable);
}
