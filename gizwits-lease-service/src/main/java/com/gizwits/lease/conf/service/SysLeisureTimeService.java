package com.gizwits.lease.conf.service;


import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.conf.entity.SysLeisureTime;
import com.gizwits.lease.device.entity.DeviceAlarm;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.vo.DeviceAlarmListVo;
import com.gizwits.lease.product.entity.ProductDataPoint;

import java.util.List;

/**
 * <p>
 * 配置闲时时间
 * </p>
 *
 * @author yinhui
 * @since 2017-07-15
 */
public interface SysLeisureTimeService extends IService<SysLeisureTime> {

    /**
     * 取配置时间
     * @return
     */
    SysLeisureTime getSysLeisureTime();

}
