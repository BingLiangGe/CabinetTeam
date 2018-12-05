package com.gizwits.lease.device.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.CommonEventPublisherUtils;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.QueryResolverUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleDetailDevice;
import com.gizwits.lease.benefit.service.ShareBenefitRuleDetailDeviceService;
import com.gizwits.lease.benefit.service.ShareBenefitSheetService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.dao.DeviceChargeDao;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.*;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.*;
import com.gizwits.lease.device.vo.*;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.event.BindGizwitsDeviceEvent;
import com.gizwits.lease.event.DeviceLocationEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.install.entity.InstallFeeRule;
import com.gizwits.lease.install.service.InstallFeeRuleService;
import com.gizwits.lease.manager.dto.OperatorAllotDeviceDto;
import com.gizwits.lease.manager.dto.OperatorExtDto;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Manufacturer;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.ManufacturerService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.model.MapDataEntity;
import com.gizwits.lease.operator.entity.OperatorExt;
import com.gizwits.lease.operator.service.OperatorExtService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.product.dto.*;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.entity.ProductCommandConfig;
import com.gizwits.lease.product.entity.ProductDataPoint;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.*;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWeixinService;
import com.gizwits.lease.util.*;
import io.swagger.models.auth.In;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.geom.Rectangle2D;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 设备表 服务实现类
 * </p>
 *
 * @author syh
 * @since 2017-07-11
 */
@Service
public class DeviceChargeServiceImpl extends ServiceImpl<DeviceChargeDao, DeviceCharge> implements DeviceChargeService {

    protected static Logger logger = LoggerFactory.getLogger("DEVICE_CHARGE_LOGGER");

    @Autowired
    private DeviceService deviceService;

    @Override
    public DeviceCharge getDeviceChargeInfoBySno(String deviceSno){
        EntityWrapper<DeviceCharge> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("sno", deviceSno);//.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return selectOne(entityWrapper);
    }

    /**
     * 更新充电柜忙状态
     *
     * @param deviceSno
     * @param workStaus
     * @return
     */
    @Override
    public DeviceCharge upDeviceChargeWorkStatusBySnoTo(String deviceSno, Integer workStaus) {
        DeviceCharge deviceCharge = getDeviceChargeInfoBySno(deviceSno);
        Device device = deviceService.selectById(deviceCharge.getSno());
        device.setWorkStatus(workStaus);
        deviceCharge.setWorkStatus(workStaus);
        deviceCharge.updateById();
        device.updateById();
        return deviceCharge;
    }
}
