package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.JsonUtil;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlDoorStateRParam;
import com.gizwits.lease.boliwei.BoliweiStateAParam;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.dao.DeviceExtCabinetDoorDao;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.BoliweiLockStatus;
import com.gizwits.lease.enums.CabinetStatus;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderDataFlowService;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.refund.service.RefundApplyService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 电池柜门 服务实现类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
@Slf4j
@Service
public class DeviceExtCabinetDoorServiceImpl extends ServiceImpl<DeviceExtCabinetDoorDao, DeviceExtCabinetDoor> implements DeviceExtCabinetDoorService {

    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;
//    @Autowired
//    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private OrderDataFlowService orderDataFlowService;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RefundApplyService refundApplyService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

    @Autowired
    private DeviceExtCabinetDoorDao deviceExtCabinetDoorDao;

    /**
     * 换电柜整柜查询
     *
     * @param queryDto
     * @return
     */
    @Override
    public Page<DeviceExtCabinetDoorDto> list(Pageable<DeviceExtCabinetDoorQueryDto> queryDto) {
        Page<DeviceExtCabinetDoorDto> page = new Page<>();
        BeanUtils.copyProperties(queryDto, page);
        Device device = deviceService.selectById(queryDto.getQuery().getSno());
        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        BoliweiStateRParam boliweiStateRParam = getBoliweiStateRParam(device);
        List<BoliweiStateRParam.Door> doors = boliweiStateRParam.getDoors();
        List<DeviceExtCabinetDoorDto> list = new LinkedList<>();
        int start = (queryDto.getCurrent() - 1) * queryDto.getSize();
        int end = start + queryDto.getSize();
        for (int i = start; i < doors.size() && i < end; i++) {
            BoliweiStateRParam.Door door = doors.get(i);
            String sn = door.getSn();
            if (BoliweiUtil.isBlankOrNull(sn)) {
                sn = null;
            }
            DeviceExtCabinetDoorDto dto = new DeviceExtCabinetDoorDto();
            CabinetStatus cabinetStatus = CabinetStatus.valueOf(door.getStatus().toUpperCase());
            dto.setStatus(cabinetStatus.getCode());
            dto.setCabinetSno(device.getSno());
            dto.setMac(device.getMac());
            dto.setSerial(door.getIndex());
            dto.setBarCode(sn);
            dto.setIsBatteryInside(sn == null ? 0 : 1);
            if (Objects.nonNull(redisService) && Objects.nonNull(device.getMac()) && Objects.nonNull(door.getIndex())) {
                if (door.getIndex() != null) {
                    Integer ctrlType = redisService.getFaultDoorOpConfigRCommand(device.getMac(), door.getIndex());
                    if (Objects.isNull(ctrlType)) {
                        ctrlType = 0;
                    }
                    dto.setCtrlType(ctrlType);
                }

            }
            dto.setPower(door.getEnergy_left() == null ? null : door.getEnergy_left().intValue());
            BoliweiLockStatus dLock = BoliweiLockStatus.getByMassage(door.getD_locker());
            if (dLock != null) dto.setDoorLock(dLock.getCode());
            BoliweiLockStatus bLock = BoliweiLockStatus.getByMassage(door.getB_locker());
            if (bLock != null) dto.setBatteryLock(bLock.getCode());
            list.add(dto);
        }
        page.setRecords(list);
        page.setTotal(doors.size());

        return page;
    }

    /**
     * 设置仓门启用和禁用
     *
     * @param deviceExtCabinetDoorDto
     * @return
     */
    @Override
    public boolean setCabinetDoorEnableStatus(DeviceExtCabinetDoorDto deviceExtCabinetDoorDto) {

        String cabinetMac = deviceExtCabinetDoorDto.getMac();
        Device deviceCabinet = deviceService.getDeviceByMac(cabinetMac);

        if (DeviceStatus.OFFLINE.getCode().equals(deviceCabinet.getOnlineStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }

        BoliweiCtrlDoorStateRParam ctrlDoorStateRParam = new BoliweiCtrlDoorStateRParam();
        ctrlDoorStateRParam.setCfg_type(BoliweiCtrlDoorStateRParam.CFG_TYPE);
        ctrlDoorStateRParam.setTs(Long.toString(System.currentTimeMillis()));
        ctrlDoorStateRParam.setCtrl_type(deviceExtCabinetDoorDto.getCtrlType());

        ctrlDoorStateRParam.setDoors(deviceExtCabinetDoorDto.getDoors());
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CONFIG_A);
        String encryptdatarParamStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, JSONObject.toJSONString(ctrlDoorStateRParam));
        protocol.setVer("1.00");
        protocol.setCrypt_conent(encryptdatarParamStr);

//        String paramJson = AesCBCEncryptUtils.decrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, encryptdatarParamStr);
//        JsonObject jsonObject = JsonUtil.getJsonObject(paramJson);
//        BoliweiCtrlDoorStateRParam doorStateRParam = (BoliweiCtrlDoorStateRParam)JSONObject.parseObject(jsonObject.toString(), BoliweiCtrlDoorStateRParam.class);

        String data = JSONObject.toJSONString(protocol);
        boolean flag = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, deviceCabinet.getGizDid(), data);

//        boolean getFlag=false;
        for (int i = 0; i < 10; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            Integer EnableStatus = redisService.getFaultDoorOpConfigRCommand(cabinetMac, ctrlDoorStateRParam.getDoors().get(0).getIdx());
            if (deviceExtCabinetDoorDto.getCtrlType() == EnableStatus) {
                break;
            } else {
                continue;
            }
        }

        return flag;

    }

    @Override
    public Page<DeviceExtCabinetDoor> cabinetDoorFaultList(Pageable<DeviceExtCabinetDoorQueryDto> pageable) {
        DeviceExtCabinetDoorQueryDto queryDto = pageable.getQuery();

        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        queryDto.setBegin(pageable.getOffsetCurrent());
        queryDto.setSize(pageable.getSize());
        queryDto.setDoorEnable(BoliweiCtrlDoorStateRParam.CTRL_TYPE_DISABLE);
        List<DeviceExtCabinetDoor> list = deviceExtCabinetDoorDao.listPage(queryDto);
        if (ParamUtil.isNullOrEmptyOrZero(list)) {
            return new Page<>();
        }

        Page<DeviceExtCabinetDoor> result = new Page<>();
        result.setRecords(list);
        result.setCurrent(pageable.getCurrent());
        result.setSize(pageable.getSize());
        result.setTotal(deviceExtCabinetDoorDao.findTotalSize());

        return result;
    }

    @Override
    public DeviceExtCabinetDoor getDeviceExtCabinetDoor(String cabinetMac, Integer serial) {
        EntityWrapper<DeviceExtCabinetDoor> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("mac", cabinetMac).eq("serial", serial);
        DeviceExtCabinetDoor deviceExtCabinetDoor = selectOne(entityWrapper);
        return deviceExtCabinetDoor;
    }

    @Override
    public boolean updateDeviceExtCabinetDoor(DeviceExtCabinetDoor deviceExtCabinetDoor) {
        EntityWrapper<DeviceExtCabinetDoor> entityWrapper = new EntityWrapper<DeviceExtCabinetDoor>();
        entityWrapper.eq("mac", deviceExtCabinetDoor.getMac()).eq("serial", deviceExtCabinetDoor.getSerial());
        boolean flag = update(deviceExtCabinetDoor, entityWrapper);
        return flag;
    }

    @Override
    public BoliweiStateRParam getBoliweiStateRParam(Device device) {
        int timeMillis = 10000;//缓存时间 // 在10秒内再次请求的话，直接用缓存里的数据
        return getBoliweiStateRParam(device, timeMillis);
    }

    @Override
    public BoliweiStateRParam getBoliweiStateRParam(Device device, int timeMillis) {
        JSONObject doorsJson = redisService.getDoors(device.getMac());
        BoliweiStateRParam boliweiStateRParam = null;
        if (isGetFromCache(timeMillis, doorsJson)) {
            boliweiStateRParam = JSONObject.toJavaObject(doorsJson, BoliweiStateRParam.class);
        }
        if ((null == boliweiStateRParam) || CollectionUtils.isEmpty(boliweiStateRParam.getDoors())) {
            boliweiStateRParam = getDoorsFromCloud(device);
        }
        return boliweiStateRParam;
    }

    private boolean isGetFromCache(int timeMillis, JSONObject doorsJson) {
        if (null == doorsJson) {
            return false;
        }
        if (System.currentTimeMillis() - doorsJson.getDate("status_time").getTime() < timeMillis) {
            return true;
        }
        return false;
    }

    private BoliweiStateRParam getDoorsFromCloud(Device device) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_STATE_AC);
        long sendTime = System.currentTimeMillis();
        protocol.setTs(Long.toString(sendTime));
        String data = JSONObject.toJSONString(protocol);
        log.info("【博力威】给设备{}发送{},查询整柜情况", device.getMac(), data);
        if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data)) {
            log.info("【博力威】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
        }
        for (int i = 0; i < 50; i++) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            JSONObject doorsJson = redisService.getDoors(device.getMac());
            if (doorsJson == null) {
                continue;
            }
            Date status_time = doorsJson.getDate("status_time");
            if (status_time == null || status_time.getTime() < sendTime) {
                continue;
            }
            return JSONObject.toJavaObject(doorsJson, BoliweiStateRParam.class);
        }

        LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_TIMEOUT);
        return null;
    }

}
