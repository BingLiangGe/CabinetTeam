package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUpdateDto;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.DeviceActiveStatusType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 电池 服务实现类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
@Slf4j
@Service
public class DeviceExtBatteryServiceImpl extends ServiceImpl<DeviceExtBatteryDao, DeviceExtBattery> implements DeviceExtBatteryService {

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private RedisService redisService;

    @Override
    public Page<DeviceExtBatteryDto> list(Pageable<DeviceExtBatteryQueryDto> queryDtoPageable) {
        DeviceExtBatteryQueryDto query = queryDtoPageable.getQuery();
        if ("location".equals(query.getSearch()) && StringUtils.isNotBlank(query.getKeyword())) {
            String[] split = query.getKeyword().split(",");
            if (split.length == 2) {
                query.setLongitude(split[0]);
                query.setLatitude(split[1]);
            }
        }
        int count = deviceExtBatteryDao.countList(query);
        List<DeviceExtBatteryDto> dtoList = deviceExtBatteryDao.list(query, queryDtoPageable.getOffset(), queryDtoPageable.getLimit());
        if (count>0){
            dtoList.forEach(item->{
                JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, item.getMac());
                if (status != null && status.containsKey("battery_soc")) {
                    item.setPower(status.getInteger("battery_soc"));
                }
                item.setActivateStatusDesc(DeviceActiveStatusType.getName(item.getActivateStatus()));
            });
        }
        return PageUtil.buildPageData(queryDtoPageable,
                count > 0 ? dtoList : null,
                count);
    }

    @Override
    public DeviceExtBatteryDto detail(String sno) {
        DeviceExtBatteryDto dto = deviceExtBatteryDao.detail(sno);
        DeviceAddressModel model =
                DeviceControlAPI.getDeviceGpsStandardProtocol(SpecialProduct.BOLIWEI_BATTERY_PK, dto.getGizDid());
        if (model != null && model.getLongitude() != null && model.getLatitude() != null &&
                model.getLongitude().compareTo(BigDecimal.ZERO) > 0 &&
                model.getLatitude().compareTo(BigDecimal.ZERO) > 0 &&
                (dto.getLongitude() == null || dto.getLatitude() == null ||
                        model.getLongitude().compareTo(dto.getLongitude()) != 0 ||
                        model.getLatitude().compareTo(dto.getLatitude()) != 0)) {
            dto.setLongitude(model.getLongitude());
            dto.setLatitude(model.getLatitude());

            Device forUpdate = new Device();
            forUpdate.setSno(dto.getSno());
            forUpdate.setLongitude(model.getLongitude());
            forUpdate.setLatitude(model.getLatitude());
            forUpdate.setUtime(new Date());
            deviceService.updateById(forUpdate);
        }
        return dto;
    }

    @Override
    public int update(DeviceExtBatteryUpdateDto updateDto) {
        Device forUpdateDevice = new Device();
        forUpdateDevice.setMac(updateDto.getMac());
        forUpdateDevice.setName(updateDto.getBarCode());
        forUpdateDevice.setSno(updateDto.getSno());
        forUpdateDevice.setUtime(new Date());

        if (deviceDao.updateById(forUpdateDevice) < 0) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        DeviceExtBattery forUpdateBattery = new DeviceExtBattery();
        forUpdateBattery.setSno(updateDto.getSno());
        forUpdateBattery.setBarCode(updateDto.getBarCode());
        forUpdateBattery.setUtime(forUpdateDevice.getUtime());

        deviceExtBatteryDao.updateById(forUpdateBattery);
        return 1;
    }

    @Override
    public DeviceExtBattery saveBarCode(String barCode) {
        if (BoliweiUtil.isBlankOrNull(barCode)) {
            log.warn("battery bar_code is wrong: " + barCode);
            return null;
        }
        DeviceExtBattery battery = new DeviceExtBattery();
        battery.setSno(deviceService.getSno());
        battery.setBarCode(barCode);
        log.info("insert new battery bar_code {} sno {}", battery.getBarCode(), battery.getSno());
        insert(battery);
        return battery;
    }
}
