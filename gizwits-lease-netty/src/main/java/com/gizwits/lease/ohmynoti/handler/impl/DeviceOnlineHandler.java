package com.gizwits.lease.ohmynoti.handler.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.constant.DeviceWorkStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceRunningRecord;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceRunningRecordService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.ohmynoti.handler.PushEventHandler;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.noti.noticlient.bean.resp.body.OnLineEventBody;
import com.gizwits.noti.noticlient.util.CommandUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author Jcxcc
 * @date 3/29/18
 * @email jcliu@gizwits.com
 * @since 1.0
 */
@Slf4j
@Component
public class DeviceOnlineHandler implements PushEventHandler {

    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceChargeService deviceChargeService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private DeviceRunningRecordService deviceRunningRecordService;

    @Override
    public void processPushEventMessage(JSONObject json) {
        OnLineEventBody data = CommandUtils.parsePushEvent(json, OnLineEventBody.class);
        String
                ip = data.getIp(),
                city = data.getCity(),
                region = data.getRegion(),
                country = data.getCountry(),
                did = data.getDid(),
                mac = data.getMac(),
                productKey = data.getProductKey();

        log.info("DeviceOnlineHandler 设备上线===>pk:{} did:{} mac:{} ip:{} city:{}", productKey, did, mac, ip, city);
        Device onlineDevice = deviceService.getDeviceByMacAndPk(mac, productKey);
        if (onlineDevice == null) {
            log.error("====>DeviceOnlineHandler 设备在系统中不存在,mac[" + mac + "],productKey[" + productKey + "]");
            return;
        }
        //2019年2月14日16:43:01 新增，上线之后检查设备是否处于使用中，如果使用中，变更为空闲，以便用户使用
        if (onlineDevice.getWorkStatus().equals(DeviceWorkStatus.USING.getCode())) {
            //设备重新上线后-更新设备状态
            deviceChargeService.upDeviceChargeWorkStatusBySnoTo(onlineDevice.getSno(), DeviceWorkStatus.FREE.getCode());
        }
        //检查设备是否有要下发的指令
        if (redisService.containsDeviceControlCommand(productKey, mac)) {
            if (DeviceControlAPI.remoteControl(productKey, onlineDevice.getGizDid(), redisService.getDeviceControlCommand(productKey, mac))) {
                redisService.removeDeviceControlCommand(productKey, mac);
            }
        }

        redisService.cacheDeviceCurrentStatus(productKey, mac, JSON.parseObject("{}"));//缓存上报数据点
        //设备时钟校准
        orderBaseService.checkNeedClockCorrect(onlineDevice, productKey);
        deviceService.updateDeviceOnOffLineStatus(mac, productKey, did, true);//更新设备的在线状态
        redisService.cacheDeviceOnlineStatus(productKey, mac, true);
        //获取设备地理位置
        // deviceService.locationDeviceAddress(productKey,mac);

        //运行日志
        DeviceRunningRecord runningRecord = new DeviceRunningRecord();
        runningRecord.setCtime(new Date());
        runningRecord.setContent(json.toJSONString());
        runningRecord.setMac(mac);
        runningRecord.setWorkStatus(DeviceStatus.ONLINE.getCode());
        runningRecord.setSno(onlineDevice.getSno());
        deviceRunningRecordService.insert(runningRecord);
    }
}
