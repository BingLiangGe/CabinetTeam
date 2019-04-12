package com.gizwits.lease.order.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.SqlHelper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.*;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.boliwei.BoliweiCtrlACParam;
import com.gizwits.lease.boliwei.BoliweiCtrlAParam;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.card.dto.CardConsumeDto;
import com.gizwits.lease.card.entity.CardReceiveRecord;
import com.gizwits.lease.card.service.CardService;
import com.gizwits.lease.conf.entity.SysLeisureTime;
import com.gizwits.lease.conf.service.SysLeisureTimeService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.entity.*;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.vo.DeviceUsingVo;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.enums.RateType;
import com.gizwits.lease.enums.WorkOrderType;
import com.gizwits.lease.event.BindGizwitsDeviceEvent;
import com.gizwits.lease.event.WxPayCallbackEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.install.entity.InstallFeeOrder;
import com.gizwits.lease.install.entity.InstallFeeRule;
import com.gizwits.lease.install.service.InstallFeeOrderService;
import com.gizwits.lease.install.service.InstallFeeRuleService;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.message.entity.MessageTemplate;
import com.gizwits.lease.message.service.MessageTemplateService;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.dto.*;
import com.gizwits.lease.order.entity.*;
import com.gizwits.lease.order.entity.dto.EarlyEndDto;
import com.gizwits.lease.order.service.*;
import com.gizwits.lease.order.vo.AppOrderChargeVo;
import com.gizwits.lease.order.vo.AppOrderDetailVo;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.dto.AppServiceModeDetailDto;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import com.gizwits.lease.product.dto.ProductServiceModeDetailForAppDto;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.entity.ProductCommandConfig;
import com.gizwits.lease.product.entity.ProductServiceDetail;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.ProductCommandConfigService;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.product.service.ProductServiceDetailService;
import com.gizwits.lease.product.service.ProductServiceModeService;
import com.gizwits.lease.product.vo.AppProductServiceDetailVo;
import com.gizwits.lease.product.vo.ProductServiceDetailVo;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.trade.service.TradeAlipayService;
import com.gizwits.lease.trade.service.TradeBaseService;
import com.gizwits.lease.trade.service.TradeWeixinService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCard;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.UserChargeCardService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.CalendarUtils;
import com.gizwits.lease.utils.TimeUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
@Service
public class OrderBaseServiceImpl extends ServiceImpl<OrderBaseDao, OrderBase> implements OrderBaseService {

    private static Logger loggerOrder = LoggerFactory.getLogger("ORDER_LOGGER");

    @Autowired
    private OrderBaseDao orderBaseDao;

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    //syh
    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

    @Autowired
    private TradeBaseService tradeBaseService;

    @Autowired
    TradeWeixinService tradeWeixinService;

    @Autowired
    private OrderStatusFlowService orderStatusFlowService;

    @Autowired
    private OrderExtByQuantityService orderExtByQuantityService;

    @Autowired
    private ProductServiceDetailService productServiceDetailService;

    @Autowired
    private ProductServiceModeService productServiceModeService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private OrderPayRecordService orderPayRecordService;

    @Autowired
    private OrderExtByTimeService orderExtByTimeService;

    //syh 自动载入充电柜下单服务
    @Autowired
    private OrderChargeByTimeService orderChargeByTimeService;

    //syh
    @Autowired
    private DeviceChargeService deviceChargeService;

    @Autowired
    TradeAlipayService tradeAlipayService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWxExtService userWxExtService;

    @Autowired
    private ProductCommandConfigService productCommandConfigService;

    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private ProductService productService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private OperatorService operatorService;

    @Autowired
    private MessageTemplateService messageTemplateService;

    @Autowired
    private UserChargeCardService userChargeCardService;

    @Autowired
    private CardService cardService;

    @Autowired
    private InstallFeeRuleService installFeeRuleService;
    @Autowired
    private InstallFeeOrderService installFeeOrderService;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private OrderDataFlowService orderDataFlowService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private SysLeisureTimeService sysLeisureTimeService;

    public boolean checkDevice(String sno){
        User user = userService.getCurrentUser();
        //查询是否有可用订单
        OrderBase orderBase = getUsingOrderByOpenid(sno,user.getOpenid());
        DeviceCharge deviceCharge = deviceChargeService.getDeviceChargeInfoBySno(sno);

        if(DeviceStatus.FAULT.getCode() == deviceCharge.getWorkStatus() && ParamUtil.isNullOrEmptyOrZero(orderBase)){
            return false;
        }
        return true;
    }


    /**
     * 充电柜，支付之前计算费用
     * zsy
     * @param sno
     * @return
     */
    public AppOrderChargeVo getAppOrderChargeVo(String sno){

        loggerOrder.info("查询使用中的订单.baobao");
        User user = userService.getCurrentUser();
        OrderBase orderBase = getUsingOrderByUserID(user.getId());

        loggerOrder.info("order:" + orderBase.getOrderNo());

        //修改OrderChargeByTime
        OrderChargeByTime orderChargeByTime = updateOrderChargeByTime(orderBase);

        AppOrderChargeVo appOrderChargeVo = new AppOrderChargeVo();

        appOrderChargeVo.setOrderNo(orderBase.getOrderNo());

        appOrderChargeVo.setTmCharge(new BigDecimal(orderChargeByTime.getTmCharge()));//用户实际充电时长

        appOrderChargeVo.setTmStorage(new BigDecimal(orderChargeByTime.getTmStorage()));//用户实际储物时长,保留两位小数

        appOrderChargeVo.setPriceCharge(new BigDecimal(orderChargeByTime.getPriceCharge()));//充电单价

        appOrderChargeVo.setPriceStorage(new BigDecimal(orderChargeByTime.getPriceStorage()));//储物单价

        appOrderChargeVo.setAmountCharge(new BigDecimal(orderChargeByTime.getAmountCharge()));//充电总价格

        appOrderChargeVo.setAmountStorage(new BigDecimal(orderChargeByTime.getAmountStorage()));//储物总价格

        //充电结束时间
        appOrderChargeVo.setChargeEndTime(orderChargeByTime.getChargeEndTime());
        //免费储物结束时间
        appOrderChargeVo.setFreeStorageEndTime(orderChargeByTime.getFreeStorageEndTime());
        //闲时储物累计时长(分钟)
        appOrderChargeVo.setFreeStorageTime(new BigDecimal(orderChargeByTime.getFreeStorageTime()));
        //忙时累计时长(分钟)
        appOrderChargeVo.setBusyStorageTime(new BigDecimal(orderChargeByTime.getBusyStorageTime()));
        //忙时累计金额(元)
        appOrderChargeVo.setAmountBusyTime(new BigDecimal(orderChargeByTime.getAmountBusyTime()));
        //闲时储物费用
        appOrderChargeVo.setAmountFreetime(new BigDecimal(orderChargeByTime.getAmountFreeTime()));

        appOrderChargeVo.setAmountTotal(new BigDecimal(orderChargeByTime.getAmountTotal()));

        //syh 2018.10.07 处理收费异常问题
        /* ------------------------ start ------------------------------- */
        /*Double currentOrderAmount = appOrderChargeVo.getAmountTotal().doubleValue();
        Double initOrderAmount = orderBase.getAmount();

        //syh bug (考虑到金额为0 的情况，为0 应该是刚下单又想开门的情况，这里最低支付0.01元)
        Double amount = 0.01;
        BigDecimal initOriginalPrice = new BigDecimal(0.01);
        BigDecimal originalPrice = BigDecimal.valueOf(appOrderChargeVo.getAmountTotal().doubleValue());

        if (currentOrderAmount > 0) {
            amount = currentOrderAmount;
            initOriginalPrice = originalPrice;
        }*/

        OrderBase orderBaseNew = null;

        /*if ((currentOrderAmount > initOrderAmount || currentOrderAmount < initOrderAmount) &&
                orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())) {*/
        //如果订单已进入支付，标识过期，创建新订单
        if (orderChargeByTime.getIsPay() == 1 && orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())) {
            ProductServiceDetail productServiceDetail = productServiceDetailService.getProductServiceDetail(orderBase.getServiceModeDetailId());
            //如果金额不相等，则设置旧订单为过期
            orderBase.setOrderStatus(OrderStatus.EXPIRE.getCode());
            updateById(orderBase);
            loggerOrder.info("旧订单设置过期{}", orderBase.getOrderNo());
            //创建新订单
            orderBaseNew = orderBase;
            orderBaseNew.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));
            orderBaseNew.setOrderStatus(OrderStatus.USING.getCode());
            orderBaseNew.setCtime(orderBase.getCtime());
            orderBaseNew.setAmount(orderChargeByTime.getAmountTotal());
            orderBaseNew.setOriginalPrice(new BigDecimal(orderChargeByTime.getAmountTotal()));
            orderBaseNew.setUtime(new Date());
            //下面是必须的，支付回调的时候要把第一次下单时候的订单号作为ctrl_number
            orderBaseNew.setRenewOrderNo(orderBase.getRenewOrderNo());
            insert(orderBaseNew);

            //插入新订单的order_charge_by_time
            OrderChargeByTime orderChargeByTimeNew = orderChargeByTime;
            orderChargeByTimeNew.setOrderNo(orderBaseNew.getOrderNo());
            //重置是否支付
            orderChargeByTimeNew.setIsPay(0);
            orderChargeByTimeService.insert(orderChargeByTimeNew);

            //插入新订单的order_ext_by_quantity

            OrderExtByQuantity orderExtByQuantity = new OrderExtByQuantity();
            orderExtByQuantity.setOrderNo(orderBaseNew.getOrderNo());
            orderExtByQuantity.setCtime(new Date());
            //修改过期后订单变为储物类型bug
            orderExtByQuantity.setQuantity(productServiceDetail.getNum());
            orderExtByQuantity.setPrice(productServiceDetail.getPrice());
            orderExtByQuantity.setServiceType(productServiceDetail.getServiceType());
            orderExtByQuantityService.insert(orderExtByQuantity);

            appOrderChargeVo.setOrderNo(orderBaseNew.getOrderNo());

        } else {
            //进入微信支付，标识订单为,修改order_charge_by_time
            orderChargeByTime.setIsPay(1);
            orderChargeByTime.updateById();
        }

        /*if (orderBaseNew == null) {
            orderBase.setAmount(amount);
            orderBase.setOriginalPrice(initOriginalPrice);
            orderBase.setUtime(new Date());
            updateById(orderBase);
        }*/
        return appOrderChargeVo;
    }

    /**
     * 更新OrderChargeByTime，修改储物时长、充电时长、更新时间等字段
     * @param orderBase
     * @return
     */
    @Override
    public OrderChargeByTime updateOrderChargeByTime(OrderBase orderBase) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat format_fen = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        OrderChargeByTime orderChargeByTime = orderChargeByTimeService.findOrderChargeInfo(orderBase.getOrderNo());
        loggerOrder.info("用户订单详情：{}", JSONObject.toJSONString(orderChargeByTime));
        if (Objects.isNull(orderChargeByTime)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        //更新order_charge_by_time表
        Date endTime = new Date();

        //设置停止计时时间
        orderChargeByTime.setEndTime(endTime);

        //TODO 延续订单时候的单价计算
        Double priceStorage = orderChargeByTime.getPriceStorage();//储物单价(元/分钟)
        Double priceCharge = orderChargeByTime.getPriceCharge();//充电单价(元/分钟)

        //设置实际充电时长(分钟)
        DeviceChargeCabinetDoor deviceChargeCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(orderBase.getSno(), orderBase.getIdx());

        //syh bug -- 如果是储物，则不计算充电费用
        //syh bug （如果是储物，则不计算充电时长.理论上工控板会清零，但是实际上不会，会一直计时，所以这里需要做处理) --后面底层软件又处理好了。。。

        //TODO 先取上一次的数据，再做更新
        Integer tmCharge = orderChargeByTime.getTmCharge();//实际充电时长(分钟)
        Integer tmStorage = orderChargeByTime.getTmStorage();//实际储物时长(分钟)
        Integer freeStorageTime = orderChargeByTime.getFreeStorageTime();//闲时储物累计时长(分钟)
        Integer busyStorageTime = orderChargeByTime.getBusyStorageTime();//忙时累计储物时长(分钟)


        double tmStorageFree = orderChargeByTime.getTmStorageFree();//闲时时长(小时)
        double amountCharge = orderChargeByTime.getAmountCharge();//充电累计金额,元
        double amountStorage = orderChargeByTime.getAmountStorage();//储物累计金额,元
        double amountFreeTime = orderChargeByTime.getAmountFreeTime();//闲时储物费(元)
        double amountBusyTime = orderChargeByTime.getAmountBusyTime();//忙时累计金额(元)
        double amountTotal = orderChargeByTime.getAmountTotal();//总额

        if (orderBase.getTm() == 0) {
            tmCharge = 0;
            amountCharge = 0d;

        } else {
            if (orderBase.getTm() == 31) {//充满模式   充电时间加1分钟
                tmCharge = deviceChargeCabinetDoor.getTm() + 1;//实际充电时长(分钟)
            } else {
                tmCharge = deviceChargeCabinetDoor.getTm();//实际充电时长(分钟)
            }
            amountCharge = priceCharge * tmCharge / 60;//实际充电总金额
            loggerOrder.info("充电单价：{},实际充电金额：{}", priceCharge, amountCharge);
            amountCharge = new BigDecimal(amountCharge).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            loggerOrder.info("转换后，实际充电金额：{}", amountCharge);
        }

        //实际充电时长(分钟)
        orderChargeByTime.setTmCharge(tmCharge);
        //实际充电总金额
        orderChargeByTime.setAmountCharge(amountCharge);
        /**
         *  闲忙时计算
         */
        //取订单创建时间为开始充电时间
        Date startTime = orderBase.getCtime();
        Date chargeEndTime = CalendarUtils.addDateMinut(startTime, tmCharge);
        //充电开始时间
        orderChargeByTime.setStartTime(startTime);
        //充电结束时间
        orderChargeByTime.setChargeEndTime(chargeEndTime);

        //TODO 免费储物开始时间，结束时间
        Date freeStorageStartTime = chargeEndTime;  //免费储物开始时间以充电结束时间开始计算
        Date freeStorageEndTime = CalendarUtils.addDateMinut(chargeEndTime, 60);//免费储物结束时间
        loggerOrder.info("模式==》{} ，充电时长：{} ， endTime: {} , 充电结束时间chargeEndTime：{}, 免费储物时间开始：{} ,免费储物时间结束：{}",
                orderBase.getTm(),
                tmCharge,
                format.format(endTime),
                format.format(chargeEndTime),
                format.format(freeStorageStartTime),
                format.format(freeStorageEndTime));

        if (orderBase.getTm() == 0) {//储物模式，没有免费储物时长,只计算储物费
            loggerOrder.warn("进入tm=0 模式0");

            freeStorageTime = getOrderfreeTimeToMinute(startTime, endTime);

            //忙时累计时长(分钟) = 订单结束时间 - 开始时间  - 闲时时长
            loggerOrder.info("订单结束时间：{}, 开始时间：{}，订单时长：{} ,/1000/60 = {} ,- 闲时时长：{}", format.format(endTime), format.format(startTime), (endTime.getTime() - startTime.getTime()), ((endTime.getTime() - startTime.getTime()) / 1000 / 60), freeStorageTime);
            busyStorageTime = (int) ((endTime.getTime() - startTime.getTime()) / 1000 / 60 - freeStorageTime);
            if (busyStorageTime < 0) {
                busyStorageTime = 0;
            }
            loggerOrder.info("储物模式=>忙时累计时长：{}", busyStorageTime);
            freeStorageStartTime = null;
            freeStorageEndTime = null;
        } else if (orderBase.getTm() == 31) {  //充满模式
            //默认场景  订单结束时间 <= 免费储物开始时间(即充电结束时间) ， 即，电池还在充电，用户开仓的场景
            /*if (endTime.getTime() <= freeStorageStartTime.getTime()) {// 订单结束时间 <= 免费储物开始时间(即充电结束时间) ， 即，电池还在充电，用户开仓的场景
                //充电结束时间
                orderChargeByTime.setChargeEndTime(endTime);

            }*/
            if (endTime.before(freeStorageEndTime)) { //储物 + 免费储物   订单结束时间 <= 免费储物结束时间 (即充电结算时间+60)   ， 即，电池已充满，在免费储物60分钟内，开仓场景。
                loggerOrder.warn("进入tm=31 模式2");
                //充电结束时间
                orderChargeByTime.setChargeEndTime(chargeEndTime);
                //充电满一小时才给免费储物时间
                if (tmCharge > 59) {
                    //免费开始时间
                    freeStorageStartTime = chargeEndTime;
                    //免费结束时间
                    freeStorageEndTime = endTime;
                } else {
                    freeStorageStartTime = null;
                    freeStorageEndTime = null;
                }
            } else if (endTime.after(freeStorageEndTime)) { //储物 + 免费储物 + 储物费 充电结算时间+60 < 订单结束时间 ， 即，电池已充满，在免费储物60分钟之后，再开仓场景。
                loggerOrder.warn("进入tm=31 模式3");
                //充电结束时间
                orderChargeByTime.setChargeEndTime(chargeEndTime);
                //充电满一小时才给免费储物时间
                if (tmCharge > 59) {
                    freeStorageStartTime = chargeEndTime;
                    //freeStorageEndTime = freeStorageEndTime;
                    //闲时储物时长(分钟) ，免费储物一小时  从免费结束时间开始计算闲时忙时
                    freeStorageTime = getOrderfreeTimeToMinute(freeStorageEndTime, endTime);
                    //忙时累计时长(小时) = 订单结束时间 - 充电时间  - 闲时时长 - 1
                    busyStorageTime = (int) ((endTime.getTime() - chargeEndTime.getTime()) / 60 / 1000 - freeStorageTime - 60);
                } else { //没有免费储物时间
                    freeStorageStartTime = null;
                    freeStorageEndTime = null;
                    //闲时储物时长(分钟)
                    freeStorageTime = getOrderfreeTimeToMinute(chargeEndTime, endTime);
                    //忙时累计时长(小时) = 订单结束时间 - 充电时间  - 闲时时长
                    busyStorageTime = (int) ((endTime.getTime() - chargeEndTime.getTime()) / 60 / 1000 - freeStorageTime);

                }
                if (busyStorageTime < 0) {
                    busyStorageTime = 0;
                }
            }
        } else {  // 其他模式充时间 不加 1
            //默认场景  订单结束时间 <= 免费储物开始时间(即充电结束时间) ， 即，电池还在充电，用户开仓的场景
            /*if (endTime.getTime() <= freeStorageStartTime.getTime()) {// 订单结束时间 <= 免费储物开始时间(即充电结束时间) ， 即，电池还在充电，用户开仓的场景
                loggerOrder.warn("进入模式1");
                //充电结束时间
                orderChargeByTime.setChargeEndTime(endTime);

            } */
            if (endTime.before(freeStorageEndTime)) { //储物 + 免费储物   订单结束时间 <= 免费储物结束时间 (即充电结算时间+60)   ， 即，电池已充满，在免费储物60分钟内，开仓场景。
                loggerOrder.warn("进入模式2");
                //充电结束时间
                orderChargeByTime.setChargeEndTime(chargeEndTime);
                //充电满一小时才给免费储物时间
                if (tmCharge >= (orderBase.getTm() * 30)) {
                    //免费开始时间
                    freeStorageStartTime = chargeEndTime;
                    //免费结束时间
                    freeStorageEndTime = endTime;
                } else {
                    freeStorageStartTime = null;
                    freeStorageEndTime = null;
                }
            } else if (endTime.after(freeStorageEndTime)) { //储物 + 免费储物 + 储物费 充电结算时间+60 < 订单结束时间 ， 即，电池已充满，在免费储物60分钟之后，再开仓场景。
                loggerOrder.warn("进入模式3");
                //充电结束时间
                orderChargeByTime.setChargeEndTime(chargeEndTime);
                //充电满一小时才给免费储物时间
                if (tmCharge >= (orderBase.getTm() * 30)) {
                    freeStorageStartTime = chargeEndTime;
                    //闲时储物时长(分钟) ，免费储物一小时  从免费结束时间开始计算闲时忙时
                    freeStorageTime = getOrderfreeTimeToMinute(freeStorageEndTime, endTime);
                    //忙时累计时长(小时) = 订单结束时间 - 充电时间  - 闲时时长 - 1
                    busyStorageTime = (int) ((endTime.getTime() - chargeEndTime.getTime()) / 60 / 1000 - freeStorageTime - 60);
                } else { //没有免费储物时间
                    freeStorageStartTime = null;
                    freeStorageEndTime = null;
                    //闲时储物时长(分钟)
                    freeStorageTime = getOrderfreeTimeToMinute(chargeEndTime, endTime);
                    //忙时累计时长(小时) = 订单结束时间 - 充电时间  - 闲时时长
                    busyStorageTime = (int) ((endTime.getTime() - chargeEndTime.getTime()) / 60 / 1000 - freeStorageTime);
                }
                if (busyStorageTime < 0) {
                    busyStorageTime = 0;
                }
            }
        }
        if (freeStorageStartTime != null) {
            //免费储物开始时间(充电结束时间)
            orderChargeByTime.setFreeStorageStartTime(freeStorageStartTime);
        }
        if (freeStorageEndTime != null) {
            loggerOrder.info("免费储物结束时间-：{}", format.format(freeStorageEndTime));
            //免费储物结束时间
            orderChargeByTime.setFreeStorageEndTime(freeStorageEndTime);
        }

        //设置免费储物时长
        orderChargeByTime.setFreeStorageTime(freeStorageTime);

        //闲时储物费用 单价为忙时的一半
        amountFreeTime = freeStorageTime * (priceStorage / 2) / 60;
        amountFreeTime = new BigDecimal(amountFreeTime).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
        loggerOrder.info("闲时单价：{},闲时价格：{}", (priceStorage / 2), amountFreeTime);

        orderChargeByTime.setAmountFreeTime(amountFreeTime); //设置忙时累计金额(元)

        orderChargeByTime.setBusyStorageTime(busyStorageTime);//设置忙时累计储物时长(分钟)
        //忙时累计金额(元)
        amountBusyTime = busyStorageTime * priceStorage / 60;
        amountBusyTime = new BigDecimal(amountBusyTime).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
        loggerOrder.info("忙时单价：{},忙时价格：{}", priceStorage, amountBusyTime);
        orderChargeByTime.setAmountBusyTime(amountBusyTime);

        //计算储物时长（秒）(去掉免费一小时) = 订单结束时间 - 开始时间 - 充电时长 - 免费一小时
//        double interval = (endTime.getTime() - orderChargeByTime.getCtime().getTime() - deviceChargeCabinetDoor.getTm() * 60 * 1000 - 60 * 60 * 1000) / 1000;

        tmStorage = freeStorageTime + busyStorageTime; //闲时时长 + 忙时时长 = 实际储物时长(分钟)
        //设置实际储物时长(分钟)
        orderChargeByTime.setTmStorage(tmStorage);

        //实际储物费用 = 闲时费用 + 忙时费用
        amountStorage = amountBusyTime + amountFreeTime;
        amountStorage = new BigDecimal(amountStorage).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
        //总额 = 充电 + 储物w
        if (orderBase.getTm() == 0) {
            amountTotal = amountStorage;
            if (amountTotal == 0.0) { //0.01bug
                amountTotal = 0.01d;
            }
        } else {
            amountTotal = amountCharge + amountStorage;
            if (amountTotal == 0.0) {//0，01bug
                amountTotal = 0.01d;
            }
        }
        amountTotal = new BigDecimal(amountTotal).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
        orderChargeByTime.setUtime(endTime);//设置更新时间
        orderChargeByTime.setAmountCharge(amountCharge);//设置实际充电费用
        orderChargeByTime.setAmountStorage(amountStorage);//设置实际储物费用
        orderChargeByTime.setAmountTotal(amountTotal);//设置实际价格
        orderChargeByTime.setUtime(endTime);
        //orderChargeByTime.updateById();
        orderChargeByTimeService.updateById(orderChargeByTime);

        //修改order_base值
        orderBase.setAmount(orderChargeByTime.getAmountTotal());
        orderBase.setOriginalPrice(new BigDecimal(orderChargeByTime.getAmountTotal()));
        orderBase.setUtime(endTime);
        updateById(orderBase);

        return orderChargeByTime;


    }

    public OrderBase getOrderBaseByTradeNo(String tradeNo) {
        if (ParamUtil.isNullOrEmpty(tradeNo)) {
            return null;
        }
        return orderBaseDao.findByTradeNo(tradeNo);
    }

    /**
     * 获取订单中该设备仓门是否有未结束的订单
     */
    @Override
    public OrderBase getUsingOrderByDeviceIdx(String mac, Integer idx) {
        if (StringUtils.isBlank(mac)) {
            return null;
        }
        return orderBaseDao.findByDeviceIdAndIdx(mac, idx);
    }

    /**
     * 获取设备最近的一个使用中订单
     */
    @Override
    public OrderBase getDeviceLastUsingOrder(String deviceId) {
        if (StringUtils.isBlank(deviceId)) {
            return null;
        }
        return orderBaseDao.findByDeviceIdAndStatus(deviceId, OrderStatus.USING.getCode());
    }

    /**
     * 获取设备上指定状态的最新订单
     *
     * @param deviceId
     * @param status
     * @return
     */
    @Override
    public OrderBase getDeviceLastOrderByStatus(String deviceId, Integer status) {
        if (StringUtils.isBlank(deviceId)) {
            return null;
        }
        return orderBaseDao.findByDeviceIdAndStatus(deviceId, status);
    }

    @Override
    public OrderBase getOrderBaseByOrderNo(String orderNo) {
        return selectById(orderNo);
    }

    @Override
    public Page<OrderListDto> getOrderListDtoPage(OrderQueryDto orderQueryDto) {
        Pageable<OrderQueryDto> pageable = new Pageable<>();
        pageable.setCurrent(orderQueryDto.getCurrentPage());
        pageable.setSize(orderQueryDto.getPagesize());
        pageable.setQuery(orderQueryDto);
        return getOrderListDtoPage(pageable);
    }

    @Override
    public Page<OrderListDto> getOrderListDtoPageForBattery(OrderQueryDto orderQueryDto) {
        if (StringUtils.isNotBlank(orderQueryDto.getBarCode())) {
            EntityWrapper<DeviceExtBattery> wrapper = new EntityWrapper<>();
            wrapper.like("bar_code", String.format("%%%s%%", orderQueryDto.getBarCode()));
            Page<DeviceExtBattery> batteryPage = new Page<>(0, 100);
            SqlHelper.fillWrapper(batteryPage, wrapper);
            List<DeviceExtBattery> batteries = deviceExtBatteryDao.selectPage(batteryPage, wrapper);
            if (com.gizwits.lease.utils.ObjectUtils.isNullOrEmpty(batteries)) {
                return empty(orderQueryDto.getCurrentPage(), orderQueryDto.getPagesize());
            }
            orderQueryDto.setSnos(batteries.stream().map(DeviceExtBattery::getSno).collect(Collectors.toList()));
        } else if (StringUtils.isNotBlank(orderQueryDto.getLeaseLocation())) {
            orderQueryDto.setSnos(deviceExtBatteryDao.selectBatterySnoByName(orderQueryDto.getLeaseLocation(), 0, 100));
            if (com.gizwits.lease.utils.ObjectUtils.isNullOrEmpty(orderQueryDto.getSnos())) {
                return empty(orderQueryDto.getCurrentPage(), orderQueryDto.getPagesize());
            }
        }
        if (orderQueryDto.getSno() != null && StringUtils.isBlank(orderQueryDto.getSno())) {
            orderQueryDto.setSno(null);
        }
        Page<OrderListDto> page = getOrderListDtoPage(orderQueryDto);

        if (!com.gizwits.lease.utils.ObjectUtils.isNullOrEmpty(page.getRecords())) {
            DeviceExtBatteryQueryDto queryDto = new DeviceExtBatteryQueryDto();
            queryDto.setSnos(page.getRecords().stream().map(r -> r.getOrderBaseListDto().getSno()).collect(Collectors.toList()));
            List<DeviceExtBatteryDto> batteryDtos = deviceExtBatteryDao.list(queryDto, 0, page.getRecords().size());
            Map<String, DeviceExtBatteryDto> batteryDtoMap = batteryDtos.stream().collect(Collectors.toMap(dto -> dto.getSno(), dto -> dto));
            page.getRecords().forEach(item -> {
                DeviceExtBatteryDto dto = batteryDtoMap.get(item.getOrderBaseListDto().getSno());
                if (dto != null) {
                    item.setBarCode(dto.getBarCode());
                    item.setBatteryMac(dto.getMac());
                    item.setLeaseLocation(dto.getCabinetName());
                }
            });
        }
        return page;
    }

    private Page<OrderListDto> empty(int current, int size) {
        Page<OrderListDto> page = new Page();
        page.setCurrent(current);
        page.setSize(size);
        page.setTotal(0);
        page.setRecords(null);
        return page;
    }

    public Page<OrderListDto> getOrderListDtoPage(Pageable<OrderQueryDto> pageable) {
        OrderQueryDto query = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        query.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        query.setEnd(pageable.getCurrent() * pageable.getSize());
        query.setPagesize(pageable.getSize());
        List<OrderBaseListDto> orderBaseListDtos = orderBaseDao.listPage(query);
        List<OrderListDto> orderListDtos = new ArrayList<>();

        for (OrderBaseListDto o : orderBaseListDtos) {
            OrderListDto orderListDto = new OrderListDto();
            orderListDto.setOrderBaseListDto(o);
            String status = OrderStatus.getMsg(o.getStatus());
            orderListDto.setOrderStatus(status);
            orderListDto.setDeviceName(o.getDeviceName());//设置站点名称
            orderListDto.setLeaseLocation(o.getDeviceLaunchArea());
            orderListDto.setPayTypeDesc(PayType.getName(Integer.parseInt(o.getPayType())));
            if (o.getAbnormalReason() != null) {
                if (Objects.nonNull(o.getRemark())) {
                    orderListDto.setAbnormalReasonDesc(o.getRemark());
                } else {
                    orderListDto.setAbnormalReasonDesc(OrderAbnormalReason.get(o.getAbnormalReason()).getDescription());
                }
            }
            orderListDtos.add(orderListDto);
        }
        Page<OrderListDto> page = new Page<>();
        page.setSize(pageable.getSize());
        page.setCurrent(pageable.getCurrent());
        page.setRecords(orderListDtos);
        page.setTotal(orderBaseDao.findTotalSize(query));
        return page;
    }

    @Override
    public PageOrderAppList<OrderListDto> getOrderAppListDtoPage(OrderQueryDto orderQueryDto) {
        Integer currentPage = orderQueryDto.getCurrentPage();
        Integer pageSize = orderQueryDto.getPagesize();
        Integer begin = (currentPage - 1) * pageSize;
        Integer end = currentPage * pageSize;
        orderQueryDto.setBegin(begin);
        orderQueryDto.setEnd(end);

       /* SysUser sysUser = sysUserService.getCurrentUser();
        orderQueryDto.setOperatorAccountId(sysUser.getId());*/
        User user = userService.getCurrentUser();
        orderQueryDto.setUserId(user.getId());
        // Integer[] orderStatuss = {OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode(), OrderStatus.REFUNDED.getCode()};

        List<OrderBaseListDto> orderBaseListDtos = orderBaseDao.appListPage(orderQueryDto);
        List<OrderListDto> orderListDtos = new ArrayList<>();

        for (OrderBaseListDto o : orderBaseListDtos) {
            OrderListDto orderListDto = new OrderListDto();
            orderListDto.setOrderBaseListDto(o);
            String status = OrderStatus.getOrderStatus(o.getStatus()).getMsg();
            orderListDto.setOrderStatus(status);
            String sno = o.getSno();
            if (!StringUtils.isEmpty(sno)) {
                Device device = deviceService.getDeviceInfoBySno(sno);
                if (!ParamUtil.isNullOrEmptyOrZero(device)) {
                    orderListDto.setDeviceName(device.getName());
                }
            }
            orderListDto.setPayTypeDesc(o.getPayType());
            //只需要列出下单的时候的收费情况
            OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(o.getOrderNo());
            if (orderExtByQuantity != null) {
                orderListDto.setDays(orderExtByQuantity.getQuantity() + "");
                orderListDto.setService_mode_unit(orderExtByQuantity.getUnit());
                orderListDto.setServiceModeType(orderExtByQuantity.getServiceType());
            }
            orderListDtos.add(orderListDto);
        }
        PageOrderAppList<OrderListDto> page = new PageOrderAppList<>();
        page.setSize(orderQueryDto.getPagesize());
        page.setCurrent(orderQueryDto.getCurrentPage());
        page.setRecords(orderListDtos);
        page.setTotal(orderBaseDao.findAppListTotalSize(orderQueryDto));

        Double totalPay = orderBaseDao.appListPaySum(orderQueryDto);
        page.setTotalPay(totalPay);
        return page;
    }

    @Override
    public OrderDetailDto orderDetail(OrderBase orderBase) {

        /**  运营前台查看订单详情时，更新数据库订单信息 */
        if(orderBase.getOrderStatus() == 4 )
            updateOrderChargeByTime(orderBase);

        OrderDetailDto orderDetailDto = createOrderDetailDto(orderBase);
        Device device = deviceService.selectById(orderBase.getSno());
        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());

        expandByDeviceAndQuantity(orderBase, orderDetailDto, device, orderExtByQuantity);
        orderDetailDto.setIdx(orderBase.getIdx());
        //orderDetailDto
        //取仓门状态、充电状态
        DeviceChargeCabinetDoor deviceChargeCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(orderBase.getSno(),orderBase.getIdx());
        orderDetailDto.setGateState(deviceChargeCabinetDoor.getGateStat());
        orderDetailDto.setChargeState(deviceChargeCabinetDoor.getChargeStat());
        //取各种金额、时间
        OrderChargeByTime orderChargeByTime = orderChargeByTimeService.selectById(orderBase.getOrderNo());

        orderDetailDto.setChargeTm(orderChargeByTime.getTmCharge());
        orderDetailDto.setAmountCharge(orderChargeByTime.getAmountCharge());
        orderDetailDto.setFreeStorageStartTime(orderChargeByTime.getFreeStorageStartTime());
        orderDetailDto.setFreeStorageEndTime(orderChargeByTime.getFreeStorageEndTime());
        //储物时长 = 闲时时长 + 忙时时长
        if(Objects.isNull(orderChargeByTime.getBusyStorageTime()) ){
            orderChargeByTime.setBusyStorageTime(0);
        }
        if(Objects.isNull(orderChargeByTime.getFreeStorageTime()) ){
            orderChargeByTime.setFreeStorageTime(0);
        }

        double storageTm = orderChargeByTime.getBusyStorageTime() + orderChargeByTime.getFreeStorageTime();
        orderDetailDto.setStorageTime(storageTm);
        //储物价格 = 闲时储物价格 + 忙时储物价格
//        if (orderChargeByTime.getAmountFreeTime() == null)
//            orderChargeByTime.setAmountFreeTime(0.0);
//        if(orderChargeByTime.getAmountBusyTime() == null)
//            orderChargeByTime.setAmountBusyTime(0.0);
//        double storageAmount = orderChargeByTime.getAmountFreeTime() + orderChargeByTime.getAmountBusyTime();
        orderDetailDto.setStorageAmount(orderChargeByTime.getAmountStorage());

        return orderDetailDto;
    }

    private void expandByDeviceAndQuantity(OrderBase orderBase, OrderDetailDto orderDetailDto, Device device, OrderExtByQuantity orderExtByQuantity) {
        orderDetailDto.setDeviceLaunchArea(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
        orderDetailDto.setLeaseLocation(device.getName());
        orderDetailDto.setDeviceName(device.getName());
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByQuantity)) {
            //只留充电时间
            String serviceType = /*orderExtByQuantity.getPrice() + "元"*/  orderExtByQuantity.getQuantity()+"" /*+ orderExtByQuantity.getUnit()*/;
            orderDetailDto.setServicetype(serviceType);
        }
        orderDetailDto.setServiceMode(orderBase.getServiceModeName());
        Date ctime = orderBase.getCtime();
        if (Objects.equals(orderBase.getOrderStatus(), OrderStatus.FINISH.getCode())) {

            Date utime = orderBase.getUtime();
            Long time = utime.getTime() - ctime.getTime();
            orderDetailDto.setDeviceUseTime(time);
        }

        if (Objects.equals(orderBase.getOrderStatus(), OrderStatus.USING.getCode())) {
            Date utime = new Date();
            Long time = utime.getTime() - ctime.getTime();
            orderDetailDto.setDeviceUseTime(time);
        }
    }

    private OrderDetailDto createOrderDetailDto(OrderBase orderBase) {
        OrderDetailDto orderDetailDto = new OrderDetailDto();
        orderDetailDto.setDeviceMac(orderBase.getMac());
        orderDetailDto.setOrderNo(orderBase.getOrderNo());
        orderDetailDto.setStatus(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        orderDetailDto.setOrderStatus(status);
        orderDetailDto.setOrderTime(orderBase.getCtime());
        orderDetailDto.setPay(orderBase.getAmount());

        orderDetailDto.setCardDiscount(orderBase.getCardDiscount());

        orderDetailDto.setPayTime(orderBase.getPayTime());
        Integer payTypeCode = orderBase.getPayType();
        orderDetailDto.setPayTypeCode(payTypeCode);
        String payType = PayType.getPayType(payTypeCode).getName();
        orderDetailDto.setPayType(payType);
        if (orderBase.getAbnormalReason() != null) {
            orderDetailDto.setAbnormalReasonDesc(OrderAbnormalReason.get(orderBase.getAbnormalReason()).getDescription());
        }
        orderDetailDto.setUserName(orderBase.getUserName());
        User userinfo = userService.selectById(orderBase.getUserId());
        if(Objects.nonNull(userinfo)){
            orderDetailDto.setMobile(userinfo.getMobile());
        }
        //归还时间 归还地点
        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(orderBase.getOrderNo());
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtCabinet)) {
            orderDetailDto.setReTurnTime(orderExtCabinet.getReturnTime());
            orderDetailDto.setRentalTime(orderExtCabinet.getRentalTime());
            Device device1 = deviceService.getDeviceInfoBySno(orderExtCabinet.getReturnCabinetSno());
            if (!ParamUtil.isNullOrEmptyOrZero(device1) && !ParamUtil.isNullOrEmptyOrZero(device1.getLaunchAreaId())) {
                orderDetailDto.setReturnPlace(device1.getName());
            }
        }
        return orderDetailDto;
    }

    public OrderAppDetailDto orderAppDetail(OrderBase orderBase) {
        OrderAppDetailDto orderDetailDto = new OrderAppDetailDto();
        orderDetailDto.setDeviceMac(orderBase.getMac());
        orderDetailDto.setOrderNo(orderBase.getOrderNo());
        orderDetailDto.setStatus(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        orderDetailDto.setOrderStatus(status);
        orderDetailDto.setOrderTime(orderBase.getCtime());
        orderDetailDto.setPay(orderBase.getAmount());
        orderDetailDto.setPayTime(orderBase.getPayTime());
        Integer payTypeCode = orderBase.getPayType();
        orderDetailDto.setPayTypeCode(payTypeCode);
        String payType = PayType.getPayType(payTypeCode).getName();
        orderDetailDto.setPayType(payType);
        orderDetailDto.setUserName(orderBase.getUserName());
        Device device = deviceService.selectById(orderBase.getSno());
        orderDetailDto.setDeviceLaunchArea(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
        orderDetailDto.setDeviceName(device.getName());
        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByQuantity)) {
            String serviceType = orderExtByQuantity.getPrice() + "元" + orderExtByQuantity.getQuantity() + orderExtByQuantity.getUnit();
            orderDetailDto.setServicetype(serviceType);
        }
        orderDetailDto.setServiceMode(orderBase.getServiceModeName());
        return orderDetailDto;
    }

    /**
     * 查找待分润的的订单
     */
    public List<OrderBase> getReadyForShareBenefit(String sno, Date lastExecuteTime) {
        return orderBaseDao.listReadyForShareBenefitOrder(lastExecuteTime, sno);
    }

    private OrderBase createOrderForWeiXin(ProductServiceDetail productServiceDetail, ProductServiceMode serviceMode, User user, Device device, SysUserExt sysUserExt) {
        //查询该用户是否有未完成支付的订单
//        List<OrderBase> unfinishOrderList = orderBaseDao.findByUserIdAndStatus(user.getId(), OrderStatus.USING.getCode());
//        if (unfinishOrderList != null && unfinishOrderList.size() > 0) {
//            loggerOrder.warn("====>>>用户[" + user.getOpenid() + "]存在未完成订单,不能下单");
//            LeaseException.throwSystemException(LeaseExceEnums.HAS_UNFINISH_ORDER);
//        }

        //查询该设备的收费模式详情
      /*  List<ProductServiceDetail> serviceDetailList = productServiceDetailService.getProductServiceDetailByServiceModelId(serviceMode.getId());
        if (ParamUtil.isNullOrEmptyOrZero(serviceDetailList)) {
            LeaseException.throwSystemException(LeaseExceEnums.SERVICE_MODE_CONFIG_ERROR);
        }
        //判断收费模式详情的serviceModeId与设备的seviceId是否一致
        if (!productServiceDetail.getServiceModeId().equals(device.getServiceId())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }*/

        return createOrderBase(productServiceDetail, serviceMode, user, device, sysUserExt.getSysUserId());
    }

    //syh 充电柜创建订单
    private OrderBase createOrderChargeForWeiXin(ProductServiceDetail productServiceDetail, PayOrderDto payOrderDto, ProductServiceMode serviceMode, User user, Device device, SysUserExt sysUserExt) {
        //查询该用户是否有未完成支付的订单
//        List<OrderBase> unfinishOrderList = orderBaseDao.findByUserIdAndStatus(user.getId(), OrderStatus.USING.getCode());
//        if (unfinishOrderList != null && unfinishOrderList.size() > 0) {
//            loggerOrder.warn("====>>>用户[" + user.getOpenid() + "]存在未完成订单,不能下单");
//            LeaseException.throwSystemException(LeaseExceEnums.HAS_UNFINISH_ORDER);
//        }

        //查询该设备的收费模式详情
      /*  List<ProductServiceDetail> serviceDetailList = productServiceDetailService.getProductServiceDetailByServiceModelId(serviceMode.getId());
        if (ParamUtil.isNullOrEmptyOrZero(serviceDetailList)) {
            LeaseException.throwSystemException(LeaseExceEnums.SERVICE_MODE_CONFIG_ERROR);
        }
        //判断收费模式详情的serviceModeId与设备的seviceId是否一致
        if (!productServiceDetail.getServiceModeId().equals(device.getServiceId())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }*/

        return createOrderChargeBase(productServiceDetail, payOrderDto, serviceMode, user, device, sysUserExt.getSysUserId());
    }

    /**
     * 根据收费模式，用户，设备，订单归属人创建订单
     *
     * @param productServiceDetail 收费模式
     * @param serviceMode
     * @param user                 用户
     * @param device               设备
     * @param sysUserId            订单归属人
     * @return
     */
    private OrderBase createOrderBase(ProductServiceDetail productServiceDetail, ProductServiceMode serviceMode, User user, Device device, Integer sysUserId) {
        OrderBase orderBase = new OrderBase();
        orderBase.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));
        orderBase.setCtime(new Date());
        orderBase.setSno(device.getSno());
        orderBase.setMac(device.getMac());
        //将收费模式详情的价格填上去
        BigDecimal price = new BigDecimal(productServiceDetail.getPrice()).setScale(2, BigDecimal.ROUND_HALF_UP);
        orderBase.setAmount(price.doubleValue());
        orderBase.setOriginalPrice(price);
        //将订单状态设置为创建状态
        orderBase.setOrderStatus(OrderStatus.INIT.getCode());
        orderBase.setServiceModeId(serviceMode.getId());
        orderBase.setServiceModeDetailId(productServiceDetail.getId());
        orderBase.setServiceModeName(serviceMode.getName());
        orderBase.setServiceModeDetailId(productServiceDetail.getId());
        orderBase.setLaunchAreaId(device.getLaunchAreaId());
        orderBase.setLaunchAreaName(device.getLaunchAreaName());
        orderBase.setUserId(user.getId());
        orderBase.setUserName(user.getNickname());

        if (device.getOwnerId() != null) {
            orderBase.setSysUserId(device.getOwnerId());
        } else {
            orderBase.setSysUserId(device.getSysUserId());
        }

        orderBase.setCommand(productServiceDetail.getCommand());

        insert(orderBase);

        //orderStatusFlowService.saveOne(orderBase, OrderStatus.INIT.getCode(), user.getId() + "");

        //TODO 需要根据serviceMode来判断是按量,按时......收费,这样直接写肯定是有问题的
        OrderExtByQuantity orderExtByQuantity = new OrderExtByQuantity();
        orderExtByQuantity.setOrderNo(orderBase.getOrderNo());
        orderExtByQuantity.setCtime(new Date());
        orderExtByQuantity.setQuantity(productServiceDetail.getNum());
        orderExtByQuantity.setPrice(orderBase.getAmount());
        orderExtByQuantity.setUnit(productServiceDetail.getUnit());
        orderExtByQuantity.setServiceType(productServiceDetail.getServiceType());
        orderExtByQuantityService.insert(orderExtByQuantity);

        return orderBase;
    }

    /**
     * 根据收费模式，用户，设备，订单归属人创建订单
     * syh 创建订单实现
     *
     * @param productServiceDetail 收费模式
     * @param serviceMode
     * @param user                 用户
     * @param device               设备
     * @param sysUserId            订单归属人
     * @return
     */
    private OrderBase createOrderChargeBase(ProductServiceDetail productServiceDetail, PayOrderDto payOrderDto, ProductServiceMode serviceMode, User user, Device device, Integer sysUserId) {

        DeviceChargeCabinetDoor deviceChargeCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(payOrderDto.getSno(), payOrderDto.getIdx());
        loggerOrder.info("SNO:" + payOrderDto.getSno() + ",idx:" + payOrderDto.getIdx());
        if (deviceChargeCabinetDoor.getCanUse().equals(0)) {
            //throw new SystemException("330001", "当前柜门正在使用,请选择其它柜门");
            LeaseException.throwSystemException(LeaseExceEnums.DOORS_USINGHIS_ERROR);
        }

        OrderBase orderBase = new OrderBase();
        orderBase.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));

        orderBase.setRenewOrderNo(orderBase.getOrderNo());
        orderBase.setCtime(new Date());
        orderBase.setUtime(new Date());
        orderBase.setSno(device.getSno());
        orderBase.setMac(device.getMac());

        Double priceStorage = 0.0;//储物单价(元/分钟)
        Double priceCharge = 0.0;//充电单价(元/分钟)

        //设置储物价格和充电价格
        if (ParamUtil.isNullOrEmptyOrZero(device.getPriceCharge()) || ParamUtil.isNullOrEmptyOrZero(device.getPriceStorage())) {
            priceStorage = SysConfigUtils.get(CommonSystemConfig.class).getPriceStorage();
            priceCharge = SysConfigUtils.get(CommonSystemConfig.class).getPriceCharge();
        } else {
            priceStorage = device.getPriceStorage().doubleValue();
            priceCharge = device.getPriceCharge().doubleValue();
        }

        //将收费模式详情的价格填上去
        if (productServiceDetail != null) {
            BigDecimal price = new BigDecimal(productServiceDetail.getPrice()).setScale(2, BigDecimal.ROUND_HALF_UP);
            orderBase.setAmount(price.doubleValue());
            orderBase.setOriginalPrice(price);
        }

        //将订单状态设置为创建状态
        orderBase.setOrderStatus(OrderStatus.INIT.getCode());
        orderBase.setServiceModeId(serviceMode.getId());
        orderBase.setOrderType(1);
        orderBase.setServiceModeDetailId(productServiceDetail.getId());
        orderBase.setServiceModeName(serviceMode.getName());

        orderBase.setLaunchAreaId(device.getLaunchAreaId());
        orderBase.setLaunchAreaName(device.getLaunchAreaName());

        orderBase.setUserId(user.getId());
        //syh
        orderBase.setIdx(payOrderDto.getIdx());

        Integer tm = 0;  //默认充满
        if (productServiceDetail.getNum() > 720) {
            tm = 31;  //31指充满。
        } else if (productServiceDetail.getNum().equals(0)) {
            tm = 0;
        } else {
            //1-24代表时长，单位30分钟。1代表30分钟，24代表720分钟，即12个小时。底层软件最高也就是充12个小时。超过12小时会断电。
            Double minutes = productServiceDetail.getNum();
            tm = (int) (Math.floor(minutes / 30));
        }
        orderBase.setTm(tm);
        orderBase.setBtype(payOrderDto.getBtype());
        orderBase.setUserName(user.getNickname());

        if (device.getOwnerId() != null) {
            orderBase.setSysUserId(device.getOwnerId());
        } else {
            orderBase.setSysUserId(device.getSysUserId());
        }

        orderBase.setCommand(productServiceDetail.getCommand());

        insert(orderBase);

        orderStatusFlowService.saveOne(orderBase, OrderStatus.INIT.getCode(), user.getId() + "");

        /*
         * syh 插入order_charge_by_time记录 start
         */
        OrderChargeByTime orderChargeByTime = new OrderChargeByTime();
        orderChargeByTime.setOrderNo(orderBase.getOrderNo());
        orderChargeByTime.setSno(device.getSno());
        orderChargeByTime.setCtime(new Date());
        orderChargeByTime.setBtype(payOrderDto.getBtype());
        orderChargeByTime.setIdx(payOrderDto.getIdx());
        orderChargeByTime.setFlag(payOrderDto.getFlag()); //syh bug
        orderChargeByTime.setTm(tm);
        orderChargeByTime.setUnit(productServiceDetail.getUnit());
        orderChargeByTime.setTmCharge(0);//设置默认充电时长
        orderChargeByTime.setTmStorage(0);//设置默认储物时长
        orderChargeByTime.setTmStorageFree(0d);//设置默认免费储物时长
        orderChargeByTime.setPriceCharge(priceCharge);//设置充电单价
        orderChargeByTime.setPriceStorage(priceStorage);//设置储物单价
        orderChargeByTime.setAmountCharge(0d);//设置默认充电累计金额
        orderChargeByTime.setAmountStorage(0d);//设置默认储物累计金额
        orderChargeByTime.setAmountFreeTime(0d);//设置默认免费储物金额
        orderChargeByTime.setFreeStorageTime(0);//设置默认闲时储物累计时长
        orderChargeByTime.setBusyStorageTime(0);//设置默认忙时储物累计时长
        orderChargeByTime.setAmountBusyTime(0d);//设置忙时累计金额(元)
        orderChargeByTime.setAmountTotal(orderBase.getAmount());//设置默认总订单金额

        orderChargeByTimeService.insert(orderChargeByTime);

        //syh 更新柜门状态，设置为不可用
        deviceChargeCabinetDoorService.updateDoorCanuseStatus(device.getSno(), payOrderDto.getIdx(), 0);

        /*
         *  syh 插入order_charge_by_time记录 end
         */
        payOrderDto.setBtype(payOrderDto.getBtype());
        payOrderDto.setIdx(payOrderDto.getIdx());
        payOrderDto.setTm(tm);



        //orderBase.setPayTime(new Date());
        //updateOrderChargeStatusAndHandle(orderBase, OrderStatus.USING.getCode());

        //syh 这里是从上面拷贝下来的，这个主要是为了小程序首页不报错（提示获取订单数量失败)
        OrderExtByQuantity orderExtByQuantity = new OrderExtByQuantity();
        orderExtByQuantity.setOrderNo(orderBase.getOrderNo());
        orderExtByQuantity.setCtime(new Date());
        orderExtByQuantity.setQuantity(productServiceDetail.getNum());
        orderExtByQuantity.setPrice(orderBase.getAmount());
        orderExtByQuantity.setUnit(productServiceDetail.getUnit());
        orderExtByQuantity.setServiceType(productServiceDetail.getServiceType());
        orderExtByQuantityService.insert(orderExtByQuantity);
        //TODO 最后改变订单状态
        orderBase.setOrderStatus(OrderStatus.USING.getCode());
        updateById(orderBase);
        return orderBase;
    }

    @Override
    public void updateOrderStatusAndHandle(OrderBase orderBase, Integer status) {
        //修改的标志
        Boolean flag = false;
        //判断订单状态是否存在
        if (Objects.isNull(orderBase.getOrderStatus()) || Objects.isNull(status)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        Date utime = new Date();
        //获取订单流程map
        OrderStatusMap map = new OrderStatusMap();
        //根据现有的订单状态获取要转换的订单状态
        List<Integer> statusList = map.get(orderBase.getOrderStatus());
        if (statusList != null && statusList.size() > 0) {
            for (Integer s : statusList) {
                if (s.equals(status)) {
                    //记录订单状态流向
                    loggerOrder.info("订单:" + orderBase.getOrderNo() + "从" + OrderStatus.getOrderStatus(orderBase.getOrderStatus()) + "修改成" + OrderStatus.getOrderStatus(status));
                    orderStatusFlowService.saveOne(orderBase, status, orderBase.getUserId() + "");
                    orderBase.setOrderStatus(status);
                    orderBase.setUtime(utime);
                    updateById(orderBase);
                    flag = true;
                    break;
                }
            }
        }
        //修改不成功
        if (!flag) {
            loggerOrder.error("订单状态修改失败2:" + orderBase.getOrderNo() + "不能从" + OrderStatus.getOrderStatus(orderBase.getOrderStatus()) + "修改成" + OrderStatus.getOrderStatus(status));
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_CHANGE_STATUS_FAIL);
        }
        //修改成功后做相应的操作
        //syh 注释掉0804
        handleDueToOrderStatus(orderBase, utime);
    }

    @Override
    public void updateOrderChargeStatusAndHandle(OrderBase orderBase, Integer status) {
        //修改的标志
        Boolean flag = false;
        //判断订单状态是否存在
        if (Objects.isNull(orderBase.getOrderStatus()) || Objects.isNull(status)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }
        loggerOrder.info("充电柜订单状态流转:{}，现在订单状态为：{}" , orderBase.getOrderNo(),OrderStatus.getOrderStatus(orderBase.getOrderStatus()));
        Date utime = new Date();
        //获取订单流程map
        OrderChargeStatusMap map = new OrderChargeStatusMap();
        //根据现有的订单状态获取要转换的订单状态
        List<Integer> statusList = map.get(orderBase.getOrderStatus());
        if (statusList != null && statusList.size() > 0) {
            for (Integer s : statusList) {
                if (s.equals(status)) {
                    //记录订单状态流向
                    loggerOrder.info("订单33:" + orderBase.getOrderNo() + "从" + OrderStatus.getOrderStatus(orderBase.getOrderStatus()) + "修改成" + OrderStatus.getOrderStatus(status));
                    orderStatusFlowService.saveOne(orderBase, status, orderBase.getUserId() + "");
                    orderBase.setOrderStatus(status);
                    orderBase.setUtime(utime);
                    updateById(orderBase);
                    flag = true;
                    break;
                }
            }
        }
        //修改不成功
        if (!flag) {
            loggerOrder.error("订单状态修改失败23:" + orderBase.getOrderNo() + "不能从" + OrderStatus.getOrderStatus(orderBase.getOrderStatus()) + "修改成" + OrderStatus.getOrderStatus(status));

            LeaseException.throwSystemException(LeaseExceEnums.ORDER_CHANGE_STATUS_FAIL);
        }
        //修改成功后做相应的操作
        //syh 注释掉0804
        handleDueToOrderChargeStatus(orderBase, utime);
    }

    @Override
    public void updateOrderStatusAndHandle(String orderNo, Integer status) {
        if (StringUtils.isEmpty(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        OrderBase orderBase = selectById(orderNo);
        //如果更新不成功
        updateOrderStatusAndHandle(orderBase, status);
    }

    //syh 更新充电订单状态
    @Override
    public void updateOrderChargeStatusAndHandle(String orderNo, Integer status) {
        if (StringUtils.isEmpty(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        OrderBase orderBase = selectById(orderNo);
        //如果更新不成功
        updateOrderChargeStatusAndHandle(orderBase, status);
    }


    public Page<WXOrderListDto> getWXOrderListPage(Pageable<WXOrderQueryDto> pageable) {
        Page<OrderBase> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();

        // String openId = pageable.getQuery().getOpenId();
        User user = userService.getCurrentUser();
        // if (user == null) {
        //     loggerOrder.info("查询订单列表时,openId="+openId);
        //     LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        // }
        Integer userId = user.getId();
        entityWrapper.eq("user_id", userId).eq("is_deleted", 0);
        if (pageable.getQuery().getCardNum() != null) {
            entityWrapper.eq("pay_card_num", pageable.getQuery().getCardNum());
        }
        if (pageable.getQuery().getStartTime() != null) {
            entityWrapper.ge("ctime", pageable.getQuery().getStartTime());
        }
        if (pageable.getQuery().getEndTime() != null) {
            entityWrapper.le("ctime", pageable.getQuery().getEndTime());
        }
        Integer[] orderStatuss = {OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode(), OrderStatus.REFUNDED.getCode()};
        entityWrapper.in("order_status", orderStatuss);
        Page<OrderBase> basePage = selectPage(page,
                QueryResolverUtils.parse(pageable.getQuery(), entityWrapper));
        List<OrderBase> orderBases = basePage.getRecords();
        List<WXOrderListDto> wxOrderListDtos = new ArrayList<>();
        Page<WXOrderListDto> result = new Page<>();
        for (OrderBase orderBase : orderBases) {
            WXOrderListDto wxOrderListDto = getWxOrderListDto(orderBase);
            wxOrderListDtos.add(wxOrderListDto);
        }
        BeanUtils.copyProperties(basePage, result);
        result.setRecords(wxOrderListDtos);
        return result;
    }

    //syh 充电订单列表实现
    public Page<WXOrderChargeListDto> getWXOrderChargeListPage(Pageable<WXOrderChargeQueryDto> pageable) {
        Page<OrderBase> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();

        // String openId = pageable.getQuery().getOpenId();
        User user = userService.getCurrentUser();
        // if (user == null) {
        //     loggerOrder.info("查询订单列表时,openId="+openId);
        //     LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        // }
        Integer userId = user.getId();
        entityWrapper.eq("user_id", userId).eq("is_deleted", 0);
        if (pageable.getQuery().getCardNum() != null) {
            entityWrapper.eq("pay_card_num", pageable.getQuery().getCardNum());
        }
        if (pageable.getQuery().getStartTime() != null) {
            entityWrapper.ge("ctime", pageable.getQuery().getStartTime());
        }
        if (pageable.getQuery().getEndTime() != null) {
            entityWrapper.le("ctime", pageable.getQuery().getEndTime());
        }
        Integer[] orderStatuss = {OrderStatus.PAYED.getCode(), OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode(), OrderStatus.FINISHBYSYSUSER.getCode(), OrderStatus.SYS_FINISH.getCode(), OrderStatus.REFUNDED.getCode()};
        entityWrapper.in("order_status", orderStatuss);
        Page<OrderBase> basePage = selectPage(page,
                QueryResolverUtils.parse(pageable.getQuery(), entityWrapper));
        List<OrderBase> orderBases = basePage.getRecords();
        List<WXOrderChargeListDto> wxOrderChargeListDtos = new ArrayList<>();
        Page<WXOrderChargeListDto> result = new Page<>();
        for (OrderBase orderBase : orderBases) {
            WXOrderChargeListDto wxOrderChargeListDto = getWxOrderChargeListDto(orderBase);
            if (wxOrderChargeListDto != null) {
                wxOrderChargeListDtos.add(wxOrderChargeListDto);
            }
        }
        BeanUtils.copyProperties(basePage, result);
        result.setRecords(wxOrderChargeListDtos);
        return result;
    }

    public WXOrderListDto getWxOrderListDto(OrderBase orderBase) {
        WXOrderListDto wxOrderListDto = new WXOrderListDto();
        wxOrderListDto.setCtime(orderBase.getCtime());
        String orderNo = orderBase.getOrderNo();
        wxOrderListDto.setOrderNo(orderNo);
        wxOrderListDto.setDeviceSno(orderBase.getSno());
        wxOrderListDto.setServiceModeName(orderBase.getServiceModeName());
        wxOrderListDto.setStatusCode(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        wxOrderListDto.setStatusCode(orderBase.getOrderStatus());
        wxOrderListDto.setStatus(status);
        Integer payTypeCode = orderBase.getPayType();
        String paytype = PayType.getPayType(payTypeCode).getName();
        wxOrderListDto.setPayType(paytype);
        wxOrderListDto.setPayMoney(orderBase.getAmount());
        OrderExtByTime orderExtByTime = orderExtByTimeService.selectById(orderNo);
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByTime)) {
            wxOrderListDto.setShouldPayMoney(orderExtByTime.getPrice());
        }
        Device device = deviceService.selectById(orderBase.getSno());
        if (!ParamUtil.isNullOrEmptyOrZero(device)) {
            wxOrderListDto.setDeviceArea(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
            wxOrderListDto.setDeviceName(device.getName());
        }

        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        // ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        // if(Objects.nonNull(serviceMode)){
        //     List<ProductServiceDetail> list = productServiceDetailService.selectList(new EntityWrapper<ProductServiceDetail>().eq("service_mode_id", serviceMode.getId()).orderBy("num"));
        //     if(CollectionUtils.isNotEmpty(list)){
        List<ProductServiceDetailVo> resList = new ArrayList<>();
        // for (int i = 0; i < list.size(); ++i) {
        ProductServiceDetailVo productServiceDetailVo = new ProductServiceDetailVo();
        productServiceDetailVo.setNum(orderExtByQuantity.getQuantity());
        productServiceDetailVo.setPrice(orderExtByQuantity.getPrice());
        productServiceDetailVo.setUnit(orderExtByQuantity.getUnit());
        productServiceDetailVo.setServiceType(orderExtByQuantity.getServiceType());
        resList.add(productServiceDetailVo);
        wxOrderListDto.setPrice(productServiceDetailVo.getPrice());
        // }
        AppProductServiceDetailVo appServiceModeDetailDto = new AppProductServiceDetailVo();
        appServiceModeDetailDto.setList(resList);
        appServiceModeDetailDto.setUnit(orderExtByQuantity.getUnit());
        wxOrderListDto.setAppProductServiceDetailVo(appServiceModeDetailDto);
        // }
        // wxOrderListDto.setWorkingMode(serviceMode.getWorkingMode());
        // }
        wxOrderListDto.setPayTime(orderBase.getPayTime());
        //获取收费模式名称
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByQuantity)) {
            wxOrderListDto.setDuration(orderExtByQuantity.getQuantity() + orderExtByQuantity.getUnit());
        }

        ProductServiceDetail productServiceDetail = productServiceDetailService.selectById(orderBase.getServiceModeDetailId());
        if (productServiceDetail != null) {
            wxOrderListDto.setPrice(productServiceDetail.getPrice());
        }
        //归还时间 归还地点
        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(orderBase.getOrderNo());
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtCabinet)) {
            wxOrderListDto.setReTurnTime(orderExtCabinet.getReturnTime());
            wxOrderListDto.setRentalTime(orderExtCabinet.getRentalTime());
            wxOrderListDto.setBatterySno(orderExtCabinet.getBatterySno());
            DeviceExtBatteryDto batteryDto = deviceExtBatteryDao.detail(orderExtCabinet.getBatterySno());
            if (batteryDto != null) {
                wxOrderListDto.setBatteryMac(batteryDto.getMac());
                wxOrderListDto.setBarCode(batteryDto.getBarCode());
                wxOrderListDto.setBatteryOnlineStatus(batteryDto.getOnlineStatus());
            }
            Device returnCabinet = deviceService.getDeviceInfoBySno(orderExtCabinet.getReturnCabinetSno());
            if (!ParamUtil.isNullOrEmptyOrZero(returnCabinet) && !ParamUtil.isNullOrEmptyOrZero(returnCabinet.getLaunchAreaId())) {
                wxOrderListDto.setReturnPlace(returnCabinet.getName());
            }
        }
        return wxOrderListDto;
    }

    //syh 充电柜订单Dto
    public WXOrderChargeListDto getWxOrderChargeListDto(OrderBase orderBase) {
        WXOrderChargeListDto wxOrderChargeListDto = new WXOrderChargeListDto();
        wxOrderChargeListDto.setCtime(orderBase.getCtime());
        String orderNo = orderBase.getOrderNo();
        wxOrderChargeListDto.setOrderNo(orderNo);

        //syh 0914
        wxOrderChargeListDto.setIdx(orderBase.getIdx());
        OrderChargeByTime orderChargeByTime = orderChargeByTimeService.findOrderChargeInfo(orderBase.getOrderNo());
        wxOrderChargeListDto.setTmCharge(orderChargeByTime.getTmCharge());
        wxOrderChargeListDto.setTmStorage(orderChargeByTime.getTmStorage());
        wxOrderChargeListDto.setAmountCharge(orderChargeByTime.getAmountCharge());
        wxOrderChargeListDto.setAmountStorage(orderChargeByTime.getAmountStorage());

        wxOrderChargeListDto.setDeviceSno(orderBase.getSno());
        wxOrderChargeListDto.setServiceModeName(orderBase.getServiceModeName());
        wxOrderChargeListDto.setStatusCode(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        wxOrderChargeListDto.setStatusCode(orderBase.getOrderStatus());
        wxOrderChargeListDto.setStatus(status);
        Integer payTypeCode = orderBase.getPayType();
        String paytype = PayType.getPayType(payTypeCode).getName();
        wxOrderChargeListDto.setPayType(paytype);
        wxOrderChargeListDto.setPayMoney(orderBase.getAmount());

        Device device = deviceService.selectById(orderBase.getSno());
        if (!ParamUtil.isNullOrEmptyOrZero(device)) {
            wxOrderChargeListDto.setDeviceArea(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
            wxOrderChargeListDto.setDeviceName(device.getName());
        }

        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        // ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        // if(Objects.nonNull(serviceMode)){
        //     List<ProductServiceDetail> list = productServiceDetailService.selectList(new EntityWrapper<ProductServiceDetail>().eq("service_mode_id", serviceMode.getId()).orderBy("num"));
        //     if(CollectionUtils.isNotEmpty(list)){
        List<ProductServiceDetailVo> resList = new ArrayList<>();
        // for (int i = 0; i < list.size(); ++i) {
        ProductServiceDetailVo productServiceDetailVo = new ProductServiceDetailVo();
        productServiceDetailVo.setNum(orderExtByQuantity.getQuantity());
        productServiceDetailVo.setPrice(orderExtByQuantity.getPrice());
        productServiceDetailVo.setUnit(orderExtByQuantity.getUnit());
        productServiceDetailVo.setServiceType(orderExtByQuantity.getServiceType());
        resList.add(productServiceDetailVo);
        wxOrderChargeListDto.setPrice(productServiceDetailVo.getPrice());
        // }
        AppProductServiceDetailVo appServiceModeDetailDto = new AppProductServiceDetailVo();
        appServiceModeDetailDto.setList(resList);
        appServiceModeDetailDto.setUnit(orderExtByQuantity.getUnit());
        wxOrderChargeListDto.setAppProductServiceDetailVo(appServiceModeDetailDto);

        // }
        // wxOrderListDto.setWorkingMode(serviceMode.getWorkingMode());
        // }

        wxOrderChargeListDto.setPayTime(orderBase.getCtime()); //syh 这里改为ctime

        //获取收费模式名称
        if (!ParamUtil.isNullOrEmptyOrZero(orderExtByQuantity)) {
            wxOrderChargeListDto.setDuration(orderExtByQuantity.getQuantity() + orderExtByQuantity.getUnit());
        }

        ProductServiceDetail productServiceDetail = productServiceDetailService.selectById(orderBase.getServiceModeDetailId());
        if (productServiceDetail != null) {
            wxOrderChargeListDto.setPrice(productServiceDetail.getPrice());
        }
        //归还时间 归还地点
        //syh 支付时间
        wxOrderChargeListDto.setReTurnTime(orderBase.getPayTime()); //syh 这里returntime指支付时间
        //使用时长
        //OrderChargeByTime orderChargeByTime = orderChargeByTimeService.findOrderChargeInfo(orderBase.getOrderNo());
        wxOrderChargeListDto.setDuration(String.valueOf(orderChargeByTime.getTmStorage())); //syh 这里RentalTime指时长(小时)

        return wxOrderChargeListDto;
    }

    @Override
    public WXOrderListDto getWxPayingOrder(String deviceSno) {
        if (StringUtils.isBlank(deviceSno)) {
            return null;
        }
        OrderBase orderBase = orderBaseDao.findByDeviceIdAndStatus(deviceSno, OrderStatus.PAYING.getCode());
        WXOrderListDto wxOrderListDto = getWxOrderListDto(orderBase);
        return wxOrderListDto;
    }

    @Override
    public void deleteUserShowOrder(List<String> orderNos) {
        List<OrderBase> orderBases = selectBatchIds(orderNos);
        for (OrderBase orderBase : orderBases) {
            orderBase.setIsDeleted(1);
            updateById(orderBase);
        }
    }

    /**
     * 检查设备和订单,是否满足下单和支付的条件
     * <p>
     * syh 备注下单前置检查
     *
     * @param sno
     * @return
     */
    @Override
    public Map<String, Object> checkBeforeOrder(String sno, Integer userBrowserAgentType) {
        /**
         * 1、检查设备是否存在
         * 2、检查设备是否投入运营,并获取投入运营的微信配置
         * 3、查看该设备对应的收费模式是否为免费
         * 4、检查设备是否空闲可用
         * 5、检查用户是否存在
         * 6、检查用户是否存在未完成的订单
         */
        Map<String, Object> result = new HashedMap();
        Device device = deviceService.getDeviceInfoBySno(sno);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

      /*  //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(device.getServiceId()) ;

        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }*/

        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(sno);

        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }

        if (device.getLock()) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_LOCKED);
        }

        User user = userService.getCurrentUser();
        if (user.getStatus().equals(UserStatus.BLACK.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }

        boolean canRenew = false;
        if (!DeviceStatus.FREE.getCode().equals(device.getWorkStatus())) {
            // 获取设备当前订单
            OrderBase orderBase = getDeviceLastUsingOrder(device.getSno());
            // 如果是本人正在用，允许续费，否则报错设备非空闲
            if (orderBase != null && orderBase.getUserId().equals(user.getId())) {
                canRenew = true;
                result.put("lastOrderNo", orderBase.getOrderNo());
            } else {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
            }
        }

        // 博力威
        Product product = productService.selectById(device.getProductId());
        if (product.getGizwitsProductKey().equals(SpecialProduct.BOLIWEI_CABINET_PK)) {
            // 检查城市
            if (StringUtils.isBlank(user.getCity())) {
                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_CITY);
            }
            DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
            if (!deviceLaunchArea.getCity().startsWith(user.getCity().replace("市", ""))) {
                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_WRONG_CITY);
            }
            // 检查是否有可租电池  syh 备注  这里从redis获取设备可借可换可还等，充电柜要加
            deviceExtCabinetService.checkAvail(device.getMac(), BoliweiCtrlAParam.CTRL_TYPE_BORROW);
        }

        // 检查是否需要支付初装费
        InstallFeeOrder installFeeOrder = installFeeOrderService.getOrderByUserIdAndSno(user.getId(), device.getSno(),
                OrderStatus.PAYED);
        if (installFeeOrder == null) {
            InstallFeeRule installFeeRule = installFeeRuleService.getRuleByDevice(device);
            if (installFeeRule != null) {
                LeaseException.throwSystemException(LeaseExceEnums.INSTALL_FEE_NEED);
            }
        }

        result.put("device", device);
        result.put("sysUserExt", sysUserExt);
        result.put("user", user);
        result.put("canRenew", canRenew);
        return result;
    }

    /**
     * 检查设备和订单,是否满足下单和支付的条件
     * <p>
     * syh 充电柜下单前置检查
     *
     * @param sno
     * @return
     */
    @Override
    public Map<String, Object> checkBeforeOrderCharge(String sno, Integer userBrowserAgentType) {
        /**
         * 1、检查设备是否存在
         * 2、检查设备是否投入运营,并获取投入运营的微信配置
         * 3、查看该设备对应的收费模式是否为免费
         * 4、检查设备是否空闲可用
         * 5、检查用户是否存在
         * 6、检查用户是否存在未完成的订单
         */
        Map<String, Object> result = new HashedMap();

        DeviceCharge deviceCharge = deviceChargeService.getDeviceChargeInfoBySno(sno);

        Device device = deviceService.getDeviceInfoBySno(sno);
        if (deviceCharge == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

      /*  //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(device.getServiceId()) ;

        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }*/

        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(sno);

        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }

        if (deviceCharge.getLock()) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_LOCKED);
        }

        User user = userService.getCurrentUser();
        if (user.getStatus().equals(UserStatus.BLACK.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }

        boolean canRenew = false;

        if (!DeviceStatus.FREE.getCode().equals(deviceCharge.getWorkStatus())) {
            // 获取用户当前订单
            OrderBase orderBase = getUsingOrderByUserID(user.getId());
            // 如果是本人正在用，允许续费，否则报错设备非空闲
            if (orderBase != null && orderBase.getUserId().equals(user.getId())) {
                canRenew = true;
                result.put("lastOrderNo", orderBase.getOrderNo());
            } else {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
            }
        }



        result.put("device", device);
        result.put("sysUserExt", sysUserExt);
        result.put("user", user);
        result.put("canRenew", canRenew);
        return result;
    }

    private boolean hasUsingOrderOnProduct(Integer userId, Integer productId) {
        if (Objects.isNull(userId) || Objects.isNull(productId)) {
            loggerOrder.error("=====执行方法hasUsingOrderOnProduct的两个参数userId:{},productId:{}有异常====", userId, productId);
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
            return true;
        }
        if (orderBaseDao.countUsingOrderByUserIdAndProductId(userId, productId) > 0) {
            loggerOrder.info("=====用户{},在产品{}已有在使用中的订单,不能重复下单======", userId, productId);
            return true;
        }

        return false;
    }


    //syh 充电柜下单流程
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppOrderVo createOrderCharge(PayOrderDto payOrderDto, Integer userBrowserAgentType) {
        Map<String, Object> map = checkBeforeOrderCharge(payOrderDto.getSno(), userBrowserAgentType);
        //loggerOrder.info("充电柜，下单流程：{}",JSONObject.toJSONString(map));
        if (map == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        //更新设备忙状态
        deviceChargeService.upDeviceChargeWorkStatusBySnoTo(payOrderDto.getSno(),DeviceWorkStatus.USING.getCode());

        User user = (User) map.get("user");
        Device device = (Device) map.get("device");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");
        Boolean canRenew = (Boolean) map.get("canRenew");

        //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(payOrderDto.getServiceModeId());
        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }

        Double lastRest = 0.0;
        Double lastUsed = 0.0;

        ProductServiceDetail productServiceDetail = null;
        //获取充电时长
        Double duration = null;


        //选择数据设定好的收费模式
        if (!ParamUtil.isNullOrZero(payOrderDto.getProductServiceDetailId())) {
            productServiceDetail = productServiceDetailService.selectById(payOrderDto.getProductServiceDetailId());
            if (Objects.isNull(productServiceDetail)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
            }
            duration = productServiceDetail.getNum();
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }


        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(area)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }
        //创建订单  syh 看到这里了08031107
        OrderBase orderBase = createOrderChargeForWeiXin(productServiceDetail, payOrderDto, serviceMode, user, device, sysUserExt);

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setDuration(duration + "");
        appOrderVo.setSno(device.getSno());
        appOrderVo.setAddress("地址不详");
        if (!Objects.isNull(area)) {
            appOrderVo.setAddress(area.getName());
        }
        deviceChargeCabinetDoorService.updateDoorFinshInfo(payOrderDto.getSno(), payOrderDto.getIdx(), 0, 0);
        return appOrderVo;
    }

    //syh 备注：下单流程
    @Override
    @Transactional
    public AppOrderVo createOrder(PayOrderDto payOrderDto, Integer userBrowserAgentType) {
        Map<String, Object> map = checkBeforeOrder(payOrderDto.getSno(), userBrowserAgentType);
        if (map == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        User user = (User) map.get("user");
        Device device = (Device) map.get("device");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");
        Boolean canRenew = (Boolean) map.get("canRenew");

        //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(payOrderDto.getServiceModeId());
        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }

        Double lastRest = 0.0;
        Double lastUsed = 0.0;

        ProductServiceDetail productServiceDetail = null;
        //获取时长
        Double duration = null;
        //选择数据设定好的收费模式
        if (!ParamUtil.isNullOrZero(payOrderDto.getProductServiceDetailId())) {
            productServiceDetail = productServiceDetailService.selectById(payOrderDto.getProductServiceDetailId());
            if (Objects.isNull(productServiceDetail)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
            }
            Double num = productServiceDetail.getNum();
            if (canRenew) {
                // 续费，获取现有的值，累加上去
                ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
                lastRest = getRefDataPointValue(commandConfig, device).doubleValue();
                Double countNum = num + lastRest;
                String command = productCommandConfigService.getCommandByConfig(commandConfig, countNum);
                productServiceDetail.setCommand(command);
            }
            duration = num;
        } else if (!ParamUtil.isNullOrZero(payOrderDto.getQuantity())) {//选择自定义数量
            ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
            Double price = serviceMode.getUnitPrice();
            productServiceDetail = new ProductServiceDetail();
            productServiceDetail.setServiceModeId(device.getServiceId());
            Double num = payOrderDto.getQuantity();
            String command = "";
            if (canRenew) {
                // 续费，获取现有的值，累加上去
                lastRest = getRefDataPointValue(commandConfig, device).doubleValue();
                Double countNum = num + lastRest;
                command = productCommandConfigService.getCommandByConfig(commandConfig, countNum);
            } else {
                command = productCommandConfigService.getCommandByConfig(commandConfig, num);
            }
            //增加冷热水的控制指令
            if (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getName()) &&
                    (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getValue()))) {
                JSONObject jsonObject = JSON.parseObject(command);
                jsonObject.put(payOrderDto.getName(), payOrderDto.getValue());
                command = jsonObject.toJSONString();
            }
            productServiceDetail.setCommand(command);
            productServiceDetail.setPrice(num * price);
            productServiceDetail.setNum(num);
            productServiceDetail.setUnit(serviceMode.getUnit());
            //TODO:有问题这种获取订单时长
            duration = num;
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(area)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }
        //创建订单
        OrderBase orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);

        //卡券处理
        if (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getCardId())) {
            CardConsumeDto cardConsumeDto = new CardConsumeDto(payOrderDto.getCardId(), payOrderDto.getCardCode(), orderBase.getOrderNo());
            cardService.useCardForOrder(user, cardConsumeDto);
            orderBase = selectById(orderBase.getOrderNo());
            if (orderBase == null) {
                loggerOrder.error("order " + orderBase.getOrderNo() + "NOT EXIST for user " + user.getId() + " pay with card " + payOrderDto.getCardId());
                LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
            }
        }

        if (orderBase.getAmount().equals(0.0)) {
            loggerOrder.info("order {} amount zero update status payed", orderBase.getAmount());
            updateOrderStatusAndHandle(orderBase, OrderStatus.PAYING.getCode());
            OrderBase updatePayTimeForOrder = new OrderBase();
            updatePayTimeForOrder.setOrderNo(orderBase.getOrderNo());
            Date payTime = new Date();
            updatePayTimeForOrder.setPayTime(payTime);
            updateById(updatePayTimeForOrder);
            orderBase.setPayTime(payTime);
            updateOrderStatusAndHandle(orderBase, OrderStatus.PAYED.getCode());
        }

        //续费单处理
        OrderExtByQuantity quantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        String lastOrderNo = (String) map.get("lastOrderNo");
        OrderBase lastOrderBase = selectById(lastOrderNo);
        if (!ParamUtil.isNullOrEmptyOrZero(lastOrderBase)) {
            //将续费单号记录到上一个订单中
            lastOrderBase.setRenewOrderNo(orderBase.getOrderNo());
            lastOrderBase.setUtime(new Date());
            updateById(lastOrderBase);
        }
        OrderExtByQuantity oldQuantity = orderExtByQuantityService.selectById(lastOrderNo);
        if (!ParamUtil.isNullOrEmptyOrZero(oldQuantity) && !ParamUtil.isNullOrEmptyOrZero(quantity)) {
            //标记续费单
            orderBase.setRemark("续费单");
            updateById(orderBase);
            lastUsed = oldQuantity.getQuantity() + (oldQuantity.getLastRest() == null ? 0 : oldQuantity.getLastRest()) - lastRest;
            quantity.setLastRest(lastRest);
            quantity.setLastUsed(lastUsed);
            orderExtByQuantityService.updateById(quantity);
        }

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setDuration(duration + "");
        appOrderVo.setSno(device.getSno());
        appOrderVo.setAddress("地址不详");
        if (!Objects.isNull(area)) {
            appOrderVo.setAddress(area.getName());
        }
        return appOrderVo;
    }

    @Override
    @Transactional
    public AppOrderVo createOrderForBoliwei(PayOrderDto payOrderDto) {
        Map<String, Object> map = checkBeforeOrder(payOrderDto.getSno(), null);
        User user = (User) map.get("user");
        Device device = (Device) map.get("device");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");

        //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.getProductServiceModeByProductId(device.getProductId());
        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }
        if (payOrderDto.getProductServiceDetailId() == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }
        ProductServiceDetail productServiceDetail = productServiceDetailService.selectById(payOrderDto.getProductServiceDetailId());
        if (Objects.isNull(productServiceDetail)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }
        //查询该设备对应的投放点
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(area)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }

        //创建订单
        OrderBase orderBase;

        TimePackageOrder timePackageOrder = timePackageOrderService.getValidOrder(user.getId());
        if (timePackageOrder != null) {
            // 包月处理
            productServiceDetail.setPrice(0d);
            orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);
            loggerOrder.info("订单{}包月！用户{}包月有效期至{}", orderBase.getOrderNo(), orderBase.getUserId(), timePackageOrder.getValidTime());
        } else if (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getCardId())) {
            //卡券处理
            orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);
            CardConsumeDto cardConsumeDto = new CardConsumeDto(payOrderDto.getCardId(), payOrderDto.getCardCode(), orderBase.getOrderNo());
            cardService.useCardForOrder(user, cardConsumeDto);
            orderBase = selectById(orderBase.getOrderNo());
        } else {
            // 没有包月，也没有卡券
            orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);
        }

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setDuration(productServiceDetail.getNum() + "");
        appOrderVo.setSno(device.getSno());
        appOrderVo.setAddress(area.getName());
        return appOrderVo;
    }

    @Override
    public AppOrderVo createOrder(User user, PayOrderDto payOrderDto, Integer userBrowserAgentType) {
        Map<String, Object> map = checkBeforeOrder(payOrderDto.getSno(), userBrowserAgentType);
        if (map == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Device device = (Device) map.get("device");
        //ProductServiceMode serviceMode = (ProductServiceMode) map.get("serviceMode");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");

       /* //判断用户是否有使用中订单
        if (hasUsingOrderOnProduct(user.getId(),device.getProductId())) {
            OrderBase orderBase = orderBaseDao.findUsingOrderByUserIdAndProductId(user.getId(),device.getProductId());
            AppOrderVo appOrderVo = new AppOrderVo();
            appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
            appOrderVo.setOrderNo(orderBase.getOrderNo());
            appOrderVo.setCtime(orderBase.getCtime());
            appOrderVo.setStatusCode(orderBase.getOrderStatus());
            appOrderVo.setStatus(OrderStatus.getMsg(orderBase.getOrderStatus()));
            return appOrderVo;
        }*/
        //查询该设备对应的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(payOrderDto.getServiceModeId());
        if (Objects.isNull(serviceMode) || ParamUtil.isNullOrEmptyOrZero(serviceMode.getUnit())) {//免费模式
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_FREE);
        }

        ProductServiceDetail productServiceDetail = null;
        //获取时长
        Double duration = null;
        //选择数据设定好的收费模式
        if (!ParamUtil.isNullOrZero(payOrderDto.getProductServiceDetailId())) {
            productServiceDetail = productServiceDetailService.selectById(payOrderDto.getProductServiceDetailId());
            if (Objects.isNull(productServiceDetail)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
            }
            duration = productServiceDetail.getNum();
        } else if (!ParamUtil.isNullOrZero(payOrderDto.getQuantity())) {//选择自定义数量
            ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
            Double price = serviceMode.getUnitPrice();
            productServiceDetail = new ProductServiceDetail();
            productServiceDetail.setServiceModeId(device.getServiceId());
            String command = productCommandConfigService.getCommandByConfig(commandConfig, payOrderDto.getQuantity());
            //增加冷热水的控制指令
            if (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getName()) && (!ParamUtil.isNullOrEmptyOrZero(payOrderDto.getValue()))) {
                JSONObject jsonObject = JSON.parseObject(command);
                jsonObject.put(payOrderDto.getName(), payOrderDto.getValue());
                command = jsonObject.toJSONString();
            }
            productServiceDetail.setCommand(command);
            productServiceDetail.setPrice(payOrderDto.getQuantity() * price);
            productServiceDetail.setNum(payOrderDto.getQuantity());
            productServiceDetail.setUnit(serviceMode.getUnit());
            //TODO:有问题这种获取订单时长
            duration = payOrderDto.getQuantity();
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST);
        }
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (Objects.isNull(area)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }
        //创建订单
        OrderBase orderBase = createOrderForWeiXin(productServiceDetail, serviceMode, user, device, sysUserExt);

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setOrderStatus(orderBase.getOrderStatus());
        appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setDuration(duration + "");
        appOrderVo.setSno(device.getSno());
        appOrderVo.setAddress("地址不详");
        if (!Objects.isNull(area)) {
            appOrderVo.setAddress(area.getName());
        }
        return appOrderVo;
    }


    private Integer getRefDataPointValue(ProductCommandConfig commandConfig, Device device) {
        Product product = productService.selectById(device.getProductId());
        JSONObject deviceCurrentStatus =
                redisService.getDeviceCurrentStatus(product.getGizwitsProductKey(), device.getMac().toUpperCase());
        if (ParamUtil.isNullOrEmptyOrZero(deviceCurrentStatus)) {
            LeaseException.throwSystemException(LeaseExceEnums.REDIS_WITHOUT_DEVICE_INFO);
        }

        Integer value = deviceCurrentStatus.getInteger(commandConfig.getRefDataPoint());
        if (value == null) value = 0;
        return value;
    }


    private Boolean validParamForChargeCard(String cardNum, Device device) {
        if (StringUtils.isBlank(cardNum)) {
            loggerOrder.error("创建订单时，充值卡号为空");
            return false;
        }
        if (ParamUtil.isNullOrEmptyOrZero(device)) {
            loggerOrder.error("设备不存在，请查看数据库");
            return false;
        }
        return true;
    }

    @Override
    public OrderBase createOrderForChargeCard(String cardNum, Device device) {
        if (!validParamForChargeCard(cardNum, device)) {
            return null;
        }
        //获取设备的收费模式，详情，最终获取设备对应的消费金额
        ProductServiceMode serviceMode = productServiceModeService.selectById(device.getServiceId());
        if (ParamUtil.isNullOrEmptyOrZero(serviceMode)) {
            loggerOrder.error("收费模式" + device.getServiceId() + "不存在");
            return null;
        }
        List<ProductServiceDetail> serviceDetailList = productServiceDetailService.getProductServiceDetailByServiceModelId(serviceMode.getId());
        if (CollectionUtils.isEmpty(serviceDetailList)) {
            loggerOrder.error("收费模式" + serviceMode.getId() + "对应的收费详情不存在");
            return null;
        }
        //无论是定时，按次，按锅，按圈都是使用收费详情里面的第一个
        ProductServiceDetail productServiceDetail = serviceDetailList.get(0);
        //获取cardNum对应的用户
        UserChargeCard userChargeCard = userChargeCardService.selectOne(new EntityWrapper<UserChargeCard>().eq("card_num", cardNum));
        if (ParamUtil.isNullOrEmptyOrZero(userChargeCard)) {
            loggerOrder.error("充值卡:" + cardNum + "不存在");
            return null;
        }
        if (userChargeCard.getMoney().compareTo(productServiceDetail.getPrice()) < 0) {
            loggerOrder.error("===充值卡{}的剩余金额{}不够本地设备收费{}使用-====", userChargeCard.getCardNum(), userChargeCard.getMoney(), productServiceDetail.getPrice());
            return null;
        }

        User user = userService.selectById(userChargeCard.getUserId());
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            loggerOrder.error("用户" + userChargeCard.getUserId() + "不存在");
            return null;
        }
        //获取该订单的归属人员
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(device.getSno());
        if (ParamUtil.isNullOrEmptyOrZero(sysUserExt)) {
            loggerOrder.error("设备为投入运营，请查看数据库中是否有运营商与设备" + device.getSno() + "有关联");
            return null;
        }
        DeviceLaunchArea area = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        if (ParamUtil.isNullOrEmptyOrZero(area)) {
            loggerOrder.error("投放点：" + device.getLaunchAreaId() + "不存在");
            return null;
        }
        redisService.cacheDeviceLockByOrder(device.getSno(), userChargeCard.getCardNum(), 5L);//锁定5秒钟,防止重复刷卡问题
        OrderBase orderBase = createOrderBase(productServiceDetail, serviceMode, user, device, sysUserExt.getSysUserId());
        orderBase.setPayCardNum(cardNum);
        orderBase.setPayType(PayType.CARD.getCode());
        return orderBase;
    }


    /*syh 备注:这个函数没用到,使用的是getUsingOrderByOpenid这个函数*/
    @Override
    public AppOrderVo getUsingOrderByUserIdentify(String userIdentify) {
        //如果根据openid可用找到该用户在该公众号存在订单并且订单状态为使用中，则返回该订单信息
        User user = userService.getUserByIdOrOpenidOrMobile(userIdentify);
        List<OrderBase> list = selectList(new EntityWrapper<OrderBase>().eq("user_id", user.getId()).eq("order_status", OrderStatus.USING.getCode()));
        if (ParamUtil.isNullOrZero(list)) {//判断订单是否存在
            return null;
        }
        if (list.size() > 1) {//判断是否存在多个使用中的订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT);
        }

        OrderBase orderBase = list.get(0);

        //如果不存在就返回null回去
        if (Objects.isNull(orderBase)) {
            return null;
        }
        ProductServiceMode produtServiceMode = productServiceModeService.selectById(orderBase.getServiceModeId());

        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        if (Objects.isNull(orderExtByQuantity)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_EXT_QUANTITY_NOT_EXIST);
        }
        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setSno(orderBase.getSno());
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setPayTime(orderBase.getPayTime());
        appOrderVo.setUnit(produtServiceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setDuration(orderExtByQuantity.getQuantity() + "");
        return appOrderVo;
    }

    public List<DeviceUsingVo> getUsingDeviceList(String name) {
        User user = userService.getCurrentUser();
        if (Objects.isNull(user)) {
            loggerOrder.error("=====用户{}不存在====");
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        List<String> snos = new ArrayList<>();
        if (!ParamUtil.isNullOrEmptyOrZero(name)) {
            snos = deviceService.selectList(new EntityWrapper<Device>().like("name", name)).stream().map(Device::getSno).collect(Collectors.toList());
        }

        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", user.getId()).eq("order_status", OrderStatus.USING.getCode());
        if (!ParamUtil.isNullOrEmptyOrZero(snos)) {
            entityWrapper.in("sno", snos);
        }
        List<OrderBase> usingOrderList = selectList(entityWrapper);

        // 把最后是该用户使用的设备也添加上
        List<Integer> orderStatusList = Arrays.asList(OrderStatus.PAYED.getCode(), OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode());
        List<OrderBase> orders = baseMapper.selectDeviceLastOrder(orderStatusList, user.getId(), snos);
        List<String> usingDeviceSnos = usingOrderList.stream().map(order -> order.getSno()).distinct().collect(Collectors.toList());
        for (OrderBase orderBase : orders) {
            if (!usingDeviceSnos.contains(orderBase.getSno())) {
                usingOrderList.add(orderBase);
            }
        }

        if (CollectionUtils.isNotEmpty(usingOrderList)) {
            List<DeviceUsingVo> deviceList = new ArrayList<>();
            for (OrderBase order : usingOrderList) {
                DeviceUsingVo deviceVo = new DeviceUsingVo();
                deviceVo.setOrderNo(order.getOrderNo());
                deviceVo.setPayTime(order.getPayTime());
                deviceVo.setServiceId(order.getServiceModeId());
                deviceVo.setServiceName(order.getServiceModeName());
                Device device = deviceService.getDeviceInfoBySno(order.getSno());
                if (Objects.isNull(device)) {
                    loggerOrder.error("====订单{}d关联的设备{}不存在=====", order.getOrderNo(), order.getSno());
                    continue;
                }
                Product product = productService.getProductByProductId(device.getProductId());
                if (Objects.isNull(product)) {
                    loggerOrder.error("====订单{}关联的设备{}相关的产品{}不存在{}=====", order.getOrderNo(), device.getSno(),
                            device.getProductId());
                    continue;
                }
                OrderExtByQuantity extByQuantity = orderExtByQuantityService.selectById(order.getOrderNo());
                if (Objects.nonNull(extByQuantity)) {
                    deviceVo.setQuantity(extByQuantity.getQuantity());
                    deviceVo.setUnit(extByQuantity.getUnit());
                }
                deviceVo.setProductKey(product.getGizwitsProductKey());
                deviceVo.setMac(device.getMac());
                deviceVo.setDeviceName(device.getName());
                deviceVo.setSno(device.getSno());
                deviceVo.setStatusCode(device.getWorkStatus() + "");
                deviceVo.setStatus(DeviceStatus.getShowName(device.getWorkStatus(), device.getFaultStatus(), device.getLock()));
                deviceVo.setOnlineStatus(device.getOnlineStatus());
                deviceVo.setOnlineStatusDescription(DeviceOnlineStatus.getName(device.getOnlineStatus()));
                deviceList.add(deviceVo);
            }
            return deviceList;
        }
        return null;
    }

    public AppOrderVo getOrderDetail(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        OrderBase orderBase = selectById(orderNo);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId() + "");
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        Device device = deviceService.getDeviceInfoBySno(orderBase.getSno());

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setSno(orderBase.getSno());
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setPayTime(orderBase.getPayTime());
        appOrderVo.setUnit(serviceMode.getUnit());
        appOrderVo.setWorkingMode(serviceMode.getWorkingMode());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setUsername(user.getNickname());
        appOrderVo.setMac(device.getMac());
        appOrderVo.setDeviceLaunchName(device.getLaunchAreaName());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        appOrderVo.setStatusCode(orderBase.getOrderStatus());
        appOrderVo.setStatus(status);
        if (Objects.nonNull(serviceMode)) {
            EntityWrapper<ProductServiceDetail> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("id", orderBase.getServiceModeDetailId());
            ProductServiceDetail productServiceDetail = productServiceDetailService.selectOne(entityWrapper);
            if (Objects.nonNull(productServiceDetail)) {
                if (Objects.nonNull(serviceMode)) {
                    List<ProductServiceDetail> list = productServiceDetailService.selectList(new EntityWrapper<ProductServiceDetail>().eq("service_mode_id", serviceMode.getId()).orderBy("num"));
                    if (CollectionUtils.isNotEmpty(list)) {
                        List<ProductServiceDetailVo> resList = new ArrayList<>();
                        for (int i = 0; i < list.size(); ++i) {
                            ProductServiceDetailVo productServiceDetailVo = new ProductServiceDetailVo(list.get(i));
                            resList.add(productServiceDetailVo);
                        }
                        AppProductServiceDetailVo appServiceModeDetailDto = new AppProductServiceDetailVo();
                        appServiceModeDetailDto.setList(resList);
                        appServiceModeDetailDto.setUnit(serviceMode.getUnit());
                        appOrderVo.setAppServiceModeDetailDto(appServiceModeDetailDto);
                    }
                }

                appOrderVo.setServiceModeDetail(new ProductServiceDetailVo(productServiceDetail));
            }
        }
        return appOrderVo;
    }

    @Override
    public OrderBase getUsingOrderByOpenid(String sno, String openid) {
        //如果根据openid可用找到该用户在该公众号存在订单并且订单状态为使用中，则返回该订单信息
        User user = userService.getUserByIdOrOpenidOrMobile(openid);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        if (!ParamUtil.isNullOrEmptyOrZero(sno)) {
            entityWrapper.eq("sno", sno);
        }

        //syh 只判断充电订单,加上order_type = 1的筛选条件
        entityWrapper.eq("user_id", user.getId())
                .eq("order_status", OrderStatus.USING.getCode()).eq("order_type", 1);
        List<OrderBase> list = selectList(entityWrapper);
        if (ParamUtil.isNullOrZero(list)) {//判断订单是否存在
            return null;
        }
        if (list.size() > 1) {//判断是否存在多个使用中的订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT);
        }
        return list.get(0);
    }

    @Override
    public OrderBase getUsingOrderByUserID(Integer userId) {
        return getUsingOrderByUserID(userId, null);
    }

    @Override
    public OrderBase getUsingOrderByUserID(Integer userId, Device device) {
        //如果根据openid可用找到该用户在该公众号存在订单并且订单状态为使用中，则返回该订单信息

        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        //syh 只判断充电订单,加上order_type = 1的筛选条件
        entityWrapper.eq("user_id", userId)
                .eq("order_status", OrderStatus.USING.getCode()).eq("order_type", 1).orderBy("ctime", false);
        if (Objects.nonNull(device)) {
            entityWrapper.eq("mac", device.getMac());
        }
        List<OrderBase> list = selectList(entityWrapper);
        if (ParamUtil.isNullOrZero(list)) {//判断订单是否存在
            return null;
        }
        if (list.size() > 1) {//判断是否存在多个使用中的订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT);
        }
        return list.get(0);
    }
    @Override
    public AppOrderVo judgeOrder(String orderNo) {
        OrderBase orderBase = selectById(orderNo);
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.buildOrderVo(orderBase, null, null, null);
        return appOrderVo;
    }

    @Override
    @Transactional
    public void earlyEnd(EarlyEndDto earlyEndDto) {
        if (StringUtils.isBlank(earlyEndDto.getOrderNo())) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        OrderBase orderBase = selectById(earlyEndDto.getOrderNo());
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        if (StringUtils.isNotBlank(earlyEndDto.getOpenid())) {
            User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId().toString());
            if (Objects.isNull(user)) {
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            if (!StringUtils.equals(earlyEndDto.getOpenid(), user.getOpenid())) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_NOT_CURRENT_USER);
            }
        } else if (!OrderUtil.isAuthorizedOrder(orderBase, sysUserService)) {
            // 当前系统用户不能看到该订单
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        // 订单是使用中的状态
        if (!orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        // 控制设备结束使用
        Device device = deviceService.getDeviceInfoBySno(orderBase.getSno());
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        Product product = productService.getProductByProductId(device.getProductId());
        if (product == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
        }

        String productKey = product.getGizwitsProductKey();
        JSONObject command = redisService.getProductStatusCommand(productKey, StatusCommandType.FINISH.getCode());
        JSONObject finishCommand = new JSONObject();
        for (String key : command.keySet()) {
            JSONObject object = command.getJSONObject(key);
            if (object != null) {
                Object value = object.get("value");
                if (value != null) {
                    finishCommand.put(key, value);
                }
            }
        }
        if (finishCommand.isEmpty()) {
            finishCommand = command;
        }

        loggerOrder.info("early end order:" + earlyEndDto.getOrderNo() + " control device stop sno:" + device.getSno()
                + " productKey:{} did:{} command:{}", productKey, device.getGizDid(), finishCommand);

        if (finishCommand == null || finishCommand.isEmpty()) {
            LeaseException.throwSystemException(LeaseExceEnums.COMMAND_NOT_EXISTS);
        }

        boolean success = DeviceControlAPI.remoteControl(productKey, device.getGizDid(), finishCommand);
        if (!success) {
            // 控制失败
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CONTROL_FAIL);
        }

        // 提前结束订单
        OrderBase earlyEndOrder = new OrderBase();
        earlyEndOrder.setOrderNo(earlyEndDto.getOrderNo());
        earlyEndOrder.setEarlyEnd(true);
        earlyEndOrder.setEarlyEndTime(new Date());
        updateById(earlyEndOrder);
        loggerOrder.info("early end order:" + earlyEndDto.getOrderNo() + " save early end time");
    }

    @Override
    public List<OrderBase> findByUserIdAndStatus(Integer id, Integer code) {
        return orderBaseDao.findByUserIdAndStatus(id, code);
    }

    private void sendMessage(OrderBase orderBase) {
        //判断是否是续费单,将上一个订单结束
        OrderBase old = selectOne(new EntityWrapper<OrderBase>().eq("renew_order_no", orderBase.getOrderNo()));
        if (old != null) {
            updateOrderStatusAndHandle(old, OrderStatus.FINISH.getCode());
        }
        //将该用户其他待支付订单置为过期
        OrderBase orderBase1 = new OrderBase();
        orderBase1.setUtime(new Date());
        orderBase1.setOrderStatus(OrderStatus.EXPIRE.getCode());
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", orderBase.getUserId()).eq("order_status", OrderStatus.PAYING.getCode()).eq("sno", orderBase.getSno());

        List<OrderBase> toExpireOrderList = selectList(entityWrapper);
        update(orderBase1, entityWrapper);
        for (OrderBase expiredOrder : toExpireOrderList) {
            removeCardDiscount(expiredOrder); // 撤销卡券使用
        }

        resolveLeaseMessage(orderBase);

    }

    @Override
    public void resolveLeaseMessage(OrderBase orderBase) {
        //判断订单的到期提醒时间
        //查看是否设有消息提醒
        loggerOrder.info("处理订单{}的消息提醒", orderBase.getOrderNo());
        Product product = productService.getProductByDeviceSno(orderBase.getSno());
        ProductServiceMode serviceMode = productServiceModeService.getProductServiceMode(orderBase.getServiceModeId());
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
//        MessageTemplate messageTemplate = messageTemplateService.getByProductIdAndServiceId(product.getId(), serviceMode.getId());
        List<MessageTemplate> messageTemplateList = messageTemplateService.selectList(new EntityWrapper<MessageTemplate>().eq("product_id", product.getId()).eq("service_id", serviceMode.getId())
                .eq("depend_on_data_point", 0).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        double days = orderExtByQuantity.getQuantity();
        int quality = Integer.parseInt(new java.text.DecimalFormat("0").format(days));
        //将下单时长转为毫秒
        long qualityTime = 0;
        loggerOrder.info("判断收费模式的收费类型：serviceType=" + serviceMode.getServiceType());
        switch (serviceMode.getUnit()) {
            case "分":
                qualityTime = quality * 60 * 1000L;
                //订单到期时间
                Date deadLine = DateKit.addMinute(orderBase.getPayTime(), quality);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "时":
                qualityTime = quality * 60 * 60 * 1000L;
                //订单到期时间
                deadLine = DateKit.addHour(orderBase.getPayTime(), quality);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "天":
                qualityTime = quality * 24 * 60 * 60 * 1000L;
                //订单到期时间
                deadLine = DateKit.addDate(orderBase.getPayTime(), quality);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "月":
                int dayInMonth = DateKit.getDay(orderBase.getPayTime());
                qualityTime = quality * dayInMonth * 24 * 60 * 60 * 1000L;
                //订单到期时间
                deadLine = DateKit.addDate(orderBase.getPayTime(), dayInMonth);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "周":
                qualityTime = quality * 7 * 24 * 60 * 60 * 1000L;
                deadLine = DateKit.addDate(orderBase.getPayTime(), 7);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            case "年":
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(orderBase.getPayTime());
                calendar.add(Calendar.YEAR, 1);
                deadLine = calendar.getTime();
                qualityTime = DateKit.differentDays(orderBase.getPayTime(), deadLine);
                loggerOrder.info("订单到期时间 deadLine = " + deadLine.toString());
                break;
            default:
                break;
        }

        long pay = orderBase.getPayTime().getTime();

        if (!ParamUtil.isNullOrEmptyOrZero(messageTemplateList)) {
            for (MessageTemplate messageTemplate : messageTemplateList) {
                if (messageTemplate.getRateType().equals(RateType.PRECENT.getCode())) {
                    Double rate = messageTemplate.getRate();
                    long metion1 = (long) (pay + (1 - rate) * qualityTime);
                    String str = (new SimpleDateFormat("yyyy-MM-dd HH:mm")).format(metion1);
                    loggerOrder.info("缓存订单到期时间：time = " + str + "，，订单号：orderNo = " + orderBase.getOrderNo());
                    redisService.cacheOrderLeaseRemind(str, orderBase);
                } else if (messageTemplate.getRateType().equals(RateType.NUM.getCode())) {
                    double rent = messageTemplate.getRate();
                    long metion2 = (long) (pay + (days - rent) * 24 * 60 * 60 * 1000L);
                    String str = (new SimpleDateFormat("yyyy-MM-dd HH:mm")).format(metion2);
                    loggerOrder.info("缓存订单到期时间：time = " + str + "，，订单号：orderNo = " + orderBase.getOrderNo());
                    redisService.cacheOrderLeaseRemind(str, orderBase);
                }
            }
        }
    }


    // syh 备注： 换电柜订单状态
    private void handleDueToOrderStatus(OrderBase orderBase, Date updateTime) {
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        loggerOrder.info("====>订单状态为" + orderBase.getOrderStatus() + "执行操作");
        OrderStatus orderStatus = OrderStatus.getOrderStatus(orderBase.getOrderStatus());
        switch (orderStatus) {
            case EXPIRE: // 过期
                removeCardDiscount(orderBase); // 撤销卡券使用
                break;
            case PAYED:
                //syh
                loggerOrder.info("====>ssss订单状态为" + orderBase.getOrderStatus() + "执行操作");
                //CommonEventPublisherUtils.publishEvent(new WxPayCallbackEvent("WxPayCallback", orderBase));
                //createGizUserAndBindGizevice(orderBase);
                break;
            case FAIL:
                loggerOrder.debug("订单支付失败操作，该状态无操作===");
                break;
            case USING:
                loggerOrder.debug("订单使用中操作，该状态无操作====");
                //OrderBase updateOrderServiceTime = new OrderBase();
                //updateOrderServiceTime.setOrderNo(orderBase.getOrderNo());
                //updateOrderServiceTime.setServiceStartTime(updateTime);
                //updateOrderServiceTime.setServiceEndTime(getOrderServiceEndTime(orderBase, updateTime));
                //loggerOrder.debug("订单使用时间 {} {}", updateOrderServiceTime.getServiceStartTime(), updateOrderServiceTime.getServiceEndTime());
                //updateById(updateOrderServiceTime);
                //sendMessage(orderBase);
                break;
            case FINISH: // 订单已完成
                //refundIfNeed(orderBase, updateTime);
                break;
        }
    }

    // syh 新增 充电柜订单状态
    private void handleDueToOrderChargeStatus(OrderBase orderBase, Date updateTime) {
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        loggerOrder.info("====>订单状态为charge" + orderBase.getOrderStatus() + "执行操作");
        OrderStatus orderStatus = OrderStatus.getOrderStatus(orderBase.getOrderStatus());
        switch (orderStatus) {
            case USING:
                //syh
                loggerOrder.info("====>ssss订单状态为" + orderBase.getOrderStatus() + "执行操作");

                break;
            case FAIL:
                loggerOrder.debug("订单支付失败操作，该状态无操作===");
                break;
            case PAYED:
                /*
                loggerOrder.debug("订单使用中操作，该状态无操作====");
                OrderBase updateOrderServiceTime = new OrderBase();
                updateOrderServiceTime.setOrderNo(orderBase.getOrderNo());
                updateOrderServiceTime.setServiceStartTime(updateTime);
                updateOrderServiceTime.setServiceEndTime(getOrderServiceEndTime(orderBase, updateTime));
                loggerOrder.debug("订单使用时间 {} {}", updateOrderServiceTime.getServiceStartTime(), updateOrderServiceTime.getServiceEndTime());
                updateById(updateOrderServiceTime);
                sendMessage(orderBase);
                break;
                */
                //syh
                loggerOrder.info("====>ssss订单状态为" + orderBase.getOrderStatus() + "执行操作");
                //CommonEventPublisherUtils.publishEvent(new WxPayCallbackEvent("WxPayCallback", orderBase));
                //createGizUserAndBindGizevice(orderBase);

                /*OrderBase updateOrderServiceTime = new OrderBase();
                updateOrderServiceTime.setOrderNo(orderBase.getOrderNo());
                updateOrderServiceTime.setServiceStartTime(updateTime);
                updateOrderServiceTime.setServiceEndTime(getOrderServiceEndTime(orderBase, updateTime));
                loggerOrder.debug("订单使用时间 {} {}", updateOrderServiceTime.getServiceStartTime(), updateOrderServiceTime.getServiceEndTime());
                updateById(updateOrderServiceTime);*/

            case FINISH: // 订单已完成
                loggerOrder.info("====>ssss订单状态为" + orderBase.getOrderStatus() + "执行操作");
                //syh 0814这里千万不能退款，不然钱全部回到用户账上去了。
                //refundIfNeed(orderBase, updateTime);
                break;
        }
    }


    /**
     * 如果订单需要退款则执行退款操作
     *
     * @param orderBase
     * @param updateTime
     */
    private void refundIfNeed(OrderBase orderBase, Date updateTime) {

        if (!OrderUtil.isEarlyEnd(orderBase)) { // 不能退款
            return;
        }

        Integer availableTime = CommonUtil.getAvailableTime(orderBase.getCommand());

        if (availableTime == null) {
            loggerOrder.warn("orderNo={},command={} can not get Available_Time", orderBase.getOrderNo(), orderBase.getCommand());
            return;
        }

        Date set = orderBase.getServiceEndTime();
        orderBase.setServiceEndTime(updateTime);

        BigDecimal usedMoney = OrderUtil.calcUsedMoney(orderBase, availableTime);

        orderBase.setServiceEndTime(set);

        loggerOrder.info("orderNo={},usedMoney={},amount={}", orderBase.getOrderNo(), usedMoney, orderBase.getAmount());

        if (CommonUtil.isZero(usedMoney.subtract(CommonUtil.round(orderBase.getAmount(), 2)))) { // 不能退款
            return;
        }

        try {
            tradeBaseService.refund(orderBase, usedMoney, 0 /*只能退款一次*/);
        } catch (Exception e) {
            loggerOrder.error("orderNo=" + orderBase.getOrderNo(), e);
        }
    }

    private Date getOrderServiceEndTime(OrderBase orderBase, Date startTime) {
        Date serviceEndTime = null;
        Integer at = CommonUtil.getAvailableTime(orderBase.getCommand());
        if (at != null) {
            serviceEndTime = DateKit.addMinute(startTime, at);
        }
        return serviceEndTime;
    }

    private void createGizUserAndBindGizevice(OrderBase orderBase) {
        //获取当前设备的产品
        Product product = productService.getProductByDeviceSno(orderBase.getSno());
        User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId() + "");
        //支付回调成功就说明该订单可用
        //判断redis里面是否存在token和uid等信息
        if (StringUtils.isEmpty(redisService.getUserTokenByUserName(user.getUsername()))) {
            String res = GizwitsUtil.createUser(user.getUsername(), product.getGizwitsAppId());
            JSONObject json = JSONObject.parseObject(res);
            redisService.setUserTokenByUsername(user.getUsername(), String.valueOf(json.get("uid")),
                    String.valueOf(json.get("token")),
                    Long.valueOf(String.valueOf(json.get("expire_at"))));
            //异步绑定设备
            CommonEventPublisherUtils.publishEvent(new BindGizwitsDeviceEvent("BindGizwitsDevice", product.getId(), String.valueOf(json.get("token")), orderBase.getSno(), user.getUsername()));
        } else { //如果存在就绑定该设备
            String userToken = redisService.getUserTokenByUserName(user.getUsername());
            CommonEventPublisherUtils.publishEvent(new BindGizwitsDeviceEvent("BindGizwitsDevice", product.getId(), userToken, orderBase.getSno(), user.getUsername()));
        }
    }

    @Override
    public Page<WXOrderListDto> WxOrderListPage(Pageable<OrderQueryByMobileDto> pageable) {
        OrderQueryByMobileDto dto = pageable.getQuery();
        String mobile = dto.getMobile();
        User user = userService.getUserByIdOrOpenidOrMobile(mobile);
        dto.setUserId(user.getId());
        Page<OrderBase> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        Page<OrderBase> page1 = selectPage(page, QueryResolverUtils.parse(dto, new EntityWrapper<OrderBase>()));
        List<OrderBase> list = page1.getRecords();
        List<WXOrderListDto> wxOrderListDtos = new ArrayList<>(list.size());
        for (OrderBase orderBase : list) {
            WXOrderListDto wxOrderListDto = getWxOrderListDto(orderBase);
            wxOrderListDtos.add(wxOrderListDto);
        }
        Page<WXOrderListDto> result = new Page<>();
        BeanUtils.copyProperties(page1, result);
        result.setRecords(wxOrderListDtos);
        return result;
    }


    @Transactional
    public Boolean checkAndUpdateConsumeOrder(String orderNo, Double totalFee) {
        loggerOrder.info("订单 orderNo ：{} 处理", orderNo);
        OrderBase orderBase = getOrderBaseByOrderNo(orderNo);
        if (orderBase == null) {
            loggerOrder.error("====>>>>> 订单orderNo[" + orderBase.getOrderNo() + "]在系统中未找到");
            return false;
        }
        //检查订单的状态是否是未支付
        if (orderBase.getPayTime() != null || OrderStatus.PAYED.getCode().equals(orderBase.getOrderStatus())) {
            loggerOrder.warn("====>>>> 订单tradeNo[" + IdGenerator.generateTradeNo(orderBase.getOrderNo()) + "]的状态为已支付,本次支付回调不做处理");
            return false;
        }

        //检查订单金额是否一致,注:微信回调中的金额单位是分,需要转换为元
        //if (!totalFee.equals(orderBase.getAmount())) {
        if (orderBase.getAmount() - totalFee > 0.2) {

            //syh bug 这里暂时不做判断（因为充电订单金额是实时更新的）
            // syh 只要相差不大，都允许.这里指定0.2元。
            loggerOrder.error("====>>>>> 订单charge orderNo[" + orderNo + "]的金额为[" + orderBase.getAmount() + "]与支付回调的金额[" + totalFee + "]的金额不匹配,这里只做日志记录，仍返回true.");
            return false;
        }

        orderBase.setPayTime(new Date());
        //syh bug
        updateOrderChargeStatusAndHandle(orderBase, OrderStatus.PAYED.getCode());
        orderPayRecordService.updateOne(orderBase.getOrderNo(), OrderStatus.PAYED.getCode());

        return true;
    }


    @Override
    public AppOrderVo getForAppOrder(AppUsingOrderDto orderDto) {
        loggerOrder.info("查询使用中的订单.baobao");
        User user = userService.getCurrentUser();

        OrderBase orderBase = getUsingOrderByUserID(user.getId());
        //如果不存在就返回null回去
        if (Objects.isNull(orderBase)) {
            return null;
        }

        //修改OrderChargeByTime
        OrderChargeByTime orderChargeByTime = updateOrderChargeByTime(orderBase);

        AppOrderChargeVo appOrderChargeVo = new AppOrderChargeVo();
        appOrderChargeVo.setOrderNo(orderBase.getOrderNo());

        appOrderChargeVo.setPriceCharge(new BigDecimal(orderChargeByTime.getPriceCharge()));

        appOrderChargeVo.setTmCharge(new BigDecimal(orderChargeByTime.getTmCharge()));

        appOrderChargeVo.setTmStorage(new BigDecimal(orderChargeByTime.getTmStorage()));

        //orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP)
        appOrderChargeVo.setPriceCharge(new BigDecimal(orderChargeByTime.getPriceCharge()));

        appOrderChargeVo.setPriceStorage(new BigDecimal(orderChargeByTime.getPriceStorage()));

        appOrderChargeVo.setAmountCharge(new BigDecimal(orderChargeByTime.getAmountCharge()));

        appOrderChargeVo.setAmountStorage(new BigDecimal(orderChargeByTime.getAmountStorage()));

        //充电结束时间
        appOrderChargeVo.setChargeEndTime(orderChargeByTime.getChargeEndTime());
        //免费储物结束时间
        appOrderChargeVo.setFreeStorageEndTime(orderChargeByTime.getFreeStorageEndTime());
        //免费储物开始时间
        appOrderChargeVo.setFreeStorageStartTime(orderChargeByTime.getFreeStorageStartTime());

        //闲时储物累计时长(小时)
        appOrderChargeVo.setFreeStorageTime(new BigDecimal(orderChargeByTime.getFreeStorageTime()));
        //忙时累计时长(小时)
        appOrderChargeVo.setBusyStorageTime(new BigDecimal(orderChargeByTime.getBusyStorageTime()));
        //忙时累计金额(元)
        appOrderChargeVo.setAmountBusyTime(new BigDecimal(orderChargeByTime.getAmountBusyTime()));
        //闲时储物费用
        appOrderChargeVo.setAmountFreetime(new BigDecimal(orderChargeByTime.getAmountFreeTime()));

        appOrderChargeVo.setAmountTotal(new BigDecimal(orderChargeByTime.getAmountTotal()));

        appOrderChargeVo.setIdx(orderChargeByTime.getIdx());

        AppOrderVo appOrderVo = getAppOrderVo(orderBase);
        appOrderVo.setAppOrderChargeVo(appOrderChargeVo);

        Device device = deviceService.getDeviceInfoBySno(orderBase.getSno());
        appOrderVo.setDeviceName(device.getName());

        return appOrderVo;
    }


    /*syh 备注*/
    private AppOrderVo getAppOrderVo(OrderBase orderBase) {
        ProductServiceMode produtServiceMode = productServiceModeService.selectById(orderBase.getServiceModeId());

        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        if (Objects.isNull(orderExtByQuantity)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_EXT_QUANTITY_NOT_EXIST);
        }

        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setSno(orderBase.getSno());
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setPayTime(orderBase.getPayTime());
        appOrderVo.setUnit(produtServiceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setDuration(orderExtByQuantity.getQuantity() + "");
        appOrderVo.setStatusCode(orderBase.getOrderStatus());
        String status = OrderStatus.getOrderStatus(orderBase.getOrderStatus()).getMsg();
        appOrderVo.setStatus(status);

        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(orderBase.getOrderNo());
        if (orderExtCabinet != null) {
            appOrderVo.setBatterySno(orderExtCabinet.getBatterySno());
            DeviceExtBatteryDto batteryDto = deviceExtBatteryDao.detail(orderExtCabinet.getBatterySno());
            if (batteryDto != null) {
                appOrderVo.setBatteryOnlineStatus(batteryDto.getOnlineStatus());
                appOrderVo.setBatteryMac(batteryDto.getMac());
                appOrderVo.setBarCode(batteryDto.getBarCode());
            }
        }
        return appOrderVo;
    }


    @Override
    public Page<AppOrderVo> getForAppOrderList(Pageable<AppOrderListDto> pageable) {
        Page<OrderBase> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
        User user = userService.getCurrentUser();
        entityWrapper.eq("user_id", user.getId())
                .eq("order_status", OrderStatus.USING.getCode());
        Page<OrderBase> page1 = selectPage(page, QueryResolverUtils.parse(pageable.getQuery(), entityWrapper));
        Page<AppOrderVo> result = new Page<>();
        BeanUtils.copyProperties(page1, result);
        page1.getRecords().forEach(itme -> {
            result.getRecords().add(getAppOrderVo(itme));
        });

        return result;
    }


    public AppOrderVo getForAppOrder(String orderNo) {
        OrderBase orderBase = selectById(orderNo);
        //如果不存在就返回null回去
        loggerOrder.info("执行到using order get for app order");
        if (Objects.isNull(orderBase)) {
            return null;
        }
        ProductServiceMode produtServiceMode = productServiceModeService.selectById(orderBase.getServiceModeId());

        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderBase.getOrderNo());
        if (Objects.isNull(orderExtByQuantity)) {

            LeaseException.throwSystemException(LeaseExceEnums.ORDER_EXT_QUANTITY_NOT_EXIST);
        }
        AppOrderVo appOrderVo = new AppOrderVo();
        appOrderVo.setSno(orderBase.getSno());
        appOrderVo.setPayMoney(new BigDecimal(orderBase.getAmount()).setScale(2, BigDecimal.ROUND_HALF_UP));
        appOrderVo.setPayTime(orderBase.getPayTime());
        appOrderVo.setUnit(produtServiceMode.getUnit());
        appOrderVo.setCtime(orderBase.getCtime());
        appOrderVo.setOrderNo(orderBase.getOrderNo());
        appOrderVo.setDuration(orderExtByQuantity.getQuantity() + "");
        return appOrderVo;
    }

    public AppOrderDetailVo getOrderDetailForApp(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        OrderBase orderBase = selectById(orderNo);
        if (Objects.isNull(orderBase)) {
            loggerOrder.error("====订单{}不存在====", orderBase.getOrderNo());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        Device device = deviceService.selectById(orderBase.getSno());
        if (Objects.isNull(device)) {
            loggerOrder.error("====订单{}关联的设备{}不存在====", orderBase.getOrderNo(), orderBase.getSno());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        User user = userService.getUserByIdOrOpenidOrMobile(orderBase.getUserId() + "");
        if (Objects.isNull(user)) {
            loggerOrder.error("====订单{}关联的用户{}不存在===", orderBase.getOrderNo(), orderBase.getUserId());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }

        Operator operator = operatorService.getOperatorByAccountId(orderBase.getSysUserId());
        if (Objects.isNull(operator)) {
            loggerOrder.error("====订单{}关联的运营商sysAccountId:{}不存在====", orderBase.getOrderNo(), orderBase.getSysUserId());
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }

        // ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        // if (Objects.isNull(serviceMode)) {
        //     loggerOrder.error("====订单{}关联的收费模式{}不存在====", orderBase.getOrderNo(), orderBase.getServiceModeDetailId());
        //     LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        // }
        // double price = productServiceDetailService.getMinPrice(serviceMode.getServiceTypeId());
        // double amount = orderBase.getAmount();
        // double num = new BigDecimal((amount/price)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();

        //只需要列出下单的时候的收费情况
        OrderExtByQuantity orderExtByQuantity = orderExtByQuantityService.selectById(orderNo);
        ProductServiceDetail serviceDetail = new ProductServiceDetail();
        if (orderExtByQuantity != null) {
            serviceDetail.setUnit(orderExtByQuantity.getUnit());
            serviceDetail.setNum(orderExtByQuantity.getQuantity());
            serviceDetail.setPrice(orderExtByQuantity.getPrice());
            serviceDetail.setServiceType(orderExtByQuantity.getServiceType());
        }
        AppOrderDetailVo appOrderDetailVo = new AppOrderDetailVo();
        appOrderDetailVo.setCtime(orderBase.getCtime());
        appOrderDetailVo.setPayTime(orderBase.getPayTime());
        appOrderDetailVo.setPayType(PayType.getName(orderBase.getPayType()));
        appOrderDetailVo.setServiceName(orderBase.getServiceModeName());
        appOrderDetailVo.setServiceId(orderBase.getServiceModeId());
        appOrderDetailVo.setMoney(orderBase.getAmount());
        appOrderDetailVo.setCardDiscount(orderBase.getCardDiscount());
        appOrderDetailVo.setOrderNo(orderNo);
        if (StringUtils.isBlank(user.getNickname())) {
            appOrderDetailVo.setUsername(user.getUsername());
        } else {
            appOrderDetailVo.setUsername(user.getNickname());
        }
        appOrderDetailVo.setMac(device.getMac());
        appOrderDetailVo.setSno(device.getSno());
        appOrderDetailVo.setDeviceName(device.getName());
        appOrderDetailVo.setLaunchName(orderBase.getLaunchAreaName() == null ? device.getLaunchAreaName() : orderBase.getLaunchAreaName());
        appOrderDetailVo.setOperatorName(operator.getName());
        appOrderDetailVo.setServiceDetail(new ProductServiceModeDetailForAppDto(serviceDetail));
        appOrderDetailVo.setUnit(serviceDetail.getUnit());
        appOrderDetailVo.setDuration(serviceDetail.getNum());
        appOrderDetailVo.setStatusCode(orderBase.getOrderStatus());
        appOrderDetailVo.setStatus(OrderStatus.getMsg(orderBase.getOrderStatus()));

        OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectById(orderBase.getOrderNo());
        if (orderExtCabinet != null) {
            appOrderDetailVo.setBatterySno(orderExtCabinet.getBatterySno());
            DeviceExtBatteryDto batteryDto = deviceExtBatteryDao.detail(orderExtCabinet.getBatterySno());
            if (batteryDto != null) {
                appOrderDetailVo.setBatteryMac(batteryDto.getMac());
                appOrderDetailVo.setBarCode(batteryDto.getBarCode());
                appOrderDetailVo.setBatteryOnlineStatus(batteryDto.getOnlineStatus());
            }
        }

        return appOrderDetailVo;
    }

    @Override
    public void checkNeedClockCorrect(Device device, String productKey) {
        if (Objects.isNull(device)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("===checkNeedClockCorrect==设备不存在");
            }
            return;
        }
        //使用中订单
        OrderBase orderBase = getDeviceLastUsingOrder(device.getSno());
        if (Objects.isNull(orderBase)) {
            if (loggerOrder.isDebugEnabled()) {
                //loggerOrder.debug("====设备{}不存在正在使用中的订单====", device.getSno());
            }
            orderBase = getDeviceLastOrderByStatus(device.getSno(), OrderStatus.PAYED.getCode());
            if (Objects.isNull(orderBase)) {
                //loggerOrder.debug("====设备{}不存在支付完成的订单,不执行时钟校准====", device.getSno());
                return;
            }
        }
        //订单的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        if (Objects.isNull(serviceMode)) {
            if (loggerOrder.isDebugEnabled()) {
                //loggerOrder.debug("====设备{}的订单{}的收费模式{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId());
            }
            return;
        }
        //收费模式的收费指令
        ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
        if (Objects.isNull(commandConfig)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}的收费指令{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId(), serviceMode.getServiceTypeId());
            }
            return;
        }
        //收费指令是否需要时钟校准
        if (!commandConfig.getIsClockCorrect().equals(BooleanEnum.TRUE.getCode())) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}的收费指令{}不需要时钟校准功能====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId(), serviceMode.getServiceTypeId());
            }
            return;
        }

        redisService.cacheNeedClockCorrectDevice(productKey, device.getMac());


    }

    @Override
    public boolean handleNeedClockCorrect(String productKey, Device device, JSONObject realTimeData) {

        //使用中订单
        OrderBase orderBase = getDeviceLastUsingOrder(device.getSno());
        if (Objects.isNull(orderBase)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}不存在正在使用中的订单====", device.getSno());
            }
            orderBase = getDeviceLastOrderByStatus(device.getSno(), OrderStatus.PAYED.getCode());
            if (Objects.isNull(orderBase)) {
                loggerOrder.debug("====设备{}不存在支付完成的订单,不执行时钟校准====", device.getSno());
                return false;
            }
        }

        //订单的收费模式
        ProductServiceMode serviceMode = productServiceModeService.selectById(orderBase.getServiceModeId());
        if (Objects.isNull(serviceMode)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId());
            }
            return false;
        }

        if (Objects.isNull(serviceMode)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId());
            }
            return false;
        }
        //收费模式的收费指令
        ProductCommandConfig commandConfig = productCommandConfigService.selectById(serviceMode.getServiceTypeId());
        if (Objects.isNull(commandConfig)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的收费模式{}的收费指令{}不存在====", device.getSno(), orderBase.getOrderNo(), orderBase.getServiceModeId(), serviceMode.getServiceTypeId());
            }
            return false;
        }

        //订单使用中的状态流
        OrderStatusFlow orderStatusFlow = orderStatusFlowService.selectOne(new EntityWrapper<OrderStatusFlow>().eq("order_no", orderBase.getOrderNo()).eq("now_status", OrderStatus.USING.getCode()));
        if (Objects.isNull(orderStatusFlow)) {
            if (loggerOrder.isDebugEnabled()) {
                loggerOrder.debug("====设备{}的订单{}的使用中时间未找到====", device.getSno(), orderBase.getOrderNo());
            }
            return false;
        }

        JSONObject orderCommand = JSONObject.parseObject(orderBase.getCommand());
        if (!orderCommand.containsKey(commandConfig.getClockCorrectDatapoint())) {
            loggerOrder.warn("====设备{}的订单{}的指令{}中不包含时钟校准的数据点{}====", device.getSno(), orderBase.getOrderNo(), orderBase.getCommand(), commandConfig.getClockCorrectDatapoint());
            return false;
        }

        Double diffMinutes = (double) (System.currentTimeMillis() - orderStatusFlow.getCtime().getTime()) / (1000 * 60);

        //未配置数据点换算值,默认设置为1
        if (Objects.isNull(commandConfig.getCalculateValue()) || commandConfig.getCalculateValue() == 0) {
            commandConfig.setCalculateValue(1);
        }
        //未配置校准的误差范围,默认值设置为0
        if (Objects.isNull(commandConfig.getErrorRange())) {
            commandConfig.setErrorRange(0);
        }

        loggerOrder.debug("=====设备{}的收费模式有时钟校准的需求,根据订单{}获取购买时指令{}===", device.getMac(), orderBase.getOrderNo(), orderCommand.toJSONString());
        if (realTimeData.containsKey(commandConfig.getClockCorrectDatapoint())) {
            Double lastRemainTime = realTimeData.getDouble(commandConfig.getClockCorrectDatapoint());
            Double maxRangeValue = lastRemainTime * commandConfig.getCalculateValue() + commandConfig.getErrorRange();
            Double minRangeValue = lastRemainTime * commandConfig.getCalculateValue() - commandConfig.getErrorRange();

            Double sendValue = (orderCommand.getDouble(commandConfig.getClockCorrectDatapoint()) * commandConfig.getCalculateValue() - diffMinutes) / commandConfig.getCalculateValue();
            sendValue = Math.ceil(sendValue);
            if (sendValue.equals(lastRemainTime)) {
                loggerOrder.debug("=====设备{}的收费校准就按出来的值{}与设备上报的值{}相同,不用执行命令下发=====", device.getMac(), sendValue, lastRemainTime);
                redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                return false;
            }

            if (diffMinutes >= maxRangeValue || diffMinutes <= minRangeValue) {
                if (sendValue <= 0) {
                    redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                    return false;
                }
                orderCommand.put(commandConfig.getClockCorrectDatapoint(), sendValue);
                loggerOrder.debug("=====设备{}下发指令{}====", device.getMac(), orderCommand.toJSONString());
                if (deviceService.remoteDeviceControl(device.getSno(), orderCommand)) {
                    redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                    return true;
                }
            } else {
                loggerOrder.debug("====设备{}上报的数据点值为{}与计算误差值{}计算后的返回不在实时时间{}范围内,不执行时钟校准", device.getMac(), lastRemainTime, commandConfig.getErrorRange(), diffMinutes);
                redisService.deleteNeedClockCorrectDevice(productKey, device.getMac());
                return false;
            }
        } else {
            loggerOrder.debug("====设备{}有时钟校准订单{},但此次上报内容{}中未包含校准数据点{},此次上报忽略====", device.getMac(), orderBase.getOrderNo(), realTimeData.toJSONString(), commandConfig.getClockCorrectDatapoint());
        }

        return false;
    }

    /**
     * 改进方法
     * @param orderBase
     * @param reason
     */
    @Override
    public void handleAbnormalOrder(OrderBase orderBase, OrderAbnormalReason reason) {
        /*orderBase.setAbnormalReason(reason.getCode());
        updateOrderStatusAndHandle(orderBase, OrderStatus.ABNORMAL.getCode());*/
        handleAbnormalOrder(orderBase,reason,null);
    }

    /**
     * @Author fuzball
     * @Description 改进方法，增加备注，方便记录订单异常的情况，且故障原因
     * @Date 2018/11/26 11:13 
     * @Param 
     * @return 
     **/
    @Override
    public void handleAbnormalOrder(OrderBase orderBase, OrderAbnormalReason reason,String remark) {
        orderBase.setAbnormalReason(reason.getCode());
        orderBase.setRemark(remark);
        updateOrderStatusAndHandle(orderBase, OrderStatus.ABNORMAL.getCode());
    }

    @Override
    public void updateAmountByCardDiscount(String orderNo, String cardId, String cardCode, BigDecimal cardDiscount) {
        int rows = baseMapper.updateAmountByCardDiscount(orderNo, cardId, cardCode, cardDiscount);
        if (rows == 0) {
            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }
    }

    @Override
    @Transactional
    public void removeCardDiscount(OrderBase orderBase) {
        loggerOrder.info("order {} remove card discount cardId {} code {}", orderBase.getSno(), orderBase.getCardId(), orderBase.getCardCode());
        int rows = baseMapper.updateByRemovingCardDiscount(orderBase.getOrderNo());
        if (rows > 0) {
            cardService.rollbackCardConsumption(orderBase);
            orderBase.setCardId(null);
            orderBase.setCardCode(null);
            orderBase.setCardDiscount(null);
        }
    }

    //syh 0830
    @Override
    public double getUserAmountByDay(Integer userId, String queryDate) {
        return orderBaseDao.findTotalAmountByUserIdAndDate(userId, queryDate);
    }

    /**
     * 获取订单闲时时长，返回单位分钟
     *
     * @param orderCtime
     * @param orderEndtime
     * @return
     */
    public Integer getOrderfreeTimeToMinute(Date orderCtime, Date orderEndtime) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        if(orderEndtime.before(orderCtime)){ //错误参数判断
            return 0;
        }
        /*Calendar statTEST = Calendar.getInstance()模拟测试多天计算
        statTEST.setTime(orderEndtime);
        statTEST.add(Calendar.DATE, 1);
        statTEST.set(Calendar.HOUR_OF_DAY,4);
        orderEndtime = statTEST.getTime();*/
        int dif = 0;
        Date ctime = orderCtime;//创建时间
        Date endtime = orderEndtime;//订单结束时间
        Date ctime23 = null;//创建当天23:00
        Date mortime = null;//次日5:00
        //空闲时间
        long leisure = 0;

        //当前时间
        Calendar stat = Calendar.getInstance();

        loggerOrder.info("订单创建：" + format.format(ctime));//订单创建时间
        loggerOrder.info("订单结束：" + format.format(endtime));//订单结束时间

        /**
         * 设置闲时开始、结束时间数据库、系统可配置
         */
        //取配置的闲时时间开始和结束时间段
        SysLeisureTime sysLeisureTime = sysLeisureTimeService.getSysLeisureTime();
        //闲时开始/结束时段
        int startFree, endFree, addHours;
        boolean isNextDay = false;
        if (ParamUtil.isNullOrEmptyOrZero(sysLeisureTime)) {
            loggerOrder.info("取默认 闲时忙时 配置");
            startFree = SysConfigUtils.get(CommonSystemConfig.class).getStart();
            endFree = SysConfigUtils.get(CommonSystemConfig.class).getEnd();
        } else {
            loggerOrder.info("取指定 闲时忙时 配置");
            startFree = sysLeisureTime.getStart();
            endFree = sysLeisureTime.getEnd();
        }
        //计算闲时开始和结束时间间隔几小时
        //计算闲时开始和结束时间间隔几小时 (end、start设置时不能相等，波哥说没有这种情况，因为改情况大于等于24小时)
        if (startFree == endFree) {
            loggerOrder.error("闲时开始时间等于闲时结束时间！");
            LeaseException.throwSystemException(LeaseExceEnums.ILLEGAL_PARAMETERS);
        }

        try {
            stat.setTime(ctime);//订单当天23点
            if (startFree > endFree) {
                //次日时间
                addHours = 24 - startFree + endFree;
                isNextDay = true;
            } else {
                //当日时间
                addHours = endFree - startFree;
            }
            if (stat.get(Calendar.HOUR_OF_DAY) < addHours) {
                //isNextDay = true;
                stat.add(Calendar.DATE, -1);
            }
            stat.set(Calendar.HOUR_OF_DAY, 0);
            stat.set(Calendar.MINUTE,0);
            stat.set(Calendar.SECOND, 0);
            stat.set(Calendar.MILLISECOND, 0);
            stat.add(Calendar.HOUR_OF_DAY, startFree); //设置闲时开始时间
            ctime23 = stat.getTime();
            loggerOrder.info("当天" + startFree + "点：" + format.format(ctime23));

            //设置闲时结束时间
            stat.add(Calendar.HOUR_OF_DAY, addHours);
            mortime = stat.getTime();
            if (isNextDay) {
                loggerOrder.info("次日结束" + endFree + "点：" + format.format(mortime));
            } else {
                loggerOrder.info("当日结束" + endFree + "点：" + format.format(mortime));
            }

            dif = TimeUtils.dayDiff(ctime, endtime);//计算订单创建到结束 间隔多少天
            loggerOrder.info("相差：" + dif + " 时间：" + ((endtime.getTime() - ctime.getTime()) / 1000 / 60) + "分钟");

            loggerOrder.info("次日闲时忙时==》判断是否在订单当天" + startFree + "点之后：" + (ctime23.getTime() <= endtime.getTime()));
            //判断订单结束时间是否在订单当天23点之后
            if (ctime23.getTime() <= endtime.getTime()) {
                for (int i = 0; i < dif + 1; i++) {
                    //如果为真，则在闲时时间
                    loggerOrder.info("判断是否在当日结束" + endFree + "点之后：" + (mortime.getTime() <= endtime.getTime()));
                    loggerOrder.info("=={}===ctime23:{},ctime:{}, mortime:{} , endtime:{}", i, format.format(ctime23), format.format(ctime), format.format(mortime), format.format(endtime));
                    if (mortime.getTime() <= endtime.getTime()) {
                        //计算闲时时间长 + 6
                        if (ctime23.getTime() <= ctime.getTime() && ctime.getTime() > mortime.getTime()) {
                            loggerOrder.info("不在闲时内：" + format.format(ctime));

                        } else if (ctime23.getTime() <= ctime.getTime() && ctime.getTime() <= mortime.getTime()) {
                            loggerOrder.info("创建时间是否在闲时内：" + format.format(ctime));
                            leisure = leisure + mortime.getTime() - ctime.getTime();
                        } else {
                            loggerOrder.info("计算整个闲时");
                            leisure = leisure + mortime.getTime() - ctime23.getTime();
                        }
                        loggerOrder.info("闲时时间1：" + leisure / 1000 / 60 + "分钟");
                        //判断订单是否在次日23点之后
                        stat.setTime(ctime23);
                        stat.add(Calendar.DATE, 1);
                        ctime23 = stat.getTime();
                        loggerOrder.info("下个" + startFree + "点：" + format.format(ctime23));
                        loggerOrder.info("判断是否在下个" + startFree + "点之后：" + (ctime23.getTime() <= endtime.getTime()));
                        if (ctime23.getTime() <= endtime.getTime()) {
                            //计算结束时间
                            stat.setTime(mortime);
                            stat.add(Calendar.DATE, 1);
                            mortime = stat.getTime();
                            loggerOrder.info("下个结束" + endFree + "点：" + format.format(mortime));

                        } else {
                            loggerOrder.info("判断是否在" + format.format(mortime.getTime()) + " 之前：" + (mortime.getTime() >= endtime.getTime()));
                            if (mortime.getTime() >= endtime.getTime()) {
                                leisure = leisure + endtime.getTime() - mortime.getTime();
                                loggerOrder.info("闲时时间3：" + leisure / 1000 / 60 + "分钟");
                            }
                            loggerOrder.info("终止循环：");
                            break;
                        }
                    } else {
                        if (ctime23.getTime() <= ctime.getTime()) {//开始时间在 23之后
                            leisure = leisure + endtime.getTime() - ctime.getTime();
                            loggerOrder.info("闲时时间2：" + leisure / 1000 / 60 + "分钟");

                        } else {//开始时间在 23之前
                            //计算闲时时间
                            loggerOrder.info("{}", (endtime.getTime() - ctime23.getTime()) / 1000 / 60);
                            leisure = leisure + endtime.getTime() - ctime23.getTime();
                            loggerOrder.info("闲时时间4：" + leisure / 1000 / 60 + "分钟");
                        }
                        break;
                    }
                }
            } else {
                //否则结束时间不在闲时，闲时为0
                loggerOrder.info("没有闲时时间，返回0");
            }

            Long houtstime = leisure / 1000 / 60;
            Integer freetime = houtstime.intValue();
            loggerOrder.info("计算实际闲时分钟：" + freetime);
            if (freetime < 0) {
                loggerOrder.error("错误计算闲时忙时");
                return 0;
            }
            return freetime;
        } catch (Exception p) {
            p.printStackTrace();
        }
        return 0;
    }

    /**
     * 查询使用人数
     * @param orderStatu
     * @param sno
     * @param time
     * @return
     */
    public Integer countPeople(Integer orderStatu, String sno, String time){

        return orderBaseDao.countPeople(orderStatu,sno,time);

    }

    @Override
    public void FinshOpenChargeDoor(OrderBase orderBase) {
        boliweiCtrlService.FinshOpenChargeDoor(orderBase);
    }

    /**
     * 缓存订单离线支付完成之后的状态
     *
     * @param orderBase
     * @param CtrlStateType
     * @param isNext
     */
    @Override
    public void OfflinePayOrderCacheCtrlState(OrderBase orderBase, String CtrlStateType, boolean isNext) {
        boliweiCtrlService.cacheChargeOrderPayCtrlState(orderBase.getOrderNo(), CtrlStateType, isNext);
    }

}
