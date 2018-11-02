package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.boliwei.BoliweiStateAParam;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.BoliweiLockStatus;
import com.gizwits.lease.enums.CabinetStatus;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderDataFlowService;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.refund.service.RefundApplyService;
import com.gizwits.lease.util.BoliweiUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

/**
 * <p>
 * 电池柜门 服务实现类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
@Slf4j
@Service
public class DeviceExtCabinetDoorServiceImpl implements DeviceExtCabinetDoorService {

    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;
    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private OrderDataFlowService orderDataFlowService;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RefundApplyService refundApplyService;

    @Autowired
    private DeviceService deviceService;

    @Override
    public Page<DeviceExtCabinetDoorDto> list(Pageable<DeviceExtCabinetDoorQueryDto> queryDto) {
        Page<DeviceExtCabinetDoorDto> page = new Page<>();
        BeanUtils.copyProperties(queryDto, page);
        Device device = deviceService.selectById(queryDto.getQuery().getSno());
        JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, device.getMac());
        if (status != null) {
            BoliweiStateAParam boliweiStateAParam = status.toJavaObject(BoliweiStateAParam.class);
            List<BoliweiStateAParam.Door> doors = boliweiStateAParam.getDoors();
            List<DeviceExtCabinetDoorDto> list = new LinkedList<>();
            int start = (queryDto.getCurrent() - 1) * queryDto.getSize();
            int end = start + queryDto.getSize();
            CabinetStatus cabinetStatus = CabinetStatus.valueOf(boliweiStateAParam.getStatus().toUpperCase());
            for (int i = start; i < doors.size() && i < end; i++) {
                BoliweiStateAParam.Door door = doors.get(i);
                String sn = door.getSn();
                if(BoliweiUtil.isBlankOrNull(sn)){
                    sn = null;
                }
                DeviceExtCabinetDoorDto dto = new DeviceExtCabinetDoorDto();
                dto.setStatus(cabinetStatus.getCode());
                dto.setCabinetSno(device.getSno());
                dto.setSerial(door.getIndex());
                dto.setBarCode(sn);
                dto.setIsBatteryInside(sn == null ? 0 : 1);
                dto.setPower(door.getEnergy_left() == null ? null : door.getEnergy_left().intValue());
                BoliweiLockStatus dLock = BoliweiLockStatus.getByMassage(door.getD_locker());
                if(dLock!=null)dto.setDoorLock(dLock.getCode());
                BoliweiLockStatus bLock = BoliweiLockStatus.getByMassage(door.getB_locker());
                if(bLock!=null)dto.setBatteryLock(bLock.getCode());
                list.add(dto);
            }
            page.setRecords(list);
            page.setTotal(doors.size());
        }
        return page;
    }

    // public boolean handleDoorState(String cabinetSno, BoliweiStateAParam.Door doorFromRedis, BoliweiStateAParam.Door doorFromCloud,
    //         DeviceExtBatteryDto batteryFromDb, Date time, List<DeviceExtBattery> batteryListForUpdate, List<String> batteryBarCodeListOutOfCabinet) {
    //     String batterySno = null;
    //
    //     if(doorFromCloud.getD_locker().equals(BoliweiLockStatus.LOCKED.getMessage())){
    //         redisService.deleteOpenDoor(cabinetSno, doorFromCloud.getIndex());
    //     }
    //
    //     if (BoliweiUtil.isBlankOrNull(doorFromCloud.getSn())){
    //         if (doorFromRedis != null && !BoliweiUtil.isBlankOrNull(doorFromRedis.getSn())) {
    //             // 柜子从有电池到无电池，更新归属字段
    //             log.info("电站{}的门{}从有电池到无电池，旧电池{}更新归属字段", cabinetSno, doorFromCloud.getIndex(), doorFromRedis.getSn());
    //             batteryBarCodeListOutOfCabinet.add(doorFromRedis.getSn());
    //         }
    //     }else {
    //         if (batteryFromDb == null) {
    //             log.info("battery not exist bar_code {}", doorFromCloud.getSn());
    //             deviceExtBatteryService.saveBarCode(doorFromCloud.getSn());
    //             batteryFromDb = deviceExtBatteryDao.getByBarCode(doorFromCloud.getSn()).get(0);
    //         }
    //         batterySno = batteryFromDb.getSno();
    //
    //         DeviceExtBattery batteryForUpdate = new DeviceExtBattery();
    //         batteryForUpdate.setSno(batterySno);
    //         batteryForUpdate.setUtime(time);
    //
    //         if (doorFromRedis == null || BoliweiUtil.isBlankOrNull(doorFromRedis.getSn())) {
    //             // 柜子从无到有电池，或者从空到有电池，则需要执行还电池逻辑
    //             log.info("电站{}的门{}从空到有电池，新电池{}执行订单结束逻辑", cabinetSno, doorFromCloud.getIndex(), doorFromCloud.getSn());
    //             returnBattery(cabinetSno, doorFromCloud, time, batteryFromDb);
    //             batteryForUpdate.setCabinetSno(cabinetSno);
    //         }else if(BoliweiLockStatus.OPENED.getMessage().equals(doorFromRedis.getD_locker())
    //                 && BoliweiLockStatus.LOCKED.getCode().equals(doorFromCloud.getD_locker())){
    //             // 柜门开，没拿电池，又关上，执行退款
    //             log.info("电站{}的门{}开了，没拿电池，又关上，执行退款", cabinetSno, doorFromCloud.getIndex());
    //             refund(doorFromCloud, batteryFromDb);
    //         }
    //
    //         if (doorFromCloud.getEnergy_left() != null) {
    //             Integer power = doorFromCloud.getEnergy_left().intValue();
    //             // 更新redis里面的电池电量，供小程序查询，
    //             // 柜子上报电量时，电池可能从没上过线，没有对应的mac
    //             // 这时候用电池的序列号来做缓存的key。
    //             String cacheKey = batteryFromDb.getMac() == null ? batteryFromDb.getBarCode() : batteryFromDb.getMac();
    //             JSONObject currentStatus = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, cacheKey);
    //             if (currentStatus == null) {
    //                 currentStatus = new JSONObject();
    //             }
    //             if (!currentStatus.containsKey("battery_soc")
    //                     || !power.equals(currentStatus.getInteger("battery_soc"))) {
    //                 currentStatus.put("battery_soc", power);
    //                 redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_BATTERY_PK, cacheKey, currentStatus);
    //             }
    //         }
    //     }
    //
    //     return true;
    // }
    //
    // private void returnBattery(String cabinetSno, BoliweiStateAParam.Door door, Date time, DeviceExtBatteryDto battery) {
    //     // 归还电池
    //     OrderExtCabinetDto orderExtCabinetDto = orderExtCabinetService.getLastOrderOfBattery(battery.getSno());
    //     if (orderExtCabinetDto != null) {
    //         if (Objects.equals(orderExtCabinetDto.getOrderStatus(), OrderStatus.USING.getCode())) {
    //             log.info("Order {} will finish, Battery {} is returned", orderExtCabinetDto.getOrderNo(), battery.getBarCode());
    //             OrderBase orderBase = orderBaseService.selectById(orderExtCabinetDto.getOrderNo());
    //             Integer soFastTime = 5;
    //             if ((System.currentTimeMillis() - orderBase.getPayTime().getTime()) / 1000 < soFastTime) {
    //                 log.info("用户在{}秒钟内退还电池，当作没用过，执行退款，订单{}的下单时间是{}，电池{}", soFastTime,
    //                         orderExtCabinetDto.getOrderNo(), orderBase.getPayTime(), battery.getBarCode());
    //                 refund(door, orderBase);
    //                 return;
    //             }
    //             orderDataFlowService.saveFinishData(orderBase, JSONObject.toJSONString(door));
    //             orderBaseService.updateOrderStatusAndHandle(orderExtCabinetDto.getOrderNo(), OrderStatus.FINISH.getCode());
    //             // 查一下是否有订单需要自动执行换电池
    //             OrderBase nextOrder = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
    //                     .eq("renew_order_no", orderExtCabinetDto.getOrderNo())
    //                     .eq("amount", 0d));
    //             if (nextOrder != null) {
    //                 // 自动换电
    //                 log.info("自动换电，上一张订单{},下一张订单{}", orderBase.getOrderNo(), nextOrder.getOrderNo());
    //                 orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYING.getCode());
    //                 nextOrder.setPayTime(new Date());
    //                 orderBaseService.updateOrderStatusAndHandle(nextOrder, OrderStatus.PAYED.getCode());
    //             }
    //         }
    //         if (orderExtCabinetDto.getReturnCabinetSno() == null) {
    //             OrderExtCabinet returnCabinet = new OrderExtCabinet();
    //             returnCabinet.setOrderNo(orderExtCabinetDto.getOrderNo());
    //             returnCabinet.setReturnCabinetSno(cabinetSno);
    //             returnCabinet.setReturnDoorSerial(door.getIndex());
    //             returnCabinet.setReturnTime(time);
    //             orderExtCabinetService.updateById(returnCabinet);
    //         }
    //     }
    // }
    //
    // private void refund(BoliweiStateAParam.Door door, DeviceExtBatteryDto battery){
    //     OrderExtCabinetDto orderExtCabinetDto = orderExtCabinetService.getLastOrderOfBattery(battery.getSno());
    //     if (orderExtCabinetDto != null &&
    //             Objects.equals(orderExtCabinetDto.getOrderStatus(), OrderStatus.USING.getCode())) {
    //         log.info("用户开门没拿电池，又关上了，订单{}，电池{}，门{}，需要退款", orderExtCabinetDto.getOrderNo(), battery.getBarCode(), door.getIndex());
    //         OrderBase orderBase = orderBaseService.selectById(orderExtCabinetDto.getOrderNo());
    //         refund(door, orderBase);
    //     }
    // }
    //
    // private void refund(BoliweiStateAParam.Door door, OrderBase orderBase){
    //     orderDataFlowService.saveAbnormalData(orderBase, OrderDataFlowRoute.DEVICE_TO_SERVER,
    //             JSONObject.toJSONString(door), OrderAbnormalReason.USER_WRONG_OPERATE.getDescription());
    //     // 设置订单异常
    //     orderBaseService.handleAbnormalOrder(orderBase, OrderAbnormalReason.USER_WRONG_OPERATE);
    //     // 执行退款
    //     refundApplyService.refund(orderBase);
    // }
}
