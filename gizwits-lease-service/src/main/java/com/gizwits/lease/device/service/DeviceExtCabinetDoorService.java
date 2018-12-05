package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.boliwei.BoliweiStateAParam;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;

import java.util.Date;
import java.util.List;


/**
 * <p>
 * 电池柜门 服务类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
public interface DeviceExtCabinetDoorService extends IService<DeviceExtCabinetDoor> {

    Page<DeviceExtCabinetDoorDto> list(Pageable<DeviceExtCabinetDoorQueryDto> queryDto);

    /**
     * 仓门禁用和启用接口
     *
     * @param deviceExtCabinetDoorDto
     * @return
     */
    boolean setCabinetDoorEnableStatus(DeviceExtCabinetDoorDto deviceExtCabinetDoorDto);

    /**
     * 故障仓列表
     *
     * @param pageable
     * @return
     */
    Page<DeviceExtCabinetDoor> cabinetDoorFaultList(Pageable<DeviceExtCabinetDoorQueryDto> pageable);

    /**
     * 根据柜子sno 和柜子仓门编号获取具体的仓门信息
     * micheal.chen
     *
     * @param cabinetSno
     * @param serial
     * @return
     */
    DeviceExtCabinetDoor getDeviceExtCabinetDoor(String cabinetSno, Integer serial);

    boolean updateDeviceExtCabinetDoor(DeviceExtCabinetDoor deviceExtCabinetDoor);

    BoliweiStateRParam getBoliweiStateRParam(Device device);

    BoliweiStateRParam getBoliweiStateRParam(Device device, int timeMillis);


}
