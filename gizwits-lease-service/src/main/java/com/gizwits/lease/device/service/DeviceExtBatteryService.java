package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUpdateDto;

/**
 * <p>
 * 电池 服务类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
public interface DeviceExtBatteryService extends IService<DeviceExtBattery> {

    Page<DeviceExtBatteryDto> list(Pageable<DeviceExtBatteryQueryDto> queryDtoPageable);

    DeviceExtBatteryDto detail(String sno);

    int update(DeviceExtBatteryUpdateDto updateDto);

    DeviceExtBattery saveBarCode(String barCode);
}
