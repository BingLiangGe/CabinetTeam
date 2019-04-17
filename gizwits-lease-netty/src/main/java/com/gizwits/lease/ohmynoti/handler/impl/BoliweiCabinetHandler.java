package com.gizwits.lease.ohmynoti.handler.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.utils.JsonUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.*;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.constant.DeviceWorkStatus;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.dao.DeviceChargeCabinetDoorDao;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.enums.DeviceCabinetDoorEnableStatus;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBaseCommandLog;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import com.gizwits.lease.order.service.*;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.BoliweiCtrlStateType;
import com.gizwits.lease.enums.CabinetStatus;
import com.gizwits.lease.order.dto.OrderExtCabinetDto;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import com.google.gson.JsonObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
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
    private OrderDataFlowService orderDataFlowService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;
    @Autowired
    private OrderBaseCommandLogService orderBaseCommandLogService;

    @Autowired
    private RedisService redisService;

    private Timer followStateTimer = new Timer();
    private Map<String, TimerTask> followStateMap = new ConcurrentHashMap<>();


    /*syh 备注设备到服务器*/
    void handle(String did, String mac, String raw, String time) {
        //
        //logger.info("这里是handle");
        long startTime = System.currentTimeMillis();
        Device device = deviceService.getDeviceByMac(mac);
        if (device == null) {
            //log.warn("Device not exist: " + mac);
            return;
        }
        log.info("设备透传2===>sno:{} mac:{} time:{} raw:{}", device.getSno(), mac, time, raw);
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
            //换电柜
            /*JSONObject paramJson = (JSONObject) protocol.getParam();
            redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac, paramJson);
            handleHeartA(device, paramJson.toJavaObject(BoliweiHeartAParam.class));*/
        } else if (BoliweiCabinetProtocol.OP_HEART_AC.equals(protocol.getOp())) {
            //syh 宝保充电  心跳包上报
            JSONObject paramJson = (JSONObject) protocol.getParam();
            //读取历史缓存状态
            //JSONObject jsonOld = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, device.getMac());
            //更新新缓存
            redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, mac, paramJson);
            handleHeartAC(device, paramJson.toJavaObject(BoliweiHeartACParam.class));
        } else if (BoliweiCabinetProtocol.OP_CTRL_R.equals(protocol.getOp())) {
            //换电柜
            /*redisService.cacheBoliweiCabinetCtrlReply(device.getMac(), protocolJson);
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlRParam.class));
            handleCtrlR(device, protocol);*/
        } else if (BoliweiCabinetProtocol.OP_CTRL_RC.equals(protocol.getOp())) {
            //syh 宝保充电  下发控制指令，充电/停止充电，充电柜的回应
            redisService.cacheBoliweiCabinetCtrlReply(device.getMac(), protocolJson);
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlRCParam.class));
            handleCtrlRC(device, protocol);
        } else if (BoliweiCabinetProtocol.OP_CTRL_CHARGE_RC.equals(protocol.getOp())) {
            //syh 宝保充电  主动上报柜门开启状态，回应订单结束
            //redisService.cacheBoliweiCabinetCtrlReply(device.getMac(), protocolJson);
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlChargeRCParam.class));
            handleCtrlChargeRC(device, protocol);

        } else if (BoliweiCabinetProtocol.OP_CTRL_STATE_R.equals(protocol.getOp())) {
            //换电柜
            /*JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlStateRParam.class));
            handleCtrlStateR(device, protocol);*/
        } else if (BoliweiCabinetProtocol.OP_CTRL_STATE_RC.equals(protocol.getOp())) {
            //syh 宝保充电  查询单柜门状态，柜子的回应
            redisService.cacheBoliweiCabinetCtrlReply(device.getMac(), protocolJson);
            JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiCtrlStateRCParam.class));
            handleCtrlStateRC(device, protocol);

        } else if (BoliweiCabinetProtocol.OP_INT_REMAND_A.equals(protocol.getOp())) {
            //换电柜
            /*JSONObject paramJson = (JSONObject) protocol.getParam();
            protocol.setParam(paramJson.toJavaObject(BoliweiIntRemandAParam.class));
            handleIntRemandA(device, protocol);*/
        } else if (BoliweiCabinetProtocol.OP_STATE_RC.equals(protocol.getOp())) {
            //充电柜整柜查询
            redisService.cacheBoliweiCabinetCtrlReply(device.getMac(), protocolJson);
            JSONObject paramJson = (JSONObject) protocol.getParam();
            log.info("充电柜整柜查询===> raw:{}", paramJson);
            redisService.cacheDoors(mac, paramJson);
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
     * 换电柜设备状态上报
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
        log.info("心跳包上报");

        //syh 0906 更新energy 和 rssi

        if (!param.getDoors().equals(device.getDoors())) {
            log.info("充电站{}的信息产生了变化，已使用从{}到{}", device.getMac(), device.getDoors(), param.getDoors());
            device.setDoors(param.getDoors());
        }
        if (param.getEnergy().doubleValue() > 0) {
            device.setEnergy(param.getEnergy());
            if (!device.getRssi().equals(param.getRssi())) {
                device.setRssi(param.getRssi());
            }
            device.updateById();
        } else if (!device.getRssi().equals(param.getRssi())) {
            device.setRssi(param.getRssi());
            device.updateById();
        }
        log.info("energy:" + param.getEnergy() + ",rssi:" + param.getRssi());
        
        //下面的代码放在更新状态之后 异步处理
        boliweiCtrlService.updataCabinetHeaderAC(device, param);

        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_HEART_RC);
        boliweiCtrlService.sendBySnoti(device, protocol);
    }

    /**
     * 换电柜控制回复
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
     * 充电柜订单结束，仓门关闭状态 主动上报控制回复
     * syh 宝保充电
     */
    private void handleCtrlChargeRC(Device device, BoliweiCabinetProtocol protocol) {
        BoliweiCtrlChargeRCParam param = (BoliweiCtrlChargeRCParam) protocol.getParam();
        BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(param.getType().toString());
        switch (param.getCtrl_type()) {
            case BoliweiCtrlChargeRCParam.CTRL_TYPE_CHARGE:
                //充电开柜状态上报  开门成功，订单不处理。充电订单保持使用中，取电订单保持订单完成，并回应结束订单
                log.info("充电订单的开门状态操作 流程{}的 {} 状态，操作编号：{}", device.getMac(), type.getMsg(), protocol.getCtrl_number());
                endFollowCharge(device, protocol);
                handleCtrlChargeRCResultCharge(device, protocol, type);
                orderBaseCommandLogService.savaCommandLog(protocol.getCtrl_number(), 1, device.getMac(), param.getIdx(), type.getType(), "充电：" + type.getMsg(), JSONObject.toJSONString(protocol));
                break;
            case BoliweiCtrlChargeRCParam.CTRL_TYPE_FINISH:
                //订单完成开柜状态上报  开门失败，订单处理异常。充电订单变更异常，取电订单变成异常
                log.info("订单完成的开门状态操作 控制流程{}的 {} 状态，操作编号：{}", device.getMac(), type.getMsg(), protocol.getCtrl_number());
                endFollowCharge(device, protocol);
                handleCtrlChargeRCResultFinish(device, protocol, type);
                orderBaseCommandLogService.savaCommandLog(protocol.getCtrl_number(), 2, device.getMac(), param.getIdx(), type.getType(), "取电：" + type.getMsg(), JSONObject.toJSONString(protocol));
                break;
            default:
                break;
        }

    }

    /**
     * 充电柜控制回复
     * syh 宝保充电
     */
    private void handleCtrlRC(Device device, BoliweiCabinetProtocol protocol) {
        BoliweiCtrlRCParam param = (BoliweiCtrlRCParam) protocol.getParam();
        switch (param.getType()) {
            case BoliweiCtrlACParam.CTRL_TYPE_CHARGE:
                log.info("充电柜充电指令 回复{}的{}流程，操作编号：{}", device.getMac(), param.getType(), protocol.getCtrl_number());
                //更新整柜状态为空闲
                deviceChargeService.upDeviceChargeWorkStatusBySnoTo(device.getSno(), DeviceWorkStatus.FREE.getCode());
                //设置柜子不忙
                redisService.removeChargeCabinetLock(device.getSno());
                break;
            case BoliweiCtrlACParam.CTRL_TYPE_FINISH:
                log.info("充电柜订单完成指令 回复{}的{}流程，操作编号：{}", device.getMac(), param.getType(), protocol.getCtrl_number());
                //更新整柜状态为空闲
                if(!DeviceWorkStatus.FAULT.getCode().equals(device.getWorkStatus())){  //如果柜子为故障，设置柜子为空闲
                    deviceChargeService.upDeviceChargeWorkStatusBySnoTo(device.getSno(), DeviceWorkStatus.FREE.getCode());
                }
                //设置柜子不忙
                redisService.removeChargeCabinetLock(device.getSno());
                //更新仓门信息 tm=0
                break;
            case BoliweiCtrlACParam.CTRL_TYPE_USED:
                log.info("充电柜的短时间同一个仓门重复充电开仓指令 回复{}的{}流程，操作编号：{}", device.getMac(), param.getType(), protocol.getCtrl_number());
                //判断当前订单是触发的哪个指令，柜子端做了处理，上报只有充电的才有
                //更新整柜状态为空闲
                deviceChargeService.upDeviceChargeWorkStatusBySnoTo(device.getSno(), DeviceWorkStatus.FREE.getCode());
                //订单变更已完成
                boliweiCtrlService.chargeFinishOrderC(device, protocol, "短时间重复指令开 " + param.getIdx() + " 号柜");
                //设置柜子不忙
                redisService.removeChargeCabinetLock(device.getSno());
                break;
            default:
                break;
        }
        boliweiCtrlService.saveChargeReplyData(device, protocol);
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
     * 充电柜，下发查询指令，回应仓门信息，查询控制流程状态
     */
    private void handleCtrlStateRC(Device device, BoliweiCabinetProtocol protocol) {

        BoliweiCtrlStateRCParam param = (BoliweiCtrlStateRCParam) protocol.getParam();
        logger.info("充电柜流程 param:" + JSONObject.toJSONString(protocol.getParam()));
        boliweiCtrlService.saveChargeReport(device, protocol);
        //直接缓存 查询数据  这里有个坑
        boliweiCtrlService.updataCabinetStatRC(device, param);
        boliweiCtrlService.cacheChargeOrderCtrlState(protocol);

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

    /**
     * @return
     * @Author fuzball
     * @Description 充电柜的 充电订单的开门状态操作
     * @Date 2018/11/17 0:54
     **/
    private void handleCtrlChargeRCResultCharge(Device device, BoliweiCabinetProtocol protocol, BoliweiCtrlStateType type) {
        boolean finish = true;
        switch (type) {
            case BAOBAO_CHARGE_OPEN_DOOR_CAN_ERROR:  //1200
                logger.info("充电柜，单元仓通讯断开，订单变更已完成");
                //订单不做处理
                boliweiCtrlService.chargeFinishOrderC(device, protocol, "充电：" + OrderAbnormalReason.BAOBAO_CHARGE_OPEN_DOOR_CAN_ERROR.getDescription());
                break;
            case BAOBAO_CHARGE_OPEN_DOOR_SUCCESS:  //1105
                logger.info("充电柜，柜门已打开，订单使用中");

                //订单不做处理
                boliweiCtrlService.chargeUsingOrderC(device, protocol, "充电：" + OrderAbnormalReason.BAOBAO_CHARGE_OPEN_DOOR_SUCCESS.getDescription());
                break;
            case BAOBAO_CHARGE_OPEN_DOOR_STAT:  // 1106
                logger.info("充电柜，门锁打开中,无需处理");
                //订单不做处理
                break;
            case BAOBAO_CHARGE_OPEN_DOOR_ERROR:  // 1107
                logger.warn("充电柜，门锁打开失败 ,订单变更已完成");
                //订单变更已完成
                boliweiCtrlService.chargeFinishOrderC(device, protocol, "充电：" + OrderAbnormalReason.BAOBAO_CHARGE_OPEN_DOOR_ERROR.getDescription());
                break;
            case BAOBAO_CHARGE_CLOSE_DOOR_ERROR:  //1108
                logger.info("充电柜，没有关闭仓门");
                //订单变更已完成
                //boliweiCtrlService.finishOrderC(device, protocol);
                break;
            case BAOBAO_CHARGE_CLOSE_DOOR_SUCCESS:
                logger.info("充电柜，门锁已关闭");
                //boliweiCtrlService.chargeFinishOrderC(device, protocol);
                break;
            default:
                logger.info("充电柜{}，未知识别：{}", device.getMac(), type);
                break;
        }
        if (finish) boliweiCtrlService.cacheCtrlState(protocol, 1);
    }

    /**
     * @return
     * @Author fuzball
     * @Description 充电柜的 订单完成的开门状态操作
     * @Date 2018/11/23 11:42
     **/
    private void handleCtrlChargeRCResultFinish(Device device, BoliweiCabinetProtocol protocol, BoliweiCtrlStateType type) {
        boolean finish = true;
        switch (type) {
            case BAOBAO_CHARGE_OPEN_DOOR_CAN_ERROR:  //1200
                logger.info("充电柜，单元仓通讯断开，订单变更已完成");
                //订单不做处理
                boliweiCtrlService.chargePayedOrderC(device, protocol, "取电：" + OrderAbnormalReason.BAOBAO_CHARGE_OPEN_DOOR_CAN_ERROR.getDescription());
                break;
            case BAOBAO_CHARGE_OPEN_DOOR_SUCCESS:
                logger.info("充电柜，柜门已打开，订单变为已完成");
                boliweiCtrlService.chargeFinishOrderC(device, protocol, "取电：" + OrderAbnormalReason.BAOBAO_CHARGE_OPEN_DOOR_SUCCESS.getDescription());
                break;
            case BAOBAO_CHARGE_OPEN_DOOR_STAT:
                logger.info("充电柜，门锁打开中");
                //boliweiCtrlService.finishOrderC(device, protocol);
                break;
            case BAOBAO_CHARGE_OPEN_DOOR_ERROR:
                logger.warn("充电柜，门锁打开失败，订单进入支付完成");
                // 取电池，门没开，将订单变为异常
                boliweiCtrlService.chargePayedOrderC(device, protocol, "取电：" + OrderAbnormalReason.BAOBAO_CHARGE_OPEN_DOOR_ERROR.getDescription());
                break;
            case BAOBAO_CHARGE_CLOSE_DOOR_SUCCESS:
                logger.info("充电柜，门锁已关闭");
                //boliweiCtrlService.chargeFinishOrderC(device, protocol);
                break;
            default:
                break;
        }
        if (finish) boliweiCtrlService.cacheCtrlState(protocol, 1);
    }

    /**
     * 换电柜的流程
     *
     * @param device
     * @param protocol
     * @param type
     */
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


    private void startFollow(String ctrlType, Device device, BoliweiCabinetProtocol protocol) {
        FollowStateTimeTask timeTask = new FollowStateTimeTask(ctrlType, System.currentTimeMillis(), device, protocol);
        followStateMap.put(protocol.getCtrl_number(), timeTask);
        followStateTimer.schedule(timeTask, 1000, 1000);
    }

    /**
     * 换电柜结束定时，并回复
     *
     * @param device
     * @param protocol
     */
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
        /*TimerTask timerTask = followStateMap.remove(protocol.getCtrl_number());
        if (timerTask != null) {
            log.info("控制流程{}结束！！！", protocol.getCtrl_number());
            timerTask.cancel();
        }*/
        log.info("控制流程{}结束！！！", protocol.getCtrl_number());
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
                //已修改成宝保，这里未用到 2018-11-17
                /*BoliweiCtrlChargeRCParam ctrlChargeeRCParam = new BoliweiCtrlChargeRCParam();
                ctrlChargeeRCParam.setResult(BoliweiCtrlStateRCParam.RESULT_FAILURE);
                ctrlChargeeRCParam.setType(BoliweiCtrlStateType.TIMEOUT.getType()); //syh 备注 type
                protocol.setParam(ctrlChargeeRCParam);
                boliweiCtrlService.cacheCtrlState(protocol, 1);*/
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

    /**
     * AES/CBC 解密内容
     *
     * @param data
     * @return
     */
    private JsonObject aesToDecrypt(String data) {
        String paramJson = AesCBCEncryptUtils.decrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, data);
        JsonObject jsonObject = JsonUtil.getJsonObject(paramJson);
        return jsonObject;
    }

    private void handleCtrlDoorEnableConfigR(Device device, BoliweiCabinetProtocol protocol) {
        log.warn("设置柜子仓门状态收到上报===>{}", protocol.getCrypt_conent());
        JsonObject paramJson = aesToDecrypt(protocol.getCrypt_conent().toString());
//			{"cfg_type":"set_door","ts":"1540628602","ctrl_type":1,"doors":[{"idx":6,"stat":0}]}
        if (Objects.nonNull(paramJson)) {
            log.info("设置柜子仓门状态收到上报解密数据===>{}", paramJson.toString());
        }

        BoliweiCtrlDoorStateRParam doorStateRParam = (BoliweiCtrlDoorStateRParam) JSONObject.parseObject(paramJson.toString(), BoliweiCtrlDoorStateRParam.class);
        if (Objects.nonNull(doorStateRParam)) {
            if (BoliweiCtrlDoorStateRParam.CFG_TYPE.equals(doorStateRParam.getCfg_type())) {
                List<BoliweiCtrlDoorStateRParam.Doors> doors = doorStateRParam.getDoors();
                if (doorStateRParam.getCtrl_type() == BoliweiCtrlDoorStateRParam.CTRL_TYPE_DISABLE) {
                    for (BoliweiCtrlDoorStateRParam.Doors door : doors) {
                        DeviceChargeCabinetDoor deviceExtCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(device.getSno(), door.getIdx());
                        if (Objects.nonNull(deviceExtCabinetDoor)) {
                            if (deviceExtCabinetDoor.getCanUse() != DeviceCabinetDoorEnableStatus.DISABLE.getCode()) {
                                deviceExtCabinetDoor.setCanUse(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
//                                deviceExtCabinetDoor.setUtime(new Date());
                                deviceExtCabinetDoor.setStatus(CabinetStatus.ERR.getCode());
                                redisService.cacheFaultDoorOpConfigRCommand(device.getMac(), deviceExtCabinetDoor.getIdx(), deviceExtCabinetDoor.getCanUse());
                                deviceChargeCabinetDoorService.updateById(deviceExtCabinetDoor);
                            }
                        } else {
                            deviceExtCabinetDoor = new DeviceChargeCabinetDoor();
                            deviceExtCabinetDoor.setSno(device.getSno());
                            deviceExtCabinetDoor.setIdx(door.getIdx());
                            deviceExtCabinetDoor.setCanUse(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                            deviceExtCabinetDoor.setStatus(1);
                            redisService.cacheFaultDoorOpConfigRCommand(device.getMac(), deviceExtCabinetDoor.getIdx(), deviceExtCabinetDoor.getCanUse());
                            deviceChargeCabinetDoorService.insert(deviceExtCabinetDoor);
                        }

                    }
                } /*else if (doorStateRParam.getCtrl_type() == BoliweiCtrlDoorStateRParam.CTRL_TYPE_ALL_DISABLE) {
                    BoliweiStateRParam boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(device);
                    List<BoliweiStateRParam.Door> allDoors = boliweiStateRParam.getDoors();
                    for (BoliweiStateRParam.Door door : allDoors) {
                        DeviceExtCabinetDoor deviceExtCabinetDoor = deviceExtCabinetDoorService.getDeviceExtCabinetDoor(device.getMac(), door.getIndex());
                        if (Objects.nonNull(deviceExtCabinetDoor)) {
                            if (deviceExtCabinetDoor.getDoorEnable() != DeviceCabinetDoorEnableStatus.DISABLE.getCode()) {
                                deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                                deviceExtCabinetDoor.setUtime(new Date());
                                deviceExtCabinetDoor.setName(device.getName());
                                redisService.cacheFaultDoorOpConfigRCommand(deviceExtCabinetDoor.getMac(), deviceExtCabinetDoor.getSerial(), deviceExtCabinetDoor.getDoorEnable());
                                deviceExtCabinetDoorService.updateDeviceExtCabinetDoor(deviceExtCabinetDoor);
                            }
                        } else {
                            deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                            deviceExtCabinetDoor.setMac(device.getMac());
                            deviceExtCabinetDoor.setSerial(door.getIndex());
                            deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
                            deviceExtCabinetDoor.setName(device.getName());
                            redisService.cacheFaultDoorOpConfigRCommand(deviceExtCabinetDoor.getMac(), deviceExtCabinetDoor.getSerial(), deviceExtCabinetDoor.getDoorEnable());
                            deviceExtCabinetDoorService.insert(deviceExtCabinetDoor);
                        }
                    }
                }*/ else if (doorStateRParam.getCtrl_type() == BoliweiCtrlDoorStateRParam.CTRL_TYPE_ENABLE) {
                    for (BoliweiCtrlDoorStateRParam.Doors door : doors) {

                        DeviceChargeCabinetDoor deviceExtCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(device.getSno(), door.getIdx());
                        if (Objects.nonNull(deviceExtCabinetDoor)) {
                            if (deviceExtCabinetDoor.getCanUse() != DeviceCabinetDoorEnableStatus.ENABLE.getCode()) {
                                deviceExtCabinetDoor.setCanUse(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
//                                deviceExtCabinetDoor.setUtime(new Date());
                                deviceExtCabinetDoor.setStatus(CabinetStatus.NORMAL.getCode());
                                redisService.cacheFaultDoorOpConfigRCommand(device.getMac(), deviceExtCabinetDoor.getIdx(), deviceExtCabinetDoor.getCanUse());
                                deviceChargeCabinetDoorService.updateById(deviceExtCabinetDoor);
                            }

                        } else {
                            deviceExtCabinetDoor = new DeviceChargeCabinetDoor();
                            deviceExtCabinetDoor.setSno(device.getSno());
                            deviceExtCabinetDoor.setIdx(door.getIdx());
                            deviceExtCabinetDoor.setCanUse(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
                            deviceExtCabinetDoor.setStatus(CabinetStatus.NORMAL.getCode());
                            redisService.cacheFaultDoorOpConfigRCommand(device.getMac(), deviceExtCabinetDoor.getIdx(), deviceExtCabinetDoor.getCanUse());
                            deviceChargeCabinetDoorService.insert(deviceExtCabinetDoor);
                        }

                    }

                } /*else if (doorStateRParam.getCtrl_type() == BoliweiCtrlDoorStateRParam.CTRL_TYPE_ALL_ENABLE) {
                    BoliweiStateRParam boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(device);
                    List<BoliweiStateRParam.Door> allDoors = boliweiStateRParam.getDoors();
                    for (BoliweiStateRParam.Door door : allDoors) {
                        DeviceExtCabinetDoor deviceExtCabinetDoor = deviceExtCabinetDoorService.getDeviceExtCabinetDoor(device.getMac(), door.getIndex());
                        if (Objects.nonNull(deviceExtCabinetDoor)) {
                            if (deviceExtCabinetDoor.getDoorEnable() != DeviceCabinetDoorEnableStatus.ENABLE.getCode()) {
                                deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
                                deviceExtCabinetDoor.setUtime(new Date());
                                deviceExtCabinetDoor.setName(device.getName());
                                redisService.cacheFaultDoorOpConfigRCommand(deviceExtCabinetDoor.getMac(), deviceExtCabinetDoor.getSerial(), deviceExtCabinetDoor.getDoorEnable());
                                deviceExtCabinetDoorService.updateDeviceExtCabinetDoor(deviceExtCabinetDoor);
                            }
                        } else {
                            deviceExtCabinetDoor = new DeviceExtCabinetDoor();
                            deviceExtCabinetDoor.setMac(device.getMac());
                            deviceExtCabinetDoor.setSerial(door.getIndex());
                            deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
                            deviceExtCabinetDoor.setName(device.getName());
                            redisService.cacheFaultDoorOpConfigRCommand(deviceExtCabinetDoor.getMac(), deviceExtCabinetDoor.getSerial(), deviceExtCabinetDoor.getDoorEnable());
                            deviceExtCabinetDoorService.insert(deviceExtCabinetDoor);
                        }
                    }
                }*/


            }
        }
    }

}
