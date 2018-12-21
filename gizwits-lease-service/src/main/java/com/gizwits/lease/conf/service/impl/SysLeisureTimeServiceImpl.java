package com.gizwits.lease.conf.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.entity.SysUserToRole;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.sys.service.SysUserToRoleService;
import com.gizwits.boot.utils.*;
import com.gizwits.lease.conf.dao.SysLeisureTimeDao;
import com.gizwits.lease.conf.entity.SysLeisureTime;
import com.gizwits.lease.conf.service.SysLeisureTimeService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.AlarmStatus;
import com.gizwits.lease.constant.AlarmType;
import com.gizwits.lease.device.dao.DeviceAlarmDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceAlarm;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.DeviceAlarmService;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.vo.DeviceAlarmListVo;
import com.gizwits.lease.enums.MessageType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.message.entity.SysMessage;
import com.gizwits.lease.message.entity.SysMessageToUser;
import com.gizwits.lease.message.service.SysMessageService;
import com.gizwits.lease.message.service.SysMessageToUserService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.entity.ProductDataPoint;
import com.gizwits.lease.product.service.ProductDataPointService;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.WxUtil;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 设备故障(警告)记录表 服务实现类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-15
 */
@Service
public class SysLeisureTimeServiceImpl extends ServiceImpl<SysLeisureTimeDao, SysLeisureTime> implements SysLeisureTimeService {

    @Override
    public SysLeisureTime getSysLeisureTime() {
        EntityWrapper<SysLeisureTime> entityWrapper = new EntityWrapper<>();
        return selectOne(entityWrapper);
    }
}
