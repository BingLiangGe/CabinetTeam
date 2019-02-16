package com.gizwits.lease.device.service.impl;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.dao.DeviceChargeCabinetDoorDao;
import com.gizwits.lease.device.dao.DeviceChargeDao;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.util.PageUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 设备表 服务实现类
 * </p>
 *
 * @author syh
 * @since 2017-07-11
 */
@Service
public class DeviceChargeCabinetDoorServiceImpl extends ServiceImpl<DeviceChargeCabinetDoorDao, DeviceChargeCabinetDoor> implements DeviceChargeCabinetDoorService {

    protected static Logger logger = LoggerFactory.getLogger("DEVICE_CHARGE_LOGGER");


    @Autowired
    DeviceChargeCabinetDoorDao deviceChargeCabinetDoorDao;

    @Override
    public DeviceChargeCabinetDoor getInfoBySnoAndIdx(String deviceSno, Integer idx) {


        EntityWrapper<DeviceChargeCabinetDoor> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", deviceSno).eq("idx", idx);

        return selectOne(entityWrapper);
    }

    @Override
    public List<DeviceChargeCabinetDoor> getAllDoorsInfo(String deviceSno) {

        EntityWrapper<DeviceChargeCabinetDoor> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", deviceSno);
        return selectList(entityWrapper);
    }

    @Override
    public void updateDoorCanuseStatus(String deviceSno, Integer idx, Integer canUse) {
        deviceChargeCabinetDoorDao.updateCanuseStatus(deviceSno, idx, canUse);

    }

    /**
     * 订单完成，仓门打开成功，则更新数据信息
     *
     * @param deviceSno
     * @param idx
     * @param canUse
     * @param tm
     */
    @Override
    public void updateDoorFinshInfo(String deviceSno, Integer idx, Integer canUse, Integer tm) {
        deviceChargeCabinetDoorDao.updateDoorFinshInfo(deviceSno, idx, canUse, tm);

    }
    //syh-ver1023

    /**
     * 获取充电柜总数量
     * @param deviceSno
     * @return
     */
    @Override
    public Integer getEmptyDoorsBySno(String deviceSno) {

        EntityWrapper<DeviceChargeCabinetDoor> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", deviceSno).eq("can_use", 1).eq("status", 0);
        return selectCount(entityWrapper);
    }

    @Override
    public Integer getUsingDoorsBySno(String deviceSno) {
        return deviceChargeCabinetDoorDao.getCabinetDoorUsingCount(deviceSno);
    }
    @Override
    public Integer getCountDoorsBySno(String deviceSno) {
        return deviceChargeCabinetDoorDao.getCabinetDoorCount(deviceSno);
    }

    @Override
    public boolean updateDoor(String sno, Integer canUse, Integer idx) {
        DeviceChargeCabinetDoor door = new DeviceChargeCabinetDoor();
        door.setSno(sno);
        door.setCanUse(canUse);
        door.setIdx(idx);
        int i = deviceChargeCabinetDoorDao.updateCanuseStatus(sno, idx, canUse);
        return i > 0 ? true : false;
    }

    @Override
    public Page<DeviceCabinetDoorDto> doorPage(Pageable<DeviceCabinetDoorQueryDto> pageable) {
        List<DeviceCabinetDoorDto> deviceCabinetDoorDtos = deviceChargeCabinetDoorDao.doorPage(pageable, pageable.getQuery());
        return PageUtil.buildPageData(pageable, deviceCabinetDoorDtos, pageable.getTotal());
    }
}
