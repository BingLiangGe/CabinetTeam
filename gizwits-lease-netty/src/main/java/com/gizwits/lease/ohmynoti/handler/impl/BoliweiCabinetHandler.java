package com.gizwits.lease.ohmynoti.handler.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.*;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.constant.DeviceWorkStatus;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.dao.DeviceChargeCabinetDoorDao;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.BoliweiCtrlStateType;
import com.gizwits.lease.enums.CabinetStatus;
import com.gizwits.lease.order.dto.OrderExtCabinetDto;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.BoliweiUtil;
import com.google.gson.JsonObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import net.sf.json.JSONArray;
import org.apache.ibatis.session.RowBounds;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Component
public class BoliweiCabinetHandler {

    /* syh 宝保项目 */
    private static final Logger logger = LoggerFactory.getLogger("ORDER_LOGGER");

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceChargeService deviceChargeService;  //syh

    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService; //syh

    @Autowired
    private DeviceChargeCabinetDoorDao deviceChargeCabinetDoorDao; //syh

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;

    @Autowired
    private RedisService redisService;

    private Timer followStateTimer = new Timer();
    private Map<String, TimerTask> followStateMap = new ConcurrentHashMap<>();


    /*syh 备注设备到服务器*/
    void handle(String did, String mac, String raw) {
        //
        //logger.info("这里是handle");
        long startTime = System.currentTimeMillis();
        Device device = deviceService.getDeviceByMac(mac);
        if (device == null) {
            //log.warn("Device not exist: " + mac);
            return;
        }
        if (!did.equals(device.getGizDid()) || device.getOnlineStatus().equals(DeviceOnlineStatus.OFFLINE.getCode())) {
            Date now = new Date();
            Device forUpdate = new Device();
            forUpdate.setSno(device.getSno());
            forUpdate.setGizDid(did);
            forUpdate.setOnlineStatus(DeviceOnlineStatus.ONLINE.getCode());
            forUpdate.setLastOnlineTime(now);
            forUpdate.setUtime(now);
            deviceService.updateById(forUpdate);
        }

        JSONObject protocolJson = JSONObject.parseObject(raw);
        BoliweiCabinetProtocol protocol = protocolJson.toJavaObject(BoliweiCabinetProtocol.class);
        if (BoliweiCabinetProtocol.OP_QRCODE_A.equals(protocol.getOp())) {
            handleQrcodeA(device);
        } else if (BoliweiCabinetProtocol.OP_HEART_A.equals(protocol.getOp())) {
            JSONObject paramJson = (JSONObject) protocol.getParam();
            redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac, paramJson);
            handleHeartA(device, paramJson.toJavaObject(BoliweiHeartAParam.class));
        } else if (BoliweiCabinetProtocol.OP_HEART_AC.equals(protocol.getOp())) {
            //syh 宝保充电
            JSONObject paramJson = (JSONObject) protocol.getParam();
            redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac, paramJson);
            handleHeartAC(device, paramJson.toJavaObject(BoliweiHeartACParam.class));
        } else if (BoliweiCabinetProtocol.OP_CTRL_R.equals(protocol.getOp())) {
            redisService.cacheBoliweiCabinetCtrlReply(device.getMac(), protocolJson);
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlRParam.class));
            handleCtrlR(device, protocol);
        } else if (BoliweiCabinetProtocol.OP_CTRL_RC.equals(protocol.getOp())) {
            //syh 宝保充电
            redisService.cacheBoliweiCabinetCtrlReply(device.getMac(), protocolJson);
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlRCParam.class));
            handleCtrlRC(device, protocol);
        } else if (BoliweiCabinetProtocol.OP_CTRL_STATE_R.equals(protocol.getOp())) {
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlStateRParam.class));
            handleCtrlStateR(device, protocol);
        } else if (BoliweiCabinetProtocol.OP_CTRL_STATE_RC.equals(protocol.getOp())) {
            //syh 宝保充电

            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlStateRCParam.class));
            handleCtrlStateRC(device, protocol);
        } else if (BoliweiCabinetProtocol.OP_INT_REMAND_A.equals(protocol.getOp())) {
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiIntRemandAParam.class));
            handleIntRemandA(device, protocol);
        }
        long costTime = System.currentTimeMillis() - startTime;
        if (costTime > 99) log.info("柜子数据处理时间大于100毫秒===>{}", costTime);
    }

    /**
     * 设备请求二维码
     */
    private void handleQrcodeA(Device device) {
        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);

        BoliweiQrcodeRParam rParam = new BoliweiQrcodeRParam();
        rParam.setDev_qr(commonSystemConfig.getStaticResourceHost() + "/qrcode/" + device.getSno() + ".jpg");
        rParam.setWechat_qr(commonSystemConfig.getStaticResourceHost() + commonSystemConfig.getWxMiniQrcodeUri());
        rParam.setTs(Long.toString(System.currentTimeMillis()));

        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_QRCODE_R);
        protocol.setParam(rParam);

        boliweiCtrlService.sendBySnoti(device, protocol);
    }

    /**
     * 设备状态上报
     */
    private void handleHeartA(Device device, BoliweiHeartAParam param) {
        DeviceWorkStatus deviceWorkStatus;
        CabinetStatus cabinetStatus = CabinetStatus.valueOf(param.getStatus().toUpperCase());
        switch (cabinetStatus) {
            case ERR:
                deviceWorkStatus = DeviceWorkStatus.FAULT;
                break;
            case DISABLE:
                deviceWorkStatus = DeviceWorkStatus.STOP;
                break;
            case NORMAL:
                deviceWorkStatus = DeviceWorkStatus.FREE;
                break;
            case BUSY:
                deviceWorkStatus = DeviceWorkStatus.USING;
                break;
            default:
                deviceWorkStatus = DeviceWorkStatus.FREE;
                break;
        }

        if (!deviceWorkStatus.getCode().equals(device.getWorkStatus()) || !param.getDoor_sum().equals(device.getDoors())) {
            log.info("电站{}的信息产生了变化，状态从{}到{}，柜门数从{}到{}", device.getMac(), device.getWorkStatus(), deviceWorkStatus.getCode(),
                    device.getDoors(), param.getDoor_sum());
            Device deviceForUpdate = new Device();
            deviceForUpdate.setSno(device.getSno());
            deviceForUpdate.setWorkStatus(deviceWorkStatus.getCode());
            if (deviceWorkStatus == DeviceWorkStatus.FAULT)
                deviceForUpdate.setFaultStatus(DeviceWorkStatus.FAULT.getCode());
            deviceForUpdate.setDoors(param.getDoor_sum());
            deviceForUpdate.setUtime(new Date());
            deviceService.updateById(deviceForUpdate);
        }

        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_HEART_R);
        boliweiCtrlService.sendBySnoti(device, protocol);
    }

    /**
     * syh 宝保充电 新增充电柜 设备状态上报,新增表来存储柜子状态
     */
    private void handleHeartAC(Device device, BoliweiHeartACParam param) {
        DeviceWorkStatus deviceWorkStatus;
        CabinetStatus cabinetStatus = CabinetStatus.valueOf(param.getStatus().toUpperCase());
        switch (cabinetStatus) {
            case ERR:
                deviceWorkStatus = DeviceWorkStatus.FAULT;
                break;
            case DISABLE:
                deviceWorkStatus = DeviceWorkStatus.STOP;
                break;
            case NORMAL:
                deviceWorkStatus = DeviceWorkStatus.FREE;
                break;
            case BUSY:
                deviceWorkStatus = DeviceWorkStatus.USING;
                break;
            default:
                deviceWorkStatus = DeviceWorkStatus.FREE; //
                break;
        }

        DeviceCharge deviceCharge = deviceChargeService.getDeviceChargeInfoBySno(device.getSno());

        if (deviceCharge == null) {
            deviceCharge = new DeviceCharge();
            deviceCharge.setSno(device.getSno());
            deviceCharge.setMac(device.getMac());
            deviceCharge.setCtime(new Date());
            deviceCharge.insert();

            log.info("插入device_charge:" + deviceCharge.getSno());
        }

        //syh 0906 更新energy 和 rssi
        Device deviceBaseForUpdate = new Device();
        deviceBaseForUpdate.setSno(device.getSno());
        deviceBaseForUpdate.setEnergy(param.getEnergy());
        deviceBaseForUpdate.setRssi(param.getRssi());
        log.info("energy:" + param.getEnergy() + ",rssi:" + param.getRssi());
        deviceService.updateById(deviceBaseForUpdate);

        if (!deviceWorkStatus.getCode().equals(deviceCharge.getWorkStatus())
                || !param.getDoors().equals(deviceCharge.getDoors())
                || !param.getUsing().equals(deviceCharge.getUsing())
                || !param.getEmpty().equals(deviceCharge.getEmpty())
                ) {

            DeviceCharge deviceForUpdate = new DeviceCharge();
            deviceForUpdate.setSno(device.getSno());
            deviceForUpdate.setWorkStatus(deviceWorkStatus.getCode());
            deviceForUpdate.setUsing(param.getUsing());
            deviceForUpdate.setEmpty(param.getEmpty());
            if (deviceWorkStatus == DeviceWorkStatus.FAULT)
                deviceForUpdate.setFaultStatus(DeviceWorkStatus.FAULT.getCode());
            deviceForUpdate.setDoors(param.getDoors());
            deviceForUpdate.setUtime(new Date());

            deviceChargeService.updateById(deviceForUpdate);

        }

        //下面的代码放在更新状态之后 syh 0810
        if (param.getDetail() != null) {
            JSONArray json = JSONArray.fromObject(param.getDetail());
            if (json.size() > 0) {
                //更新单元柜信息
                for (int i = 0; i < json.size(); i++) {
                    // 遍历 jsonarray 数组，把每一个对象转成 json 对象
                    net.sf.json.JSONObject cabinetInfo = json.getJSONObject(i);
                    Integer idx = (Integer) cabinetInfo.get("idx");
                    Integer btype = (Integer) cabinetInfo.get("btype");
                    Integer tm = (Integer) cabinetInfo.get("tm");
                    String info = (String) cabinetInfo.get("info");

                    DeviceChargeCabinetDoor deviceChargeCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(device.getSno(), idx);

                    if (deviceChargeCabinetDoor == null) {
                        deviceChargeCabinetDoorDao.insertHeartInfoBySnoAndIdx(device.getSno(), idx, btype, tm, info);
                    }

                    deviceChargeCabinetDoorDao.updateHeartInfoBySnoAndIdx(device.getSno(), idx, btype, tm, info);

                }
            }
        }


        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_HEART_RC);
        boliweiCtrlService.sendBySnoti(device, protocol);
    }

    /**
     * 控制回复
     */
    private void handleCtrlR(Device device, BoliweiCabinetProtocol protocol) {
        BoliweiCtrlRParam param = (BoliweiCtrlRParam) protocol.getParam();
        switch (param.getType()) {
            case BoliweiCtrlAParam.CTRL_TYPE_BORROW:
            case BoliweiCtrlAParam.CTRL_TYPE_REMAND:
            case BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE:
                if (followStateMap.get(protocol.getCtrl_number()) != null) {
                    log.info("===》 操作编号{}已经在跟踪，不需要重复！！！", device.getMac(), param.getType(), protocol.getCtrl_number());
                    return;
                }
                log.info("开始跟踪柜子{}的{}流程，操作编号：{}", device.getMac(), param.getType(), protocol.getCtrl_number());
                BoliweiCabinetProtocol protocolForSend = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_STATE_A);
                protocolForSend.setCtrl_number(protocol.getCtrl_number());
                startFollow(param.getType(), device, protocolForSend);
                break;
            default:
                break;
        }
    }

    /**
     * 控制回复
     * syh 宝保充电
     */
    private void handleCtrlRC(Device device, BoliweiCabinetProtocol protocol) {
        BoliweiCtrlRCParam param = (BoliweiCtrlRCParam) protocol.getParam();
        switch (param.getType()) {
            case BoliweiCtrlACParam.CTRL_TYPE_CHARGE:
            case BoliweiCtrlACParam.CTRL_TYPE_FINISH:
                //case BoliweiCtrlACParam.CTRL_TYPE_KEEPON:
                if (followStateMap.get(protocol.getCtrl_number()) != null) {
                    log.info("===》 操作编号{}已经在跟踪，不需要重复！！！", device.getMac(), param.getType(), protocol.getCtrl_number());
                    return;
                }
                log.info("开始跟踪柜子{}的{}流程，操作编号：{}", device.getMac(), param.getType(), protocol.getCtrl_number());
                BoliweiCabinetProtocol protocolForSend = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_STATE_AC);
                protocolForSend.setCtrl_number(protocol.getCtrl_number());
                endFollowCharge(device, protocolForSend);
                //startFollow(param.getType(), device, protocolForSend);

                break;
            default:
                break;
        }
    }

    /**
     * 控制流程状态
     */
    private void handleCtrlStateR(Device device, BoliweiCabinetProtocol protocol) {
        BoliweiCtrlStateRParam param = (BoliweiCtrlStateRParam) protocol.getParam();
        BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(param.getType());
        if (type == null) {
            log.warn("不能识别控制流程中的状态类型：{}", param.getType());
            return;
        }

        log.info("【博力威】接收到控制流程{}，状态结果：{}，状态类型：{}", protocol.getCtrl_number(), param.getResult(), type.name());

        if (type == BoliweiCtrlStateType.STAT_IDLE) {
            log.info("【博力威】接收到控制流程{}的空闲状态，忽略不处理！！！");
            return;
        }

        switch (param.getResult()) {
            default:
                log.warn("不能识别控制流程中的结果：{}", param.getResult());
            case BoliweiCtrlStateRParam.RESULT_STAT:
            case BoliweiCtrlStateRParam.RESULT_ERROR:
                boliweiCtrlService.cacheCtrlState(protocol, 0);
                break;
            case BoliweiCtrlStateRParam.RESULT_SUCCESS:
                endFollow(device, protocol);
                handleCtrlResultSuccess(device, protocol, type);
                break;
            case BoliweiCtrlStateRParam.RESULT_FAILURE:
                endFollow(device, protocol);
                handleCtrlResultFail(device, protocol, type);
                break;
        }
    }

    /**
     * syh 宝保充电 控制流程状态
     */
    private void handleCtrlStateRC(Device device, BoliweiCabinetProtocol protocol) {

        BoliweiCtrlStateRCParam param = (BoliweiCtrlStateRCParam) protocol.getParam();
        logger.info("wwwww param:" + protocol.getParam());
        BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(param.getType());
        if (type == null) {
            log.warn("不能识别控制流程中的状态类型RC：{}", param.getType());
            return;
        }

        log.info("【博力威】接收到控制流程{}，状态结果：{}，状态类型：{}", protocol.getCtrl_number(), param.getResult(), type.name());

        if (type == BoliweiCtrlStateType.STAT_IDLE) {
            log.info("【博力威】接收到控制流程{}的空闲状态，忽略不处理！！！");
            return;
        }

        switch (param.getResult()) {
            default:
                log.warn("不能识别控制流程中的结果：{}", param.getResult());
            case BoliweiCtrlStateRCParam.RESULT_STAT:
            case BoliweiCtrlStateRCParam.RESULT_ERROR:
                boliweiCtrlService.cacheCtrlState(protocol, 1);
                break;
            case BoliweiCtrlStateRCParam.RESULT_SUCCESS:
                log.warn("控制流程中的结果：RESULT_SUCCESS");
                endFollowCharge(device, protocol);
                handleCtrlRCResultSuccess(device, protocol, type);
                break;
            case BoliweiCtrlStateRCParam.RESULT_FAILURE:
                endFollowCharge(device, protocol);
                handleCtrlRCResultFail(device, protocol, type);
                break;
        }
    }


    /**
     * 中断-还电池
     */
    private void handleIntRemandA(Device device, BoliweiCabinetProtocol protocol) {
        BoliweiIntRemandAParam intRemandAParam = (BoliweiIntRemandAParam) protocol.getParam();
        OrderExtCabinetDto lastOrderOfBattery = orderExtCabinetService.getLastOrderOfBattery(intRemandAParam.getSn());
        String ctrlNumber;
        if (lastOrderOfBattery != null && lastOrderOfBattery.getOrderStatus().equals(OrderStatus.USING.getCode())) {
            // 模拟一个ctrlNumber，才能结束订单
            ctrlNumber = BoliweiUtil.generatorCtrlNumber(lastOrderOfBattery.getOrderNo());
            protocol.setCtrl_number(ctrlNumber);
            boliweiCtrlService.finishOrder(device, protocol);
        } else {
            ctrlNumber = "null";
        }
        BoliweiIntRemandRParam intRemandRParam = new BoliweiIntRemandRParam();
        intRemandRParam.setCtrl_number(ctrlNumber);
        intRemandRParam.setSn(intRemandAParam.getSn());
        BoliweiCabinetProtocol protocolForSend = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_INT_REMAND_R);
        protocolForSend.setIndex(protocol.getIndex());
        protocolForSend.setParam(intRemandRParam);
        boliweiCtrlService.sendBySnoti(device, protocolForSend);
    }

    private void handleCtrlResultSuccess(Device device, BoliweiCabinetProtocol protocol, BoliweiCtrlStateType type) {
        switch (type) {
            case SUCCESS_BORROW:
                boliweiCtrlService.usingOrder(device, protocol);
                break;
            case SUCCESS_REMAND:
                boliweiCtrlService.finishOrder(device, protocol);
                break;
            case SUCCESS_EXCHANGE:
                boliweiCtrlService.exchangeOrder(device, protocol);
                break;
            default:
                boliweiCtrlService.cacheCtrlState(protocol, 0);
                break;
        }
    }

    //syh 充电柜各种操作
    private void handleCtrlRCResultSuccess(Device device, BoliweiCabinetProtocol protocol, BoliweiCtrlStateType type) {
        switch (type) {
            //syh netty 门已打开
            case SUCCESS_CHARGE_OPEN_DOOR:
                boliweiCtrlService.usingOrderC(device, protocol);
                break;
            case SUCCESS_REMAND:
                boliweiCtrlService.finishOrderC(device, protocol);
                break;
            default:
                boliweiCtrlService.cacheCtrlState(protocol, 1);
                break;
        }
    }

    private void handleCtrlResultFail(Device device, BoliweiCabinetProtocol protocol, BoliweiCtrlStateType type) {
        boolean finish = true;
        switch (type) {
            case FAILURE_REMAND_OPEN_D_LOCK:
                break;
            case FAILURE_REMAND_OPEN_B_LOCK:
                break;
            case FAILURE_REMAND_BATTERY_IN:
                break;
            case FAILURE_REMAND_BATTERY_CHECK:
                break;

            case FAILURE_BORROW_OPEN_D_LOCK:
            case FAILURE_BORROW_OPEN_B_LOCK:
                // 借电池，门没开/电池锁没开，将旧订单变为异常，并退款
                boliweiCtrlService.abnormalOrderCauseDevice(protocol, type.name());
                finish = false;
                break;
            case FAILURE_BORROW_BATTERY_OUT:
                // 借电池，用户没有拿走新电池，将旧订单变为异常，锁定用户，不能下单和归还，同时不能退押金
                boliweiCtrlService.abnormalOrderCauseUser(protocol, type.name());
                finish = false;
                break;

            case FAILURE_EXCHANGE_REMAND_OPEN_D_LOCK:
            case FAILURE_EXCHANGE_REMAND_OPEN_B_LOCK:
            case FAILURE_EXCHANGE_REMAND_BATTERY_IN:
                // 换电池过程中的还电池，门没开/电池锁没开/用户没插入旧电池，保持旧订单使用中，作废新订单
                break;
            case FAILURE_EXCHANGE_REMAND_BATTERY_CHECK:
                // 换电池过程中的还电池，用户插入的旧电池无效，保持旧订单使用中，作废新订单，同时提醒用户
                break;
            case FAILURE_EXCHANGE_BORROW_BATTERY_OUT:
                // 换电池过程中的借电池，用户没有拿走新电池，将旧订单变为异常，锁定用户，不能下单和归还，同时不能退押金
                boliweiCtrlService.abnormalOrderCauseUser(protocol, type.name());
                finish = false;
                break;
            case FAILURE_EXCHANGE_RETURN_OPEN_D_LOCK:
            case FAILURE_EXCHANGE_RETURN_OPEN_B_LOCK:
                // 换电池过程中的退电池，门没开/电池锁没开，当作用户是还电池，结束旧订单，作废新订单
                boliweiCtrlService.finishOrder(device, protocol);
                finish = false;
                break;
            case FAILURE_EXCHANGE_RETURN_BATTERY_OUT:
                // 换电池过程中的退电池，用户没有拿走旧电池，将旧订单变为异常，锁定用户，不能下单和归还，同时不能退押金
                boliweiCtrlService.abnormalOrderCauseUser(protocol, type.name());
                finish = false;
                break;
            case FAILURE_EXCHANGE_RETURN_DONE:
                break;
            default:
                break;
        }
        if (finish) boliweiCtrlService.cacheCtrlState(protocol, 0);
    }

    private void handleCtrlRCResultFail(Device device, BoliweiCabinetProtocol protocol, BoliweiCtrlStateType type) {
        boolean finish = true;
        switch (type) {
            case FAILURE_REMAND_OPEN_D_LOCK:
                break;
            case FAILURE_REMAND_OPEN_B_LOCK:
                break;
            case FAILURE_REMAND_BATTERY_IN:
                break;
            case FAILURE_REMAND_BATTERY_CHECK:
                break;

            case FAILURE_BORROW_OPEN_D_LOCK:
            case FAILURE_BORROW_OPEN_B_LOCK:
                // 借电池，门没开/电池锁没开，将旧订单变为异常，并退款
                boliweiCtrlService.abnormalOrderCauseDevice(protocol, type.name());
                finish = false;
                break;
            case FAILURE_BORROW_BATTERY_OUT:
                // 借电池，用户没有拿走新电池，将旧订单变为异常，锁定用户，不能下单和归还，同时不能退押金
                boliweiCtrlService.abnormalOrderCauseUser(protocol, type.name());
                finish = false;
                break;

            case FAILURE_EXCHANGE_REMAND_OPEN_D_LOCK:
            case FAILURE_EXCHANGE_REMAND_OPEN_B_LOCK:
            case FAILURE_EXCHANGE_REMAND_BATTERY_IN:
                // 换电池过程中的还电池，门没开/电池锁没开/用户没插入旧电池，保持旧订单使用中，作废新订单
                break;
            case FAILURE_EXCHANGE_REMAND_BATTERY_CHECK:
                // 换电池过程中的还电池，用户插入的旧电池无效，保持旧订单使用中，作废新订单，同时提醒用户
                break;
            case FAILURE_EXCHANGE_BORROW_BATTERY_OUT:
                // 换电池过程中的借电池，用户没有拿走新电池，将旧订单变为异常，锁定用户，不能下单和归还，同时不能退押金
                boliweiCtrlService.abnormalOrderCauseUser(protocol, type.name());
                finish = false;
                break;
            case FAILURE_EXCHANGE_RETURN_OPEN_D_LOCK:
            case FAILURE_EXCHANGE_RETURN_OPEN_B_LOCK:
                // 换电池过程中的退电池，门没开/电池锁没开，当作用户是还电池，结束旧订单，作废新订单
                boliweiCtrlService.finishOrder(device, protocol);
                finish = false;
                break;
            case FAILURE_EXCHANGE_RETURN_BATTERY_OUT:
                // 换电池过程中的退电池，用户没有拿走旧电池，将旧订单变为异常，锁定用户，不能下单和归还，同时不能退押金
                boliweiCtrlService.abnormalOrderCauseUser(protocol, type.name());
                finish = false;
                break;
            case FAILURE_EXCHANGE_RETURN_DONE:
                break;
            default:
                break;
        }
        if (finish) boliweiCtrlService.cacheCtrlState(protocol, 1);
    }

    private void startFollow(String ctrlType, Device device, BoliweiCabinetProtocol protocol) {
        FollowStateTimeTask timeTask = new FollowStateTimeTask(ctrlType, System.currentTimeMillis(), device, protocol);
        followStateMap.put(protocol.getCtrl_number(), timeTask);
        followStateTimer.schedule(timeTask, 1000, 1000);
    }

    private void endFollow(Device device, BoliweiCabinetProtocol protocol) {
        TimerTask timerTask = followStateMap.remove(protocol.getCtrl_number());
        if (timerTask != null) {
            log.info("控制流程{}结束！！！", protocol.getCtrl_number());
            timerTask.cancel();
        }
        BoliweiCabinetProtocol protocolForSend = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_STATE_F);
        protocolForSend.setCtrl_number(protocol.getCtrl_number());
        boliweiCtrlService.sendBySnoti(device, protocolForSend);
    }

    //syh 增加充电柜订单回复
    private void endFollowCharge(Device device, BoliweiCabinetProtocol protocol) {
        TimerTask timerTask = followStateMap.remove(protocol.getCtrl_number());
        if (timerTask != null) {
            log.info("控制流程{}结束！！！", protocol.getCtrl_number());
            timerTask.cancel();
        }
        BoliweiCabinetProtocol protocolForSend = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_STATE_FC);
        protocolForSend.setCtrl_number(protocol.getCtrl_number());
        boliweiCtrlService.sendBySnoti(device, protocolForSend);
    }

    @Data
    private class FollowStateTimeTask extends TimerTask {

        private String ctrlType;
        private long startTime;
        private Device device;
        private BoliweiCabinetProtocol protocol;

        FollowStateTimeTask(String ctrlType, long startTime, Device device, BoliweiCabinetProtocol protocol) {
            this.ctrlType = ctrlType;
            this.startTime = startTime;
            this.device = device;
            this.protocol = protocol;
        }

        @Override
        public void run() {
            if (System.currentTimeMillis() - startTime > 2 * 60 * 1000L) {
                log.error("【博力威】跟踪控制过程{}超时还没有结束！！！", protocol.getCtrl_number());
                BoliweiCtrlStateRCParam ctrlStateRCParam = new BoliweiCtrlStateRCParam();
                ctrlStateRCParam.setResult(BoliweiCtrlStateRCParam.RESULT_FAILURE);
                ctrlStateRCParam.setType(BoliweiCtrlStateType.TIMEOUT.getType()); //syh 备注 type
                protocol.setParam(ctrlStateRCParam);
                boliweiCtrlService.cacheCtrlState(protocol, 1);
                this.cancel();
                return;
            }
            try {
                boliweiCtrlService.sendBySnoti(device, protocol);
            } catch (Exception e) {
                log.error("【博力威】跟踪控制过程" + protocol.getCtrl_number() + "下发指令失败", e);
                this.cancel();
            }
        }
    }
}
