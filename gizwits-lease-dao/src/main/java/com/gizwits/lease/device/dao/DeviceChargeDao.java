package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.dto.DeviceDistanceDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetQueryDto;
import com.gizwits.lease.device.entity.dto.DevicePositionQueryDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 设备表 Mapper 接口
 * </p>
 *
 * @author syh
 * @since 2017-07-11
 */
public interface DeviceChargeDao extends BaseMapper<DeviceCharge> {

}