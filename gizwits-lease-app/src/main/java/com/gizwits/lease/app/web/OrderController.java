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
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TradeOrderType;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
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
import com.gizwits.lease.user.dto.ChargeCardOrderDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCardOrder;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.UserChargeCardOrderService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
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
    private OrderExtByQuantityService orderExtByQuantityService;

    @Autowired
    private DeviceChargeService deviceChargeService;  //syh

    //syh 0812
    @Autowired
    private ProductServiceModeService productServiceModeService;

    //syh 0812
    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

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

    //syh 充电柜下单
    @ApiOperation(value = "用户端创建消费订单", notes = "此接口主要用户端下单")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/consume/orderCharge", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<AppOrderVo> consumeOrderCharge(@RequestBody @Valid RequestObject<PayOrderDto> requestObject, HttpServletRequest request) {

        User user = userService.getCurrentUser();
        if (orderBaseService.selectCount(new EntityWrapper<OrderBase>().eq("order_status", OrderStatus.USING.getCode())
                .eq("user_id", user.getId())) > 0) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP);
        }

        AppOrderVo order = orderBaseService.createOrderCharge(requestObject.getData(), BrowserUtil.getUserBrowserType(request));
        return success(order);
    }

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
    @ApiOperation(value = "获取博力威控制流程状态")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "ctrlStateCharge", method = RequestMethod.POST)
    public ResponseObject ctrlStateCharge(@RequestBody @Valid RequestObject<DeviceCtrlStateVo> requestObject) {

        DeviceCtrlStateVo dto = requestObject.getData();

        return success(boliweiCtrlService.ctrlStateCharge(dto));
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
    @ApiOperation(value = "收费标准", notes = "收费标准", consumes = "application/json")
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

        AppUsingOrderDto appUsingOrderDto = new AppUsingOrderDto();

        appUsingOrderDto.setSno(requestObject.getData());
        AppOrderVo order = orderBaseService.getForAppOrder(appUsingOrderDto);

        logger.info("order:" + order.getOrderNo());

        OrderChargeByTime orderChargeByTime = orderChargeByTimeService.findOrderChargeInfo(order.getOrderNo());
        logger.info(order.getOrderNo());
        if (Objects.isNull(orderChargeByTime)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        //更新order_charge_by_time表
        Date endTime = new Date();

        //设置停止计时时间
        orderChargeByTime.setEndTime(endTime);

        //先判断站点有没有设定费用，如果没有则取默认值
        String sno = requestObject.getData();
        DeviceExtCabinetDto cabinetDto = deviceExtCabinetService.get(sno);

        Double priceStorage = 0.0;
        Double priceCharge = 0.0;

        //设置储物价格和充电价格
        if (ParamUtil.isNullOrEmptyOrZero(cabinetDto.getPriceCharge()) || ParamUtil.isNullOrEmptyOrZero(cabinetDto.getPriceStorage())) {

            priceStorage = SysConfigUtils.get(CommonSystemConfig.class).getPriceStorage();
            priceCharge = SysConfigUtils.get(CommonSystemConfig.class).getPriceCharge();

        } else {
            priceStorage = cabinetDto.getPriceStorage().doubleValue();
            priceCharge = cabinetDto.getPriceCharge().doubleValue();
        }

        orderChargeByTime.setPriceStorage(priceStorage);
        orderChargeByTime.setPriceCharge(priceCharge);

        //设置实际充电时长(小时)
        DeviceChargeCabinetDoor deviceChargeCabinetDoor = deviceChargeCabinetDoorService.getInfoBySnoAndIdx(appUsingOrderDto.getSno(), orderChargeByTime.getIdx());


        //syh bug -- 如果是储物，则不计算充电费用
        //syh bug （如果是储物，则不计算充电时长.理论上工控板会清零，但是实际上不会，会一直计时，所以这里需要做处理) --后面底层软件又处理好了。。。

        if (orderChargeByTime.getTm().equals(0)) {
            orderChargeByTime.setTmCharge(0.0);
            orderChargeByTime.setAmountCharge(0.0);
        } else {
            orderChargeByTime.setTmCharge((double) deviceChargeCabinetDoor.getTm() / 60);
            orderChargeByTime.setAmountCharge(priceCharge * (double) deviceChargeCabinetDoor.getTm() / 60);
        }

        //设置存储时长(小时)
        long interval = (endTime.getTime() - orderChargeByTime.getCtime().getTime()) / 1000;
        orderChargeByTime.setTmStorage((double) interval / 3600);

        orderChargeByTime.setUtime(new Date());
        orderChargeByTime.setAmountStorage(priceStorage * interval / 3600);

        orderChargeByTime.updateById();

        AppOrderChargeVo appOrderChargeVo = new AppOrderChargeVo();
        appOrderChargeVo.setOrderNo(order.getOrderNo());

        appOrderChargeVo.setPriceCharge(new BigDecimal(orderChargeByTime.getPriceCharge()));


        appOrderChargeVo.setTmCharge(orderChargeByTime.getTmCharge());

        appOrderChargeVo.setTmStorage(orderChargeByTime.getTmStorage());


        appOrderChargeVo.setPriceCharge(new BigDecimal(orderChargeByTime.getPriceCharge()));

        appOrderChargeVo.setPriceStorage(new BigDecimal(orderChargeByTime.getPriceStorage()));

        appOrderChargeVo.setAmountCharge(new BigDecimal(orderChargeByTime.getAmountCharge()));

        appOrderChargeVo.setAmountStorage(new BigDecimal(orderChargeByTime.getAmountStorage()));

        appOrderChargeVo.setAmountTotal();

        //更新订单金额
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(order.getOrderNo());
        if (orderBase == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }


        //syh 2018.10.07 处理收费异常问题
        /* ------------------------ start ------------------------------- */
        Double currentOrderAmount = appOrderChargeVo.getAmountTotal().doubleValue();
        Double initOrderAmount = orderBase.getAmount();

        //syh bug (考虑到金额为0 的情况，为0 应该是刚下单又想开门的情况，这里最低支付0.01元)
        Double amount = 0.01;
        BigDecimal initOriginalPrice = new BigDecimal(0.01);
        BigDecimal originalPrice = BigDecimal.valueOf(appOrderChargeVo.getAmountTotal().doubleValue());

        if (currentOrderAmount > 0) {
            amount = currentOrderAmount;
            initOriginalPrice = originalPrice;
        }

        OrderBase orderBaseNew = null;

        if ((currentOrderAmount > initOrderAmount || currentOrderAmount < initOrderAmount) &&
                orderBase.getOrderStatus().equals(OrderStatus.USING.getCode())) {

            //如果金额不相等，则设置旧订单为过期
            orderBase.setOrderStatus(OrderStatus.EXPIRE.getCode());
            orderBaseService.updateById(orderBase);

            //创建新订单
            orderBaseNew = orderBase;
            orderBaseNew.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CONSUME.getCode()));
            orderBaseNew.setOrderStatus(OrderStatus.USING.getCode());

            orderBaseNew.setAmount(amount);
            orderBaseNew.setOriginalPrice(initOriginalPrice);
            orderBaseNew.setUtime(new Date());

            //下面是必须的，支付回调的时候要把第一次下单时候的订单号作为ctrl_number
            orderBaseNew.setRenewOrderNo(orderBase.getRenewOrderNo());
            orderBaseService.insert(orderBaseNew);

            //插入新订单的order_charge_by_time
            OrderChargeByTime orderChargeByTimeNew = orderChargeByTime;
            orderChargeByTimeNew.setOrderNo(orderBaseNew.getOrderNo());
            orderChargeByTimeService.insert(orderChargeByTimeNew);

            //插入新订单的order_ext_by_quantity

            OrderExtByQuantity orderExtByQuantity = new OrderExtByQuantity();
            orderExtByQuantity.setOrderNo(orderBaseNew.getOrderNo());
            orderExtByQuantity.setCtime(new Date());
            //下面3个无意义，只是为了插入而插入
            orderExtByQuantity.setQuantity(0d);
            orderExtByQuantity.setPrice(0.00);
            orderExtByQuantity.setServiceType("按分钟收费");
            orderExtByQuantityService.insert(orderExtByQuantity);


            appOrderChargeVo.setOrderNo(orderBaseNew.getOrderNo());

        }


        if (orderBaseNew == null) {
            orderBase.setAmount(amount);
            orderBase.setOriginalPrice(initOriginalPrice);
            orderBase.setUtime(new Date());
            orderBaseService.updateById(orderBase);
        }




        /* ------------------------ end ------------------------------- */

        return success(appOrderChargeVo);

    }

}
