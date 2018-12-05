package com.gizwits.lease.device.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.vo.BatchDevicePageDto;
import com.gizwits.lease.device.vo.BatchDeviceWebSocketVo;
import com.gizwits.lease.device.vo.DevicePageDto;
import com.gizwits.lease.device.vo.DeviceWebSocketVo;
import com.gizwits.lease.manager.dto.OperatorAllotDeviceDto;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import com.gizwits.lease.product.entity.Product;

import java.util.List;


/**
 * <p>
 * 设备表 服务类
 * </p>
 *
 * @author syh 充电柜信息服务
 * @since 2017-07-11
 */
public interface DeviceChargeService extends IService<DeviceCharge> {


    /*syh 获取充电柜的状态device_charge表*/
    DeviceCharge getDeviceChargeInfoBySno(String deviceSno);

    /**
     * 更新充电柜忙状态
     *
     * @param deviceSno
     * @param workStaus
     * @return
     */
    DeviceCharge upDeviceChargeWorkStatusBySnoTo(String deviceSno, Integer workStaus);
}
