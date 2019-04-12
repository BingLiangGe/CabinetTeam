package com.gizwits.lease.order.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCtrlACParam;
import com.gizwits.lease.boliwei.BoliweiCtrlAParam;
import com.gizwits.lease.boliwei.BoliweiHeartACParam;
import com.gizwits.lease.boliwei.BoliweiHeartAParam;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceLaunchAreaDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.ProductServiceModeService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.GeoUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.geom.Rectangle2D;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 电池柜详细信息 服务实现类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-17
 */
@Service
public class DeviceExtCabinetServiceImpl implements DeviceExtCabinetService {

    private static final Logger logger = LoggerFactory.getLogger(DeviceExtCabinetServiceImpl.class);

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private DeviceLaunchAreaDao deviceLaunchAreaDao;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ProductServiceModeService productServiceModeService;

    @Autowired
    private DeviceService deviceService;

    //syh-ver1023
    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

    @Autowired
    private RedisService redisService;

    @Override
    public Page<DeviceExtCabinetDto> list(Pageable<DeviceExtCabinetQueryDto> queryDto) {
        int count = deviceDao.countCabinetList(queryDto.getQuery());
        List<DeviceExtCabinetDto> cabinetDtos = deviceDao.getCabinetList(queryDto.getQuery(), queryDto.getOffset(), queryDto.getLimit());
        if (count > 0) {
            cabinetDtos.forEach(this::resolveCabinetInfo);
        }
        return PageUtil.buildPageData(queryDto,
                count > 0 ? cabinetDtos : null,
                count);
    }

    @Override
    public DeviceExtCabinetDto get(String sno) {
        DeviceExtCabinetDto dto = deviceDao.getCabinet(sno);
        if (dto == null) {
            //设备sno未找到，需要更新设备sno
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DEVICEEXTCABINET_SNO_NOT_EXIST);
        }
        return resolveCabinetInfo(dto);
    }

    private DeviceExtCabinetDto resolveCabinetInfo(DeviceExtCabinetDto dto) {

        String region = dto.getProvince();
        if (!ParamUtil.isNullOrEmptyOrZero(dto.getCity())) {
            region += "/" + dto.getCity();
            if (!ParamUtil.isNullOrEmptyOrZero(dto.getArea())) {
                region += "/" + dto.getArea();
            }
        }
        dto.setRegion(region);
        JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, dto.getMac());
        if (status != null) {
            BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
            dto.setBatterys(heartAParam.getBat_sum());
            dto.setBorrowAvail(heartAParam.getBorrow_avail());
            dto.setRepayAvail(heartAParam.getRemand_avail());
            dto.setExchangeAvail(heartAParam.getExchange_avail() != null && heartAParam.getExchange_avail() > 0);
        }
        return dto;
    }

    @Override
    public int update(DeviceExtCabinetUpdateDto updateDto) {
//        ChinaArea[] chinaAreas = extractChinaAreas(updateDto);
        SysUser sysUser = sysUserService.getCurrentUser();
        Device device = deviceDao.selectById(updateDto.getSno());
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        DeviceLaunchArea deviceLaunchArea = device.getLaunchAreaId() != null ? deviceLaunchAreaDao.selectById(device.getLaunchAreaId()) : null;
        if (deviceLaunchArea == null) { // impossible
            deviceLaunchArea = AreaUtil.createDeviceLaunchAreaBy(device.getName(), updateDto, sysUser);
        }

        Device updateDev = new Device();
        updateDev.setSno(device.getSno());
        if (StringUtils.isNotBlank(updateDto.getName())) {
            updateDev.setName(updateDto.getName().trim());
        }

        if (deviceLaunchArea.getId() == null) {
            // not exists
            deviceLaunchArea.setLatitude(updateDto.getLatitude());
            deviceLaunchArea.setLongitude(updateDto.getLongitude());
            deviceLaunchAreaDao.insert(deviceLaunchArea);
            updateDev.setLaunchAreaId(deviceLaunchArea.getId());
            updateDev.setLaunchAreaName(deviceLaunchArea.getName());
            logger.warn("sno={} which DeviceLaunchArea is null,add new one.launchAreaId={}", device.getSno(), deviceLaunchArea.getId());
        } else {
            deviceLaunchArea.setAddress(updateDto.getAddress());
            deviceLaunchArea.setProvince(updateDto.getProvince());
            deviceLaunchArea.setCity(updateDto.getCity());
            deviceLaunchArea.setArea(updateDto.getArea());
            if (updateDto.getAddress() != null) {
                deviceLaunchArea.setAddress(updateDto.getAddress());
            }
            deviceLaunchAreaDao.updateById(deviceLaunchArea);
        }

        if (updateDto.getLongitude() != null && updateDto.getLatitude() != null) {
            updateDev.setLongitude(new BigDecimal(updateDto.getLongitude()));
            updateDev.setLatitude(new BigDecimal(updateDto.getLatitude()));
        } else if (device.getLatitude() == null && device.getLongitude() == null) {
            updateDev.setLatitude(new BigDecimal(deviceLaunchArea.getLatitude()));
            updateDev.setLongitude(new BigDecimal(deviceLaunchArea.getLongitude()));
        }
        if (updateDto.getShowInClient() != null) {
            updateDev.setShowInClient(updateDto.getShowInClient());
        }
        updateDev.setUtime(new Date());

        updateDev.setPriceCharge(updateDto.getPriceCharge());
        updateDev.setPriceStorage(updateDto.getPriceStorage());

        deviceDao.updateById(updateDev);

        return 1;
    }

    @Override
    public List<DeviceExtCabinetPositionDto> findByPosition(DevicePositionQueryDto queryDto) {
        if (queryDto.getRadius() == null && queryDto.getRectangle() == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ILLEGAL_PARAMETERS);
        }
        if (queryDto.getRectangle() == null) {
            Rectangle2D rectangle = GeoUtil.rectangle(queryDto.getLatitude(), queryDto.getLongitude(), queryDto.getRadius());
            queryDto.setRectangle(new DevicePositionQueryRectangleDto());
            queryDto.getRectangle().setX1(rectangle.getMinX());
            queryDto.getRectangle().setX2(rectangle.getMaxX());
            queryDto.getRectangle().setY1(rectangle.getMinY());
            queryDto.getRectangle().setY2(rectangle.getMaxY());
        }
        queryDto.setType(DeviceType.CABINET.getType());
        List<DeviceDistanceDto> deviceDistanceDtos = deviceDao.selectByPosition(queryDto);
        return expandToDeviceExtCabinetPosition(deviceDistanceDtos);
    }

    @Override
    public DeviceExtCabinetDto getForApp(String sno) {
        DeviceExtCabinetDto dto = get(sno);
        //获取电池柜的缓存数据
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, dto.getMac());
        if (!ParamUtil.isNullOrEmptyOrZero(jsonObject)) {
            BoliweiHeartAParam param = JSONObject.parseObject(jsonObject.toJSONString(), BoliweiHeartAParam.class);
            dto.setBorrowAvail(param.getBorrow_avail());
            dto.setRepayAvail(param.getRemand_avail());
            dto.setExchangeAvail(param.getExchange_avail() != null && param.getExchange_avail() > 0);
        }
        // 博力威所有设备都用一个收费模式
        ProductServiceMode serviceMode = productServiceModeService.getProductServiceModeByProductId(dto.getProductId());
        ProductServiceDetailForDeviceDto serviceDetailDto = deviceService.resolveServiceMode(serviceMode.getId());
        dto.setServiceMode(Collections.singletonList(serviceDetailDto));
        return dto;
    }

    @Override
    public DeviceExtCabinetDto getForCharge(String sno) {
        DeviceExtCabinetDto dto = get(sno);
        //获取充电柜的缓存数据
        JSONObject jsonObject = null;//redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, dto.getMac());
        if (!ParamUtil.isNullOrEmptyOrZero(jsonObject)) {
            logger.info(jsonObject.toJSONString());
            BoliweiHeartACParam param = JSONObject.parseObject(jsonObject.toJSONString(), BoliweiHeartACParam.class);
            dto.setUsing(param.getUsing());
            dto.setEmpty(param.getEmpty());
            dto.setDoors(param.getDoors());
            //syh 注释掉
            // dto.setExchangeAvail(param.getExchange_avail() != null && param.getExchange_avail() > 0);
        }else{
            //否则从数据中查询
            dto.setEmpty(deviceChargeCabinetDoorService.getEmptyDoorsBySno(sno));
            dto.setUsing(deviceChargeCabinetDoorService.getUsingDoorsBySno(sno));
            dto.setDoors(deviceChargeCabinetDoorService.getCountDoorsBySno(sno));
        }
        // 充电柜收费模式
        ProductServiceMode serviceMode = productServiceModeService.getProductServiceModeByProductId(dto.getProductId());
        Integer serviceId = SysConfigUtils.get(CommonSystemConfig.class).getChargeServiceModeId();
        ProductServiceDetailForDeviceDto serviceDetailDto = deviceService.resolveServiceMode(serviceId);
        dto.setServiceMode(Collections.singletonList(serviceDetailDto));



        return dto;
    }


    private List<DeviceExtCabinetPositionDto> expandToDeviceExtCabinetPosition(List<DeviceDistanceDto> distanceDtos) {
        if (ObjectUtils.isNullOrEmpty(distanceDtos)) {
            return (List) distanceDtos;
        }
        DeviceExtCabinetQueryDto queryDto = new DeviceExtCabinetQueryDto();
        queryDto.setSnos(distanceDtos.stream().map(DeviceBaseDto::getSno).collect(Collectors.toList()));
        List<DeviceExtCabinetDto> cabinetDtos = deviceDao.getCabinetList(queryDto, 0, distanceDtos.size());

        List<DeviceExtCabinetPositionDto> cabinetPositionDtos = new ArrayList<>(distanceDtos.size());
        Map<String, DeviceExtCabinetDto> cabinetDtoMap = cabinetDtos.stream().collect(Collectors.toMap(DeviceExtCabinetDto::getSno, item -> item));

        for (DeviceDistanceDto item : distanceDtos) {
            DeviceExtCabinetPositionDto positionDto = new DeviceExtCabinetPositionDto();
            BeanUtils.copyProperties(item, positionDto);

            DeviceExtCabinetDto cabinetDto = cabinetDtoMap != null ? cabinetDtoMap.get(positionDto.getSno()) : null;

            if (cabinetDto != null) {
                resolveCabinetInfo(cabinetDto);
                BeanUtils.copyProperties(cabinetDto, positionDto);
            }
            positionDto.setEmpty(deviceChargeCabinetDoorService.getEmptyDoorsBySno(positionDto.getSno()));
            cabinetPositionDtos.add(positionDto);
        }

        return cabinetPositionDtos;
    }

    /*syh 备注 检查柜子是否可用,这个充电柜需要另外写*/
    @Override
    public void checkAvail(String mac, String ctrlType) {
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac);
        if (jsonObject != null) {
            BoliweiHeartAParam param = jsonObject.toJavaObject(BoliweiHeartAParam.class);
            if (param != null) {
                switch (ctrlType) {
                    case BoliweiCtrlAParam.CTRL_TYPE_BORROW:
                        if (param.getBorrow_avail() == null || param.getBorrow_avail() < 1) {
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_BATTERY);
                        }
                        break;
                    case BoliweiCtrlAParam.CTRL_TYPE_REMAND:
                        if (param.getRemand_avail() == null || param.getRemand_avail() < 1) {
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_TOW_DOOR);
                        }
                        break;
                    case BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE:
                        if (param.getExchange_avail() == null || param.getExchange_avail() < 1) {
                            if (param.getBorrow_avail() == null || param.getBorrow_avail() < 1) {
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_BATTERY);
                            } else {
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DOOR);
                            }
                        }
                        break;
                }
                return;
            }
        }
        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_STATUS);
    }

    /*syh 充电柜检查柜子是否可用*/
    @Override
    public void checkAvailCharge(String mac, String ctrlType) {
        JSONObject jsonObject = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac);
        if (jsonObject != null) {
            BoliweiHeartACParam param = jsonObject.toJavaObject(BoliweiHeartACParam.class);
            if (param != null) {
                switch (ctrlType) {
                    case BoliweiCtrlACParam.CTRL_TYPE_CHARGE:
                        if (param.getEmpty() == null || param.getEmpty() < 1) {
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DOORS_EMPTY);
                        }
                        break;
                        /*
                    case BoliweiCtrlAParam.CTRL_TYPE_REMAND:
                        if (param.getRemand_avail() == null || param.getRemand_avail() < 1) {
                            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_TOW_DOOR);
                        }
                        break;
                    case BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE:
                        if (param.getExchange_avail() == null || param.getExchange_avail() < 1) {
                            if (param.getBorrow_avail() == null || param.getBorrow_avail() < 1) {
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_BATTERY);
                            } else {
                                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DOOR);
                            }
                        }
                        break;
                        */
                }
                return;
            }
        }
        LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_STATUS);
    }

   /* private ChinaArea[] extractChinaAreas(DeviceExtCabinetUpdateDto updateDto) {
        Integer[] areas = new Integer[]{updateDto.getProvince(), updateDto.getCity(), updateDto.getArea()};
        ChinaArea[] chinaAreas = new ChinaArea[3];

        for (int i = 0; i < areas.length; i++) {
            EntityWrapper<ChinaArea> wrapper = new EntityWrapper<>();
            wrapper.eq("code", areas[i]);
            chinaAreas[i] = chinaAreaDao.selectList(wrapper).stream().findFirst().orElse(null);
            if (chinaAreas[i] == null) {
                LeaseException.throwSystemException(LeaseExceEnums.GOVERNMENT_AREA_ERROR);
            }
        }

        return chinaAreas;
    }*/
}
