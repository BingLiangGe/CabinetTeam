package com.gizwits.lease.boliwei;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.dto.BoliweiCtrlStateDto;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.dao.DeviceChargeCabinetDoorDao;
import com.gizwits.lease.order.entity.OrderBaseCommandLog;
import com.gizwits.lease.utils.ObjectUtils;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.vo.DeviceCtrlStateVo;
import com.gizwits.lease.enums.BoliweiCtrlStateType;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.event.RemoteControlEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.dao.OrderChargeByTimeDao;
import com.gizwits.lease.order.dto.PayOrderDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.gizwits.lease.order.service.*;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.ProductServiceModeService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.refund.service.RefundApplyService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.SpecialProduct;
import lombok.extern.slf4j.Slf4j;
//import net.sf.json.JSONArray;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


import java.lang.reflect.Array;
import java.util.*;

@Service
@Slf4j
public class BoliweiCtrlService implements ApplicationEventPublisherAware {

    //private static Logger logger = LoggerFactory.getLogger("LEASE_LOG");

    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private RedisService redisService;
    @Autowired
    private OrderDataFlowService orderDataFlowService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private UserService userService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceChargeService deviceChargeService;
    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;
    @Autowired
    private DeviceChargeCabinetDoorDao deviceChargeCabinetDoorDao;
    @Autowired
    private OrderBaseCommandLogService orderBaseCommandLogService;
    @Autowired
    private OrderExtCabinetService orderExtCabinetService;
    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;
    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;
    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;
    @Autowired
    private ProductServiceModeService productServiceModeService;
    @Autowired
    private RefundApplyService refundApplyService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;


    public void sendBySnoti(Device device, BoliweiCabinetProtocol protocol) {
        String data = JSONObject.toJSONString(protocol);
        log.info("【博力威】准备给设备{}发送{}", device.getMac(), data);
        RemoteControlEvent event = new RemoteControlEvent(this);
        event.setDevice(device);
        event.setRaw(data);
        applicationEventPublisher.publishEvent(event);
    }

    public void sendByEAPI(Device device, OrderBase orderBase, BoliweiCtrlAParam ctrlAParam) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_A);
        protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        protocol.setParam(ctrlAParam);
        send(device, orderBase, protocol, false, System.currentTimeMillis(), 0);
    }

    //syh
    public void sendByEAPIChargeDIY(Device device, OrderBase orderBase, BoliweiCabinetProtocol protocol) {
        //syh isee 额外参数
        BoliweiCabinetProtocol cabinetProtocol = protocol;

        if (ParamUtil.isNullOrEmpty(orderBase.getRenewOrderNo())) {

            cabinetProtocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        } else {
            cabinetProtocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        }

        send(device, orderBase, cabinetProtocol, false, System.currentTimeMillis(), 0);
    }

    public void sendByEAPICharge(Device device, OrderBase orderBase, BoliweiCtrlACParam ctrlACParam) {
        //syh isee 额外参数
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_AC);

        if (ParamUtil.isNullOrEmpty(orderBase.getRenewOrderNo())) {

            protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        } else {
            protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        }

        protocol.setParam(ctrlACParam);
        send(device, orderBase, protocol, false, System.currentTimeMillis(), 0);
    }

    public void sendBySnoti(Device device, OrderBase orderBase, BoliweiCtrlAParam ctrlAParam) {
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_A);
        protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        protocol.setParam(ctrlAParam);
        send(device, orderBase, protocol, true, System.currentTimeMillis(), 0);
    }

    /**
     * @return
     * @Author fuzball
     * @Description 充电柜 下发开仓指令
     * @Date 2018/11/15 11:56
     * @Param
     **/
    public void openChargeDoor(String CabinetSno, OrderBase orderBase) {
        if (orderBase.getOrderType().equals(1)) {
            BoliweiCtrlACParam param = new BoliweiCtrlACParam(BoliweiCtrlACParam.CTRL_TYPE_CHARGE);
            log.info("openChargeDoor BaoBao下发充电订单指令:------------------------------------" + orderBase.getOrderStatus());
            Device device = deviceService.selectById(orderBase.getSno());
            if (device == null) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }

            param.setIdx(orderBase.getIdx());
            param.setBtype(orderBase.getBtype());
            param.setTm(orderBase.getTm());
            try {
                orderBaseCommandLogService.savaCommandLog(orderBase.getRenewOrderNo(), 1, device.getMac(), orderBase.getIdx(), null, "充电：下发指令" + orderBase.getOrderNo(), JSONObject.toJSONString(param));

                sendByEAPICharge(device, orderBase, param);
            } catch (SystemException e) {
                log.error("【宝保】充电订单" + orderBase.getOrderNo() + "控制失败！！！", e.getMessage());
                if (e.getCode().equals(LeaseExceEnums.SEND_CMD_FAIL.getCode())) {
                    orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.SERVER_TO_DEVICE, JSONObject.toJSONString(param), OrderAbnormalReason.SEND_COMMAND_FAIL.getDescription());
                    log.error("【宝保】充电订单" + orderBase.getOrderNo() + "发送指令失败！！！", e);
                } else if (e.getCode().equals(LeaseExceEnums.SEND_CMD_TIMEOUT.getCode())) {
                    orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER, null, OrderAbnormalReason.DEVICE_STATUS_TIMEOUT.getDescription());
                    log.error("【宝保】充电订单" + orderBase.getOrderNo() + "发送指令超时！！！", e);
                }
            }

        }
    }

    /**
     * @return
     * @Author fuzball
     * @Description 充电柜 下发 结束订单
     * @Date 2018/11/15 11:56
     * @Param
     **/
    public void FinshOpenChargeDoor(OrderBase orderBase) {
        if (orderBase.getOrderType().equals(1)) {
            BoliweiCtrlACParam param = new BoliweiCtrlACParam(BoliweiCtrlACParam.CTRL_TYPE_FINISH);
            log.info("FinshChargeDoor BaoBao下发结束订单指令:------------------------------------" + orderBase.getOrderStatus());
            Device device = deviceService.selectById(orderBase.getSno());
            if (device == null) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }

            param.setIdx(orderBase.getIdx());
            param.setBtype(orderBase.getBtype());
            param.setTm(orderBase.getTm());
            try {
                orderBaseCommandLogService.savaCommandLog(orderBase.getRenewOrderNo(), 2, device.getMac(), orderBase.getIdx(), null, "取电：下发指令" + orderBase.getOrderNo(), JSONObject.toJSONString(param));

                sendByEAPICharge(device, orderBase, param);
            } catch (SystemException e) {
                log.error("【宝保】结束订单" + orderBase.getOrderNo() + "控制失败！！！", e.getMessage());
                if (e.getCode().equals(LeaseExceEnums.SEND_CMD_FAIL.getCode())) {
                    orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.SERVER_TO_DEVICE, JSONObject.toJSONString(param), OrderAbnormalReason.SEND_COMMAND_FAIL.getDescription());
                    log.error("【宝保】结束订单" + orderBase.getOrderNo() + "发送指令失败！！！", e);
                } else if (e.getCode().equals(LeaseExceEnums.SEND_CMD_TIMEOUT.getCode())) {
                    orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER, null, OrderAbnormalReason.DEVICE_STATUS_TIMEOUT.getDescription());
                    log.error("【宝保】结束订单" + orderBase.getOrderNo() + "发送指令超时！！！", e);
                }
            }

        }
    }
    /**
     * @return
     * @Author fuzball
     * @Description 充电柜 下发查询仓门指令
     * @Date 2018/11/15 11:56
     * @Param
     **/
    public boolean getChargeDoorInfo(String CabinetSno, OrderBase orderBase) {
        if (orderBase.getOrderType().equals(1)) {
            //先清掉订单上一次的控制状态
            redisService.deleteBoliweiCabinetCtrlState(orderBase.getOrderNo());

            BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_STATE_AC);
            log.info("BaoBao下发订单查询指令:------------------------------------" + orderBase.getOrderStatus());
            Device device = deviceService.selectById(orderBase.getSno());
            if (device == null) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }
            BoliweiCtrlStatACParam param = new BoliweiCtrlStatACParam();
            param.setIdx(orderBase.getIdx());
            param.setTs(Long.toString(System.currentTimeMillis()));
            protocol.setCtrl_number(orderBase.getOrderNo());
            protocol.setParam(param);
            orderBaseCommandLogService.savaCommandLog(orderBase.getRenewOrderNo(), 2, device.getMac(), orderBase.getIdx(), null, "查询：下发指令" + orderBase.getOrderNo(), JSONObject.toJSONString(protocol));
            sendByEAPIChargeDIY(device, orderBase, protocol);

            return true;
        }
        return false;
    }

    private void send(Device device, OrderBase orderBase, BoliweiCabinetProtocol protocol, boolean bySnoti, long firstSendTime, int currentTryTimes) {
        String data = JSONObject.toJSONString(protocol);
        log.info("【博力威】准备给设备{}发送{}，当前重试次数{}", device.getMac(), data, currentTryTimes);
        if (orderBase != null) orderDataFlowService.saveSendCmdData(orderBase, data);
        if (bySnoti) {
            RemoteControlEvent event = new RemoteControlEvent(this);
            event.setDevice(device);
            event.setRaw(data);
            applicationEventPublisher.publishEvent(event);
        } else {
            if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data)) {
                log.info("【博力威】给设备{}发送{}，云端返回失败！！！", device.getMac(), data);
                if (orderBase != null) orderDataFlowService.saveOtherData(orderBase, "Send by EAPI fail!");
                LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
            }
        }

        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        int maxTryTimes = commonSystemConfig.getControlTryTimes();
        int controlTimeOut = commonSystemConfig.getControlTimeOut();
        for (int i = 0; i < controlTimeOut; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            JSONObject ctrlReply = redisService.getBoliweiCabinetCtrlReply(device.getMac());
            if (ctrlReply == null) {
                log.info("【博力威】设备{}从未上报", device.getMac());
                continue;
            }
            Date status_time = ctrlReply.getDate("status_time");
            String replyJsonStr = ctrlReply.toJSONString();
            if (status_time == null) { //  || status_time.getTime() < firstSendTime){
                log.info("【博力威】设备{}暂未上报，最后一次上报内容：{}", device.getMac(), replyJsonStr);
                continue;
            }
            BoliweiCabinetProtocol replyProtocol = ctrlReply.toJavaObject(BoliweiCabinetProtocol.class);

            if (protocol == null) {
                log.info("protocol 为空");
            } else {
                log.info("protocol:" + protocol.getClass().toString());
            }

            if (!replyProtocol.getCtrl_number().equals(protocol.getCtrl_number())) {
                log.info("【博力威】设备{}回复的ctrl_number不对，发送的ctrl_number：{}，收到的内容：{}",
                        device.getMac(), protocol.getCtrl_number(), replyJsonStr);
                continue;
            }
            log.info("【博力威】收到设备{}的回复：{}，控制成功！！！", device.getMac(), replyJsonStr);
            if (orderBase != null) orderDataFlowService.saveOtherData(orderBase, replyJsonStr);
            return;
        }

        if (currentTryTimes >= maxTryTimes) {
            log.info("【博力威】给设备{}发送{}超过重发次数{}！！！", device.getMac(), data, maxTryTimes);
            if (orderBase != null) orderDataFlowService.saveOtherData(orderBase, "CMD timeout!!!");
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_TIMEOUT);
        }

        send(device, orderBase, protocol, bySnoti, firstSendTime, ++currentTryTimes);
    }

    /**
     * 换电柜 还/换 指令
     *
     * @param returnCabinetSno
     * @param readyToBorrowNextBattery
     * @return
     */
    public AppOrderVo returnBattery(String returnCabinetSno, boolean readyToBorrowNextBattery) {
        User currentUser = userService.getCurrentUser();
        Device cabinet = deviceService.selectById(returnCabinetSno);
        if (cabinet == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (cabinet.getLock()) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_LOCKED);
        }
        if (!DeviceStatus.FREE.getCode().equals(cabinet.getWorkStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
        }
        OrderBase usingOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", currentUser.getId()).orderBy("pay_time", false).last("limit 1"));
        if (usingOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(usingOrder.getOrderNo());
        if (orderExtCabinet == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        String barCode = orderExtCabinet.getBatteryBarCode();
        if (StringUtils.isBlank(barCode)) {
            barCode = deviceExtBatteryDao.selectById(orderExtCabinet.getBatterySno()).getBarCode();
        }

        log.info("博力威订单{}进行{}操作，充电柜{}", usingOrder.getOrderNo(),
                readyToBorrowNextBattery ? "换电" : "归还", returnCabinetSno);

        // 防止重复开门
        // if (redisService.hasOpenDoorByUser(currentUser.getId())) {
        //     LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_REPEAT_OPEN_DOOR);
        // }

        String cmdType;
        AppOrderVo nextOrder = null;
        //获取电池柜的缓存数据
        if (readyToBorrowNextBattery) {
            // 换电池要有1个空门，1个可租
            deviceExtCabinetService.checkAvail(cabinet.getMac(), BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE);
            nextOrder = readyToBorrowNextBattery(cabinet, usingOrder);
            TimePackageOrder validTimePackage = timePackageOrderService.getValidOrder(currentUser.getId());
            if (validTimePackage == null) {
                log.info("当前用户{}为非包月用户，先执行还指令");
                cmdType = BoliweiCtrlAParam.CTRL_TYPE_REMAND;
            } else {
                log.info("当前用户{}为包月用户，直接执行换指令");
                cmdType = BoliweiCtrlAParam.CTRL_TYPE_EXCHANGE;
            }
        } else {
            //归还时要有2个空门
            deviceExtCabinetService.checkAvail(cabinet.getMac(), BoliweiCtrlAParam.CTRL_TYPE_REMAND);
            cmdType = BoliweiCtrlAParam.CTRL_TYPE_REMAND;
        }
        //先清掉订单上一次的控制状态
        redisService.deleteBoliweiCabinetCtrlState(usingOrder.getOrderNo());
        //下发指令
        BoliweiCtrlAParam param = new BoliweiCtrlAParam(cmdType);
        param.setSn(barCode);
        sendByEAPI(cabinet, usingOrder, param);
        log.info("设备{}接收订单{}的{}指令成功！！！", cabinet.getMac(), usingOrder.getOrderNo(), cmdType);
        return nextOrder;
    }

    private AppOrderVo readyToBorrowNextBattery(Device device, OrderBase preOrder) {
        // 博力威所有设备都用一个收费模式
        ProductServiceMode serviceMode = productServiceModeService.getProductServiceModeByProductId(device.getProductId());
        ProductServiceDetailForDeviceDto serviceDetailDto = deviceService.resolveServiceMode(serviceMode.getId());

        PayOrderDto payOrderDto = new PayOrderDto();
        payOrderDto.setSno(device.getSno());
        payOrderDto.setServiceModeId(serviceDetailDto.getServiceId());
        payOrderDto.setProductServiceDetailId(serviceDetailDto.getPriceAndNumDtoList().get(0).getId());
        AppOrderVo newOrder = orderBaseService.createOrderForBoliwei(payOrderDto);
        log.info("根据原订单{}创建新的换电订单{}", preOrder.getOrderNo(), newOrder.getOrderNo());
        OrderBase forUpdate = new OrderBase();
        forUpdate.setOrderNo(newOrder.getOrderNo());
        // 利用续费订单字段记录换电池时新旧订单对应的关系
        forUpdate.setRenewOrderNo(preOrder.getOrderNo());
        orderBaseService.updateById(forUpdate);
        return newOrder;
    }


    /*
     *
     * */
    public BoliweiCtrlStateDto ctrlState(String orderNo) {


        BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
        JSONObject ctrlState = redisService.getBoliweiCabinetCtrlState(orderNo);
        if (ctrlState == null) {
            dto.setState(-1);
            dto.setMsg("等待设备响应");
            dto.setNext(true);
            return dto;
        }
        return ctrlState.toJavaObject(BoliweiCtrlStateDto.class);
    }

    /*
     *
     * */
    public BoliweiCtrlStateDto ctrlStateCharge(String orderNo) {


        BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
        JSONObject ctrlState = redisService.getBoliweiCabinetCtrlState(orderNo);
        if (ctrlState == null) {
            dto.setState(-1);
            dto.setMsg("等待设备响应");
            dto.setNext(true);
            return dto;
        }
        return ctrlState.toJavaObject(BoliweiCtrlStateDto.class);
    }

    /**
     * 换电柜  更新电池租借信息
     *
     * @param device
     * @param orderBase
     * @param protocol
     */
    private void updateOrderBorrowInfo(Device device, OrderBase orderBase, BoliweiCabinetProtocol protocol) {
        BoliweiCtrlStateRParam param = (BoliweiCtrlStateRParam) protocol.getParam();
        if (BoliweiUtil.isBlankOrNull(param.getSn())) {
            log.error("电池条码有误：{}", param.getSn());
            return;
        }
        List<DeviceExtBatteryDto> batteryList = deviceExtBatteryDao.getByBarCode(param.getSn());
        if (batteryList.size() > 1) {
            log.error("电池{}在数据库中的数量为{}，无法确定唯一", param.getSn(), batteryList.size());
            return;
        }
        String sno;
        if (batteryList.size() == 1) {
            sno = batteryList.get(0).getSno();
        } else {
            sno = deviceExtBatteryService.saveBarCode(param.getSn()).getSno();
        }

        log.warn("更新订单{}的租借信息，柜子：{}，电池：{}", orderBase.getOrderNo(), device.getMac(), param.getSn());
        OrderExtCabinet orderExtCabinet = new OrderExtCabinet();
        orderExtCabinet.setOrderNo(orderBase.getOrderNo());
        orderExtCabinet.setBatterySno(sno);
        orderExtCabinet.setBatteryBarCode(param.getSn());
        orderExtCabinet.setRentalTime(new Date());
        orderExtCabinet.setRentalCabinetSno(device.getSno());
        orderExtCabinetService.insert(orderExtCabinet);
    }

    private void updateOrderRemandInfo(Device device, OrderBase orderBase) {
        log.warn("更新订单{}的归还信息，柜子：{}", orderBase.getOrderNo(), device.getMac());
        OrderExtCabinet returnCabinet = new OrderExtCabinet();
        returnCabinet.setOrderNo(orderBase.getOrderNo());
        returnCabinet.setReturnCabinetSno(device.getSno());
        returnCabinet.setReturnTime(new Date());
        orderExtCabinetService.updateById(returnCabinet);
    }

    /*******************************  syh 充电柜对应操作 start ********************************************/
    //充电柜心跳包数据处理
    @Async
    public void updataCabinetHeaderAC(Device device, BoliweiHeartACParam param) {
        long startTime = System.currentTimeMillis();

        //查询仓门信息
        DeviceCharge deviceCharge = deviceChargeService.getDeviceChargeInfoBySno(device.getSno());

        if (deviceCharge == null) {
            deviceCharge = new DeviceCharge();
            deviceCharge.setSno(device.getSno());
            deviceCharge.setMac(device.getMac());
            deviceCharge.setCtime(new Date());
            deviceCharge.setWorkStatus(DeviceWorkStatus.FREE.getCode());
            device.setWorkStatus(DeviceWorkStatus.FREE.getCode());
            deviceCharge.setOnlineStatus(device.getOnlineStatus());
            deviceCharge.insert();

            log.warn("插入device_charge:" + deviceCharge.getSno());
        }


        String Detail = param.getDetail();
        if (Detail.length() > 10) {
            Integer idx = 0;//仓门编号
            Integer tm = 0;//充电时长
            Integer btype = 0;//电池类型
            Integer gate_stat = 0;//仓门门锁状态  0 关闭/  1  已打开
            Integer charge_stat = 0;//仓门充电状态  0 未充电 / 1 充电中 / 2 已充满
            Integer status = 1;//仓门状态：3 禁用  2-故障  1-占用  0-未占用
            String info = null;

            JSONArray jsonArray = JSON.parseArray(Detail);
            Map<Integer, Integer> mapDoors = new HashMap<>();
            for (int s = 1; s < 37; s++) {
                mapDoors.put(s, s);
            }
            if (jsonArray.size() > 0) {
                //更新单元柜信息
                for (int i = 0; i < jsonArray.size(); i++) {
                    // 遍历 jsonarray 数组，把每一个对象转成 json 对象
                    //jsonObject.toJavaObject()
                    JSONObject cabinetInfo = jsonArray.getJSONObject(i);

                    if (cabinetInfo.containsKey("idx")) {
                        idx = cabinetInfo.getInteger("idx");
                    }
                    if (cabinetInfo.containsKey("gate_stat")) {
                        gate_stat = cabinetInfo.getInteger("gate_stat");
                    }
                    if (cabinetInfo.containsKey("btype")) {
                        btype = cabinetInfo.getInteger("btype");
                    }
                    if (cabinetInfo.containsKey("info")) {
                        info = cabinetInfo.getString("info");
                    }
                    if (cabinetInfo.containsKey("charge_stat")) {
                        charge_stat = cabinetInfo.getInteger("charge_stat");
                    }
                    if (cabinetInfo.containsKey("tm")) {
                        tm = cabinetInfo.getInteger("tm");
                    }
                    if (cabinetInfo.containsKey("status")) {
                        status = cabinetInfo.getInteger("status");
                    }

                    //log.info("柜子:{}，站点名称:{},单元仓{} 当前状态：{}", device.getMac(), device.getName(), idx, status);

                    if (idx != 0) {
                        mapDoors.remove(idx);
                        DeviceChargeCabinetDoor deviceChargeCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(device.getSno(), idx);
                        if (info == null && deviceChargeCabinetDoor != null) {
                            info = deviceChargeCabinetDoor.getInfo();
                        }
                        if (deviceChargeCabinetDoor == null) {
                            deviceChargeCabinetDoorDao.insertHeartInfoBySnoAndIdx(device.getSno(), idx, btype, info, tm, gate_stat, charge_stat);
                        } else {
                            if (!deviceChargeCabinetDoor.getGateStat().equals(gate_stat) || !deviceChargeCabinetDoor.getChargeStat().equals(charge_stat) || !deviceChargeCabinetDoor.getTm().equals(tm)
                                    || deviceChargeCabinetDoor.getStatus().equals(1)) {
                                deviceChargeCabinetDoorDao.updateHeartInfoBySnoAndIdx(device.getSno(), idx, btype, info, tm, gate_stat, charge_stat);
                                log.warn("更新柜子:{}，站点名称:{},单元仓{} 当前状态：{}，{}", device.getMac(), device.getName(), idx, deviceChargeCabinetDoor.getStatus(), status);
                            }
                        }
                    }
                }
            }
            if (mapDoors.size() > 0) {
                deviceChargeCabinetDoorDao.updateHeartInfoBySnoAndIdxsToStatus(device.getSno(), mapDoors.values().toArray());
                log.error("故障仓 mapDoors:{}", mapDoors.values());
            }
        } else {
            log.warn("{} updataCabinetHeaderAC站点柜门上报为空异常，请排查柜子:{}", device.getName(), device.getMac());
            if (!deviceCharge.getWorkStatus().equals(DeviceWorkStatus.FAULT.getCode())) {
                deviceCharge.setWorkStatus(DeviceWorkStatus.FAULT.getCode());
                device.setWorkStatus(DeviceWorkStatus.FAULT.getCode());
                device.updateById();
                deviceCharge.updateById();
                log.warn("{} updataCabinetHeaderAC站点自动设置了故障，请排查柜子:{}", device.getName(), device.getMac());
            }
        }

        if (!param.getDoors().equals(deviceCharge.getDoors()) || !param.getUsing().equals(deviceCharge.getUsing()) || !param.getEmpty().equals(deviceCharge.getEmpty())) {
            log.info("充电站{}的信息产生了变化，已使用从{}到{}，可用仓从{}到{}", device.getMac(), deviceCharge.getUsing(), param.getUsing(), deviceCharge.getEmpty(), param.getEmpty());
            deviceCharge.setUsing(param.getUsing());
            deviceCharge.setEmpty(param.getEmpty());

            if (device.getWorkStatus().equals(DeviceWorkStatus.FAULT.getCode())) {
                log.warn("充电站{}的 发生了故障", device.getMac());
                deviceCharge.setWorkStatus(DeviceWorkStatus.FAULT.getCode());
                device.setWorkStatus(DeviceWorkStatus.FAULT.getCode());
                device.updateById();
            }
            deviceCharge.setDoors(param.getDoors());
            deviceCharge.setUtime(new Date());
            deviceCharge.updateById();

        }

        long costTime = System.currentTimeMillis() - startTime;
        if (costTime > 99) log.info("异步 {}-柜子数据处理时间 毫秒===>{}", device.getName(), costTime);
    }

    public void updataCabinetStatRC(Device device, BoliweiCtrlStateRCParam param) {
        //param:{"charge_stat":0,"gate_stat":1,"idx":5,"info":"0005002F0041001A","status":0,"tm":9}
        log.info("{},{},单仓查询回复：{}", device.getMac(), device.getName(), JSONObject.toJSONString(param));
        if (!ObjectUtils.isNullOrEmpty(param.getIdx())) {
            // 遍历 jsonarray 数组，把每一个对象转成 json 对象
            Integer idx = param.getIdx();//仓门编号
            Integer tm = param.getTm();//充电时长
            Integer btype = 0;//电池类型
            Integer gate_stat = param.getGate_stat();//仓门门锁状态  0 关闭/  1  已打开
            Integer charge_stat = param.getCharge_stat();//仓门充电状态  0 未充电 / 1 充电中 / 2 已充满
            Integer status = 1;//仓门状态：3 禁用  2-故障  1-占用  0-未占用
            String info = param.getInfo();
            if (!ObjectUtils.isNullOrEmpty(param.getStatus())) {
                status = param.getStatus();
            }
            if (!ObjectUtils.isNullOrEmpty(param.getBtype())) {
                btype = param.getBtype();
            }
            log.info("柜子:{}，站点名称:{},单元仓{} 当前状态：{},info:{}", device.getMac(), device.getName(), idx, status, info);
            //redisService.cacheDeviceOnlineStatus();
            DeviceChargeCabinetDoor deviceChargeCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(device.getSno(), idx);
            if (deviceChargeCabinetDoor == null) {
                deviceChargeCabinetDoorDao.insertHeartInfoBySnoAndIdx(device.getSno(), idx, btype, info, tm, gate_stat, charge_stat);
            } else {
                deviceChargeCabinetDoorDao.updateHeartInfoBySnoAndIdx(deviceChargeCabinetDoor.getSno(), idx, btype, info, tm, gate_stat, charge_stat);
            }

        } else {
            log.info("{} 单仓查询回复 站点柜门上报为空异常，请排查柜子:{}", device.getName(), device.getMac());
        }
    }

    //下发充电，订单完成 指令，充电柜控制回复
    @Async
    public void saveChargeReplyData(Device device, BoliweiCabinetProtocol protocol) {

        log.info("saveChargeReplyData 订单号：{}", protocol.getCtrl_number());
        OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());

        //先清掉订单上一次的控制状态
        redisService.deleteBoliweiCabinetCtrlState(orderBase.getOrderNo());

        //充电柜回复状态存储
        orderDataFlowService.saveChargeReplyData(orderBase, JSONObject.toJSONString(protocol.getParam()));

    }

    //充电柜，下发查询指令，回应仓门信息，查询控制流程状态
    @Async
    public void saveChargeReport(Device device, BoliweiCabinetProtocol protocol) {
        //redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
        OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());

        //先清掉订单上一次的控制状态
        redisService.deleteBoliweiCabinetCtrlState(orderBase.getOrderNo());

        //充电柜主动上报状态存储
        orderDataFlowService.saveChargeReportData(orderBase, JSONObject.toJSONString(protocol.getParam()));
        cacheChargeOrderCtrlState(protocol);

    }

    /**
     * @return
     * @Author fuzball
     * @Description 充电柜订单使用中操作
     * @Date 2018/11/26 10:45
     * @Param
     **/
    @Async
    public void chargeUsingOrderC(Device device, BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            orderBase.setRemark(reason);
            orderBase.updateById();
            orderDataFlowService.saveChargeReportData(orderBase, JSONObject.toJSONString(protocol));

            //cacheCtrlState(protocol, 1);
            return null;
        });
    }

    /**
     * @return
     * @Author fuzball
     * @Description 充电柜订单完成操作
     * @Date 2018/11/26 10:45
     * @Param
     **/
    @Async
    public void chargeFinishOrderC(Device device, BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            log.info("订单当前状态：{},{}", orderBase.getOrderStatus(), OrderStatus.getMsg(orderBase.getOrderStatus()));
            orderDataFlowService.saveChargeReportData(orderBase, JSONObject.toJSONString(protocol));
            orderBase.setRemark(reason);
            if (!orderBase.getOrderStatus().equals(OrderStatus.FINISH.getCode())) {
                orderBase.setOrderStatus(OrderStatus.FINISH.getCode());
                //先清掉订单上一次的控制状态
                redisService.deleteBoliweiCabinetCtrlState(orderBase.getOrderNo());

            }
            orderBase.updateById();
            //仓门改成未占用 仓门数据清零
            deviceChargeCabinetDoorService.updateDoorFinshInfo(orderBase.getSno(), orderBase.getIdx(), 1, 0);

            return null;
        });
    }

    /**
     * @Author fuzball
     * @Description 充电柜，订单完成之后，指令下发，但是柜子没有开仓，进入支付完成，不让用户再次支付，让后台操作结束并开仓
     * @Date 2018/11/26 10:45
     * @Param
     **/
    @Async
    public void chargePayedOrderC(Device device, BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            log.info("订单当前状态：{},{}", orderBase.getOrderStatus(), OrderStatus.getMsg(orderBase.getOrderStatus()));
            orderDataFlowService.saveChargeReportData(orderBase, JSONObject.toJSONString(protocol));
            orderBase.setRemark(reason);
            if (!orderBase.getOrderStatus().equals(OrderStatus.PAYED.getCode())) {
                orderBase.setOrderStatus(OrderStatus.PAYED.getCode());
                //先清掉订单上一次的控制状态
                redisService.deleteBoliweiCabinetCtrlState(orderBase.getOrderNo());
            }
            orderBase.updateById();
            return null;
        });
    }

    /**
     * 充电柜，订单完成之后，指令下发，但是柜子没有开仓，进入异常
     *
     * @param protocol
     * @param reason
     */
    @Async
    public void chargeAbnormalOrderCauseDevice(BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            log.warn("订单当前状态：{},{}", orderBase.getOrderStatus(), OrderStatus.getMsg(orderBase.getOrderStatus()));
            orderBase.setRemark(reason);
            if (!orderBase.getOrderStatus().equals(OrderStatus.ABNORMAL.getCode())) {
                orderBase.setOrderStatus(OrderStatus.ABNORMAL.getCode());
                orderBase.updateById();
                //先清掉订单上一次的控制状态
                redisService.deleteBoliweiCabinetCtrlState(orderBase.getOrderNo());
                orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER, JSONObject.toJSONString(protocol), reason);
                //orderBaseService.handleAbnormalOrder(orderBase, OrderAbnormalReason.DEVICE_STATUS_WRONG, reason);
            }

            return null;
        });
    }

    @Async
    public void usingOrderC(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            updateOrderBorrowInfo(device, orderBase, protocol);
            orderDataFlowService.saveUsingData(orderBase, JSONObject.toJSONString(protocol));
            //orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.USING.getCode());
            //cacheCtrlState(protocol, 1);
            return null;
        });
    }

    @Async
    public void finishOrderC(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            //updateOrderRemandInfo(device, orderBase); syh 0814
            orderDataFlowService.saveFinishData(orderBase, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderChargeStatusAndHandle(orderBase, OrderStatus.FINISH.getCode());
            //cacheCtrlState(protocol, 1);
            return null;
        });
    }

    @Async
    public void exchangeOrderC(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            // 结束旧订单
            OrderBase preOrder = getOrderFromCtrlNumber(protocol.getCtrl_number());
            updateOrderRemandInfo(device, preOrder);
            orderDataFlowService.saveFinishData(preOrder, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderStatusAndHandle(preOrder, OrderStatus.FINISH.getCode());

            // 开始新订单
            OrderBase nextOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                    .eq("renew_order_no", preOrder.getOrderNo())
                    .eq("amount", 0d));
            if (nextOrder != null) {
                log.info("【博力威】换电池成功，上一张订单{},下一张订单{}", preOrder.getOrderNo(), nextOrder.getOrderNo());
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYING.getCode());
                nextOrder.setPayTime(new Date());
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYED.getCode());
                //updateOrderBorrowInfo(device, nextOrder, protocol);
                orderDataFlowService.saveUsingData(nextOrder, JSONObject.toJSONString(protocol));
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.USING.getCode());
            }
            //cacheCtrlState(protocol, 1);
            return null;
        });
    }

    /*************************************** end **************************************/

    @Async
    public void usingOrder(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            updateOrderBorrowInfo(device, orderBase, protocol);
            orderDataFlowService.saveUsingData(orderBase, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.USING.getCode());
            cacheCtrlState(protocol, 0);
            return null;
        });
    }

    @Async
    public void finishOrder(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            updateOrderRemandInfo(device, orderBase);
            orderDataFlowService.saveFinishData(orderBase, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.FINISH.getCode());
            cacheCtrlState(protocol, 0);
            return null;
        });
    }

    @Async
    public void exchangeOrder(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            // 结束旧订单
            OrderBase preOrder = getOrderFromCtrlNumber(protocol.getCtrl_number());
            updateOrderRemandInfo(device, preOrder);
            orderDataFlowService.saveFinishData(preOrder, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderStatusAndHandle(preOrder, OrderStatus.FINISH.getCode());

            // 开始新订单
            OrderBase nextOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                    .eq("renew_order_no", preOrder.getOrderNo())
                    .eq("amount", 0d));
            if (nextOrder != null) {
                log.info("【博力威】换电池成功，上一张订单{},下一张订单{}", preOrder.getOrderNo(), nextOrder.getOrderNo());
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYING.getCode());
                nextOrder.setPayTime(new Date());
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYED.getCode());
                updateOrderBorrowInfo(device, nextOrder, protocol);
                orderDataFlowService.saveUsingData(nextOrder, JSONObject.toJSONString(protocol));
                orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.USING.getCode());
            }
            cacheCtrlState(protocol, 0);
            return null;
        });
    }

    @Async
    public void abnormalOrderCauseDevice(BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER, JSONObject.toJSONString(protocol), reason);
            orderBaseService.handleAbnormalOrder(orderBase, OrderAbnormalReason.SEND_COMMAND_FAIL);
            refundApplyService.refund(orderBase);
            cacheCtrlState(protocol, 0);
            return null;
        });
    }

    @Async
    public void abnormalOrderCauseUser(BoliweiCabinetProtocol protocol, String reason) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER, JSONObject.toJSONString(protocol), reason);
            orderBaseService.handleAbnormalOrder(orderBase, OrderAbnormalReason.SEND_COMMAND_FAIL);
            // 锁定用户
            Date now = new Date();
            User user = userService.selectById(orderBase.getUserId());
            user.setStatus(UserStatus.BLACK.getCode());
            user.setMoveInBlackTime(now);
            user.setMoveOutBlackTime(null);
            user.setUtime(now);
            userService.updateAllColumnById(user);
            cacheCtrlState(protocol, 0);
            return null;
        });
    }

    /**
     * @return
     * @Author fuzball
     * @Description 缓存订单查询仓门信息
     * @Date 2018/11/26 15:59
     * @Param
     **/
    public void cacheChargeOrderCtrlState(BoliweiCabinetProtocol protocol) {

        BoliweiCtrlStateRCParam param = (BoliweiCtrlStateRCParam) protocol.getParam();

        redisService.cacheChargeOrderCabinetCtrlState(BoliweiUtil.parseCtrlNumber(protocol.getCtrl_number()), (JSONObject) JSONObject.toJSON(param));
    }

    /**
     * @return
     * @Author fuzball
     * @Description 缓存订单离线支付完成之后的状态
     * @Date 2018/11/26 15:59
     * @Param
     **/
    public void cacheChargeOrderPayCtrlState(String oerderNo, String CtrlStateType, boolean isNext) {
        BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(CtrlStateType);
        BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
        dto.setState(Integer.parseInt(type.getType()));
        dto.setMsg(type.getMsg());
        dto.setNext(isNext);
        redisService.cacheBoliweiCabinetCtrlState(oerderNo, (JSONObject) JSONObject.toJSON(dto));
    }
    /**
     * syh 命令参数  缓存控制状态
     * 2018-11-26 充电柜新增缓存仓门信息
     *
     * @param protocol  设备
     * @param orderType 订单类型  0 换电柜，1 充电柜
     */
    public void cacheCtrlState(BoliweiCabinetProtocol protocol, Integer orderType) {

        if (orderType.equals(0)) {

            BoliweiCtrlStateRParam param = (BoliweiCtrlStateRParam) protocol.getParam();
            BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(param.getType());
            BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
            if (type == null) {
                dto.setState(Integer.parseInt(param.getType()));
                dto.setMsg("未知状态");
            } else {
                dto.setState(Integer.parseInt(type.getType()));
                dto.setMsg(type.getMsg());
            }
            dto.setNext(!param.getResult().equals(BoliweiCtrlStateRParam.RESULT_SUCCESS) &&
                    !param.getResult().equals(BoliweiCtrlStateRParam.RESULT_FAILURE));
            redisService.cacheBoliweiCabinetCtrlState(BoliweiUtil.parseCtrlNumber(protocol.getCtrl_number()), (JSONObject) JSONObject.toJSON(dto));

        } else {
            BoliweiCtrlChargeRCParam param = (BoliweiCtrlChargeRCParam) protocol.getParam();
            BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(param.getType().toString());
            BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
            if (type == null) {
                dto.setState(Integer.parseInt(param.getType().toString()));
                dto.setMsg("未知状态");
            } else {
                dto.setState(Integer.parseInt(type.getType()));
                dto.setMsg(type.getMsg());
            }
            dto.setNext(false);
            redisService.cacheBoliweiCabinetCtrlState(BoliweiUtil.parseCtrlNumber(protocol.getCtrl_number()), (JSONObject) JSONObject.toJSON(dto));

        }
    }

    private OrderBase getOrderFromCtrlNumber(String ctrlNumber) {
        String orderNo = BoliweiUtil.parseCtrlNumber(ctrlNumber);
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(orderNo);
        if (orderBase == null) {
            try {
                Thread.sleep(3000);
                orderBase = orderBaseService.getOrderBaseByOrderNo(orderNo);
                if (orderBase == null) {
                    log.debug("异步处理，查询订单不存在----》" + LeaseExceEnums.ORDER_DONT_EXISTS.getMessage(), "：" + orderNo);
                    //LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS, "：" + orderNo);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return orderBase;
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
}
