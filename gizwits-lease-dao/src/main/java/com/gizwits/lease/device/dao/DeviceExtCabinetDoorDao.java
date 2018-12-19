package com.gizwits.lease.device.dao;


import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;

import java.util.List;

/**
 * <p>
  * 电池柜门 Mapper 接口
 * </p>
 *
 * @author micheal
 * @since 2018-10-25
 */
public interface DeviceExtCabinetDoorDao extends BaseMapper<DeviceExtCabinetDoor> {

    List<DeviceExtCabinetDoor> listPage(DeviceExtCabinetDoorQueryDto queryDto);

    int findTotalSize();

}