package com.gizwits.lease.util;

import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetUpdateDto;
import org.apache.commons.lang.StringUtils;

import java.util.Date;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class AreaUtil {

    public static DeviceLaunchArea createDeviceLaunchAreaBy(String name, DeviceExtCabinetUpdateDto updateDto, SysUser sysUser) {
        DeviceLaunchArea deviceLaunchArea = new DeviceLaunchArea();
        deviceLaunchArea.setAddress(updateDto.getAddress());
        deviceLaunchArea.setProvince(updateDto.getProvince());
        deviceLaunchArea.setCity(updateDto.getCity());
        deviceLaunchArea.setArea(updateDto.getArea());
        deviceLaunchArea.setAddress(updateDto.getAddress());
        deviceLaunchArea.setUtime(new Date());
        deviceLaunchArea.setCtime(deviceLaunchArea.getUtime());
        deviceLaunchArea.setSysUserId(sysUser.getId());
        deviceLaunchArea.setSysUserName(sysUser.getUsername());
        deviceLaunchArea.setName(name);
        deviceLaunchArea.setPersonInCharge(sysUser.getUsername());
        deviceLaunchArea.setMobile(sysUser.getMobile());
        if (StringUtils.isBlank(deviceLaunchArea.getMobile())) {
            deviceLaunchArea.setMobile("0");
        }
        deviceLaunchArea.setLatitude("39.92");
        deviceLaunchArea.setLongitude("116.46");

        return deviceLaunchArea;
    }

    public static DeviceLaunchArea createDeviceLaunchAreaBy(String name, ChinaArea[] chinaAreas, String address, SysUser sysUser) {
        DeviceLaunchArea deviceLaunchArea = new DeviceLaunchArea();
        deviceLaunchArea.setAddress(address);
        if (chinaAreas[0] != null) {
            deviceLaunchArea.setProvince(chinaAreas[0].getName());
        }
        if (chinaAreas[1] != null) {
            deviceLaunchArea.setCity(chinaAreas[1].getName());
        }
        if (chinaAreas[2] != null) {
            deviceLaunchArea.setArea(chinaAreas[2].getName());
        }
        deviceLaunchArea.setUtime(new Date());
        deviceLaunchArea.setCtime(deviceLaunchArea.getUtime());
        deviceLaunchArea.setSysUserId(sysUser.getId());
        deviceLaunchArea.setSysUserName(sysUser.getUsername());
        deviceLaunchArea.setName(name);
        deviceLaunchArea.setPersonInCharge(sysUser.getUsername());
        deviceLaunchArea.setMobile(sysUser.getMobile());
        if (StringUtils.isBlank(deviceLaunchArea.getMobile())) {
            deviceLaunchArea.setMobile("0");
        }
        deviceLaunchArea.setLatitude("39.92");
        deviceLaunchArea.setLongitude("116.46");

        return deviceLaunchArea;
    }

}
