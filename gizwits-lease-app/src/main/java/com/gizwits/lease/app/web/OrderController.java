package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.BrowserUtil;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TradeOrderType;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.vo.DeviceCtrlStateVo;
import com.gizwits.lease.device.vo.DeviceOpenDoorVo;
import com.gizwits.lease.device.vo.DeviceUsingVo;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.dto.*;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import com.gizwits.lease.order.entity.OrderExtByQuantity;
import com.gizwits.lease.order.entity.dto.EarlyEndDto;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderChargeByTimeService;
import com.gizwits.lease.order.service.OrderExtByQuantityService;
import com.gizwits.lease.order.vo.*;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.ProductServiceModeService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.ChargeCardOrderDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCardOrder;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.UserChargeCardOrderService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.utils.ObjectUtils;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;
import sun.util.calendar.CalendarUtils;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Created by GaGi on 2017/7/31.
 */
@EnableSwagger2
@Api(description = "提供用户订单接口包含创建订单，查看订单，删除订单")
@RestController
@RequestMapping("/app/order")
public class OrderController extends BaseController {

    /* syh 宝保项目 */
    private static final Logger logger = LoggerFactory.getLogger("ORDER_LOGGER");

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private UserChargeCardOrderService userChargeCardOrderService;

    //syh 自动载入充电柜下单服务
    @Autowired
    private OrderChargeByTimeService orderChargeByTimeService;

    @Autowired
    private DeviceChargeService deviceChargeService;  //syh

    //syh 0812
    @Autowired
    private ProductServiceModeService productServiceModeService;

    @Autowired
    private OrderExtByQuantityService orderExtByQuantityService;

    //syh 0812
    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private UserService userService;

    //syh
    @Autowired
    private UserWxExtService userWxExtService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private DeviceService deviceService;

    @ApiOperation(value = "用户端创建消费订单", notes = "此接口主要用户端下单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/consume/order", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<AppOrderVo> consumeOrder(@RequestBody @Valid RequestObject<PayOrderDto> requestObject, HttpServletRequest request) {
        AppOrderVo order = orderBaseService.createOrder(requestObject.getData(), BrowserUtil.getUserBrowserType(request));
        logger.info("执行到这里1");
        return success(order);
    }

    /**
     * @return
     * @Author fuzball
     * @Description 充电柜下发查询指令
     * @Date 2018/11/17 13:33
     * @Param
     **/
    @ApiOperation(value = "小程序再次打开仓门", notes = "小程序再次打开仓门", consumes = "application/json")
    @RequestMapping(value = "/orderAgainOpenDoor", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject orderAgainOpenDoor(@RequestBody @Valid RequestObject<String> requestObject) {
        User user = userService.getCurrentUser();
        EntityWrapper wrapper = new EntityWrapper<OrderBase>();
        String orderNo = requestObject.getData();
        wrapper.eq("order_no", orderNo).eq("user_id", user.getId());
        OrderBase orderBase = orderBaseService.selectOne(wrapper);
        if (ObjectUtils.isNullOrEmpty(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_NOT_USING_REPEAT_FOR_APP);
        }
        if (!orderBase.getOrderStatus().equals(OrderStatus.PAYED.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }
        Device device = deviceService.selectById(orderBase.getSno());
        if (device == null) {//设备不存在
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (device.getOnlineStatus().equals(DeviceStatus.OFFLINE.getCode())) {//设备离线
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        if (device.getOnlineStatus().equals(DeviceStatus.FAULT.getCode())) {//设备故障
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INFAULT);
        }
        Boolean isLock = redisService.containChargeOrderStatus(orderBase.getOrderNo());
        if (isLock) {
            LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_REPEAT);
        }

        redisService.cacheChargeOrderLock(orderBase.getOrderNo(), 15L);//设置忙状态10秒锁定

        boliweiCtrlService.FinshOpenChargeDoor(orderBase);

        return success();
    }
    /**
     * @Author fuzball
     * @Description 充电柜下发查询指令
     * @Date 2018/11/17 13:33
     * @Param
     * @return
     **/
    @ApiOperation(value = "充电柜下发查询指令", notes = "用户查询订单详情信息", consumes = "application/json")
    @RequestMapping(value = "/getCtrlstatChargeOrder", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getCtrlStatChargeOrder(@RequestBody @Valid RequestObject<String> requestObject) {
        User user = userService.getCurrentUser();
        EntityWrapper wrapper = new EntityWrapper<OrderBase>();
        String orderNo = requestObject.getData();
        wrapper.eq("order_no", orderNo).eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", user.getId());
        OrderBase orderBase =orderBaseService.selectOne(wrapper);
        if (ObjectUtils.isNullOrEmpty(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_NOT_USING_REPEAT_FOR_APP);
        }
        Device device = deviceService.selectById(orderBase.getSno());
        if (device == null) {//设备不存在
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (device.getOnlineStatus().equals(DeviceStatus.OFFLINE.getCode())) {//设备离线
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        /*if (device.getOnlineStatus().equals(DeviceStatus.FAULT.getCode())) {//设备故障
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INFAULT);
        }*/

        boolean isok = boliweiCtrlService.getChargeDoorInfo(orderBase.getSno(), orderBase);
        if (!isok){
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }
        return success();
    }
    //syh 充电柜下单
    @ApiOperation(value = "用户端创建消费订单", notes = "此接口主要用户端下单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/consume/orderCharge", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<AppOrderVo> consumeOrderCharge(@RequestBody @Valid RequestObject<PayOrderDto> requestObject, HttpServletRequest request) {

        User user = userService.getCurrentUser();
        /**AppOrderVo
         *  1、查询整柜使用状态
         *  2、锁定仓门为占用，锁定柜子状态使用
         *  3、查询订单有无使用中
         *  4、下发指令
         */
        PayOrderDto payOrderDto = requestObject.getData();
        Device device = deviceService.selectById(payOrderDto.getSno());
        if (device == null) {//设备不存在
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (device.getOnlineStatus().equals(DeviceStatus.OFFLINE.getCode())) {//设备离线
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
        }
        if (device.getOnlineStatus().equals(DeviceStatus.FAULT.getCode())) {//设备故障
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INFAULT);
        }
        Boolean isLock = redisService.containChargeCabinetStatus(payOrderDto.getSno());
        if (isLock) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_FREE);
        }

        redisService.cacheChargeCabinetLock(payOrderDto.getSno(), 30L);//设置忙状态30秒锁定
        //查询自己没有使用中的订单
        if (orderBaseService.selectCount(new EntityWrapper<OrderBase>().eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", user.getId())) > 0) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP);
        }
        //查询设备柜子没有相应的订单
        OrderBase orderBaseInIdx = orderBaseService.getUsingOrderByDeviceIdx(device.getMac(), payOrderDto.getIdx());
        if (Objects.nonNull(orderBaseInIdx)) {
            //更新柜门为占用中
            deviceChargeCabinetDoorService.updateDoorCanuseStatus(device.getSno(), orderBaseInIdx.getIdx(), 0);
            LeaseException.throwSystemException(LeaseExceEnums.DOORS_USINGHIS_ERROR);
        }
        AppOrderVo order = orderBaseService.createOrderCharge(payOrderDto, BrowserUtil.getUserBrowserType(request));
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(order.getOrderNo());
        if (orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())) {
            //直接进行下发开仓充电指令charge
            boliweiCtrlService.openChargeDoor(orderBase.getSno(), orderBase);
        }
        return success(order);
    }

    //zsy  取电接口
    @Version(uri = "/consume/order", version = "boliwei")
    public ResponseObject<AppOrderVo> consumeOrderForBoliwei(@RequestBody @Valid RequestObject<PayOrderDto> requestObject, HttpServletRequest request) {
        User user = userService.getCurrentUser();

        if (orderBaseService.selectCount(new EntityWrapper<OrderBase>().eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", user.getId())) > 0) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP);
        }
        AppOrderVo order = orderBaseService.createOrderForBoliwei(requestObject.getData());
        if (order.getPayMoney().doubleValue() == 0) {
            // 自动开门
            OrderBase orderBase = orderBaseService.selectById(order.getOrderNo());
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.PAYING.getCode());
            orderBase.setPayTime(new Date());
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.PAYED.getCode());
        }
        return success(order);
    }

    @ApiOperation(value = "用户端创建钱包充值订单", notes = "此接口主要用户端下充值单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/charge/order", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject chargeOrder(@RequestBody @Valid RequestObject<ChargeOrderDto> requestObject) {
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createRechargeOrder(requestObject.getData());
        return success(userWalletChargeOrder);
    }

    @ApiOperation(value = "用户端创建押金钱包订单", notes = "此接口主要用户端下押金单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/deposit/order", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject depositOrder(@RequestBody @Valid RequestObject requestObject) {
        DepositOrderDto depositOrderDto = new DepositOrderDto();
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.createDepositOrder(depositOrderDto);
        userWalletChargeOrder.setFirstUse(timePackageOrderService.isFirstUse(userService.getCurrentUser()));
        return success(userWalletChargeOrder);
    }

    @ApiOperation(value = "用户端卡订单创建", notes = "此接口主要用户端下卡单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/card/order", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject chargeCardOrder(@RequestBody @Valid RequestObject<ChargeCardOrderDto> requestObject) {
        UserChargeCardOrder userChargeCardOrder = userChargeCardOrderService.createChargeCardOrder(requestObject.getData());
        return success(userChargeCardOrder);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "分页列表", notes = "分页列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<Page<WXOrderListDto>> list(@RequestBody @Valid RequestObject<Pageable<WXOrderQueryDto>> requestObject) {
        return success(orderBaseService.getWXOrderListPage(requestObject.getData()));
    }

    //syh 充值订单记录表
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "充电订单分页列表", notes = "充电订单分页列表", consumes = "application/json")
    @RequestMapping(value = "/listCharge", method = RequestMethod.POST)
    public ResponseObject<Page<WXOrderChargeListDto>> listCharge(@RequestBody @Valid RequestObject<Pageable<WXOrderChargeQueryDto>> requestObject) {
        return success(orderBaseService.getWXOrderChargeListPage(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "查询待支付订单", notes = "待支付", consumes = "application/json")
    @RequestMapping(value = "/paying", method = RequestMethod.POST)
    public ResponseObject<WXOrderListDto> paying(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(orderBaseService.getWxPayingOrder(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "批量删除订单", notes = "删除", consumes = "application/json")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public ResponseObject delete(@RequestBody @Valid RequestObject<List<String>> requestObject) {
        orderBaseService.deleteUserShowOrder(requestObject.getData());
        return success();
    }

    @ApiOperation(value = "用户端查询使用中订单", notes = "查询当前openid使用中的订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/using/order", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<AppOrderVo> getUsingOrder(@RequestBody @Valid RequestObject<AppUsingOrderDto> requestObject) {

        AppOrderVo order = orderBaseService.getForAppOrder(requestObject.getData());
        return success(order);
    }

    @ApiOperation(value = "用户端查询使用中订单列表", notes = "查询当前openid使用中的订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/using/order/list", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<Page<AppOrderVo>> getUsingOrderList(@RequestBody @Valid RequestObject<Pageable<AppOrderListDto>> requestObject) {
        Page<AppOrderVo> order = orderBaseService.getForAppOrderList(requestObject.getData());
        return success(order);
    }

    @ApiOperation(value = "用户端查询使用中设备", notes = "查询当前openid使用中的设备")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/using/device", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<List<DeviceUsingVo>> getUsingDevice(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(orderBaseService.getUsingDeviceList(requestObject.getData()));
    }

    @ApiOperation(value = "用户端查询使用中订单", notes = "查询当前openid使用中的订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/detail", method = RequestMethod.POST)
    public
    @ResponseBody
    ResponseObject<AppOrderDetailVo> getOrderDetail(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(orderBaseService.getOrderDetailForApp(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "App端订单列表", consumes = "application/json")
    @PostMapping("/appOrderList")
    public ResponseObject<PageOrderAppList<OrderListDto>> appList(@RequestBody RequestObject<OrderQueryDto> requestObject) {
        return success(orderBaseService.getOrderAppListDtoPage(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "App端订单详情", notes = "订单详情", consumes = "application/json")
    @RequestMapping(value = "/orderAppDetail", method = RequestMethod.POST)
    public ResponseObject orderAppDetail(@RequestBody @Valid ResponseObject<String> responseObject) {
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(responseObject.getData());
        return success(orderBaseService.orderAppDetail(orderBase));
    }

    @ApiOperation(value = "提前结束订单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "earlyEnd", method = RequestMethod.POST)
    public ResponseObject<AppOrderVo> earlyEnd(@RequestBody @Valid RequestObject<EarlyEndDto> requestObject) {
        EarlyEndDto earlyEndDto = requestObject.getData();
        orderBaseService.earlyEnd(earlyEndDto);
        return success();
    }

    @ApiOperation(value = "博力威还电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "returnBattery", method = RequestMethod.POST)
    public ResponseObject returnBattery(@RequestBody @Valid RequestObject<String> requestObject) {
        boliweiCtrlService.returnBattery(requestObject.getData(), false);
        return success();
    }

    @ApiOperation(value = "博力威换电池")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "changeBattery", method = RequestMethod.POST)
    public ResponseObject changeBattery(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(boliweiCtrlService.returnBattery(requestObject.getData(), true));
    }


    //syh ctrlstate
    @ApiOperation(value = "获取博力威控制流程状态")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "ctrlState", method = RequestMethod.POST)
    public ResponseObject ctrlState(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(boliweiCtrlService.ctrlState(requestObject.getData()));
    }

    //syh 充电柜柜子ctrlstate
    @ApiOperation(value = "获取充电柜控制流程状态")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "ctrlStateCharge", method = RequestMethod.POST)
    public ResponseObject ctrlStateCharge(@RequestBody @Valid RequestObject<String> requestObject) {

        return success(boliweiCtrlService.ctrlStateCharge(requestObject.getData()));
    }

    //syh bug 是否继续租赁(可能没用到)
    @ApiOperation(value = "是否继续租赁")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "keeponFlag", method = RequestMethod.POST)
    ResponseObject<KeepOnFlagVo> keeponFlag(@RequestBody @Valid RequestObject<KeepOnFlagVo> requestObject) {

        KeepOnFlagVo keepOnFlagVo = requestObject.getData();
        logger.info("继续租赁标志:" + requestObject.getData() + ".............");
        OrderChargeByTime orderChargeByTime = orderChargeByTimeService.findOrderChargeInfo(keepOnFlagVo.getOrderNo());
        orderChargeByTime.setFlag(keepOnFlagVo.getFlag());
        orderChargeByTime.updateById();
        return success(requestObject.getData());
    }

    //syh 充电柜，支付之前计算费用
    @ApiOperation(value = "查询充电柜收费标准", notes = "查询充电柜收费标准", consumes = "application/json")
    @RequestMapping(value = "/getFee", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject<FeeVo> getUser(@RequestBody @Valid RequestObject<String> requestObject) {

        FeeVo feeVo = new FeeVo();

        //先判断站点有没有设定费用，如果没有则取默认值
        String sno = requestObject.getData();
        DeviceExtCabinetDto cabinetDto = deviceExtCabinetService.get(sno);

        if (ParamUtil.isNullOrEmptyOrZero(cabinetDto.getPriceCharge()) || ParamUtil.isNullOrEmptyOrZero(cabinetDto.getPriceStorage())) {
            Double priceStorage = SysConfigUtils.get(CommonSystemConfig.class).getPriceStorage();//储物单价
            Double priceCharge = SysConfigUtils.get(CommonSystemConfig.class).getPriceCharge();//充电单价

            feeVo.setFeeStorage(priceStorage);
            feeVo.setFeeCharge(priceCharge);

        } else {
            feeVo.setFeeStorage(cabinetDto.getPriceStorage().doubleValue());
            feeVo.setFeeCharge(cabinetDto.getPriceCharge().doubleValue());
        }


        return success(feeVo);
    }

    //syh 充电柜，支付之前计算费用
    @ApiOperation(value = "支付之前计算费用")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "calFee", method = RequestMethod.POST)
    ResponseObject<AppOrderChargeVo> calFee(@RequestBody @Valid RequestObject<String> requestObject) {
        AppOrderChargeVo appOrderChargeVo = orderBaseService.getAppOrderChargeVo(requestObject.getData());
        return success(appOrderChargeVo);
    }


    @ApiOperation(value = "扫码时判断柜子是否维修中", notes = "扫码时判断柜子是否维修中", consumes = "application/json")
    @RequestMapping(value = "/check", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public @ResponseBody ResponseObject<Boolean> chackDevice(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(orderBaseService.checkDevice(requestObject.getData()));
    }

}
