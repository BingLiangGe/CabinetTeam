package com.gizwits.lease.device.service.impl;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.device.dao.DeviceChargeCabinetDoorDao;
import com.gizwits.lease.device.dao.DeviceChargeDao;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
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
        deviceChargeCabinetDoorDao.updateCanuseStatus(deviceSno,idx,canUse);

    }

    //syh-ver1023
    @Override
    public Integer getEmptyDoorsBySno(String deviceSno) {

        EntityWrapper<DeviceChargeCabinetDoor> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", deviceSno).eq("can_use", 1).eq("status", 0);
        return selectCount(entityWrapper);
    }


}
