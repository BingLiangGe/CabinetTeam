package com.gizwits.lease.boliwei;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.dto.BoliweiCtrlStateDto;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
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
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.ProductServiceModeService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.refund.service.RefundApplyService;
import com.gizwits.lease.user.dao.MtUserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.SpecialProduct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class BoliweiCtrlService implements ApplicationEventPublisherAware {

    private static Logger logger = LoggerFactory.getLogger("LEASE_LOG");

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
    public void sendByEAPICharge(Device device, OrderBase orderBase, BoliweiCtrlACParam ctrlACParam) {
        //syh isee 额外参数
        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_AC);

        if (ParamUtil.isNullOrEmpty(orderBase.getRenewOrderNo())) {
            //这里主要是为了兼顾软件升级前已经在使用的订单
            protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getOrderNo()));
        } else {
            protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber(orderBase.getRenewOrderNo()));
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
                logger.info("【博力威】设备{}暂未上报，最后一次上报内容：{}", device.getMac(), replyJsonStr);
                continue;
            }
            BoliweiCabinetProtocol replyProtocol = ctrlReply.toJavaObject(BoliweiCabinetProtocol.class);

            if (protocol == null) {
                logger.info("protocol 为空");
            } else {
                logger.info("protocol:" + protocol.getClass().toString());
            }

            if (!replyProtocol.getCtrl_number().equals(protocol.getCtrl_number())) {
                logger.info("【博力威】设备{}回复的ctrl_number不对，发送的ctrl_number：{}，收到的内容：{}",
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
    public BoliweiCtrlStateDto ctrlStateCharge(DeviceCtrlStateVo deviceCtrlStateVo) {


        BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
        JSONObject ctrlState = redisService.getBoliweiCabinetCtrlState(deviceCtrlStateVo.getOrderNo());
        if (ctrlState == null) {
            dto.setState(-1);
            dto.setMsg("等待设备响应");
            dto.setNext(true);
            return dto;
        }
        return ctrlState.toJavaObject(BoliweiCtrlStateDto.class);
    }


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
    @Async
    public void usingOrderC(Device device, BoliweiCabinetProtocol protocol) {
        redisService.lock(BoliweiCabinetProtocol.class, protocol.getCtrl_number(), () -> {
            OrderBase orderBase = getOrderFromCtrlNumber(protocol.getCtrl_number());
            updateOrderBorrowInfo(device, orderBase, protocol);
            orderDataFlowService.saveUsingData(orderBase, JSONObject.toJSONString(protocol));
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.USING.getCode());
            cacheCtrlState(protocol, 1);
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
            cacheCtrlState(protocol, 1);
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
            cacheCtrlState(protocol, 1);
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


    //syh 命令参数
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
            BoliweiCtrlStateRCParam param = (BoliweiCtrlStateRCParam) protocol.getParam();
            BoliweiCtrlStateType type = BoliweiCtrlStateType.getByType(param.getType());
            BoliweiCtrlStateDto dto = new BoliweiCtrlStateDto();
            if (type == null) {
                dto.setState(Integer.parseInt(param.getType()));
                dto.setMsg("未知状态");
            } else {
                dto.setState(Integer.parseInt(type.getType()));
                dto.setMsg(type.getMsg());
            }
            dto.setNext(!param.getResult().equals(BoliweiCtrlStateRCParam.RESULT_SUCCESS) &&
                    !param.getResult().equals(BoliweiCtrlStateRCParam.RESULT_FAILURE));
            redisService.cacheBoliweiCabinetCtrlState(BoliweiUtil.parseCtrlNumber(protocol.getCtrl_number()), (JSONObject) JSONObject.toJSON(dto));

        }
    }

    private OrderBase getOrderFromCtrlNumber(String ctrlNumber) {
        String orderNo = BoliweiUtil.parseCtrlNumber(ctrlNumber);
        OrderBase orderBase = orderBaseService.selectById(orderNo);
        if (orderBase == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        return orderBase;
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
}
