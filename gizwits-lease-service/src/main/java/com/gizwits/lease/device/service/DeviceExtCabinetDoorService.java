package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.boliwei.BoliweiStateAParam;
import com.gizwits.lease.device.entity.DeviceExtBattery;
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
public interface DeviceExtCabinetDoorService {

    Page<DeviceExtCabinetDoorDto> list(Pageable<DeviceExtCabinetDoorQueryDto> queryDto);
}
