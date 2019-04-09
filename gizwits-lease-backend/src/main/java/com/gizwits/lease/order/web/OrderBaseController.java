package com.gizwits.lease.order.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.boliwei.BoliweiCtrlACParam;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.constant.OrderDataFlowRoute;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.order.dto.OrderDetailDto;
import com.gizwits.lease.order.dto.OrderListDto;
import com.gizwits.lease.order.dto.OrderQueryDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderChargeByTime;
import com.gizwits.lease.order.entity.dto.EarlyEndDto;
import com.gizwits.lease.order.service.OrderBaseCommandLogService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderChargeByTimeService;
import com.gizwits.lease.order.service.OrderDataFlowService;
import com.gizwits.lease.order.vo.AppOrderVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * <p>
 * 订单表 前端控制器
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
@RestController
@EnableSwagger2
@Api(description = "订单接口")
@RequestMapping("/order/orderBase")
public class OrderBaseController extends BaseController {
    protected Logger logger = LoggerFactory.getLogger("ORDER_LOGGER");
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private OrderDataFlowService orderDataFlowService;

    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

    @Autowired
    OrderChargeByTimeService orderChargeByTimeService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private DeviceChargeService deviceChargeService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private OrderBaseCommandLogService orderBaseCommandLogService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "分页列表", notes = "分页列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    //@DefaultVersion(display = {"orderBaseListDto.orderNo", "orderBaseListDto.userName", "orderBaseListDto.mobile", "leaseLocation", "orderBaseListDto.deviceLaunchArea", "orderBaseListDto.deviceMac", "orderBaseListDto.pay", "orderBaseListDto.payTime", "payTypeDesc", "orderBaseListDto.serviceMode", "orderBaseListDto.idx", "orderStatus"})
    public ResponseObject<Page<OrderListDto>> list(@RequestBody @Valid RequestObject<OrderQueryDto> requestObject) {
        OrderQueryDto orderQueryDto = requestObject.getData();
        orderQueryDto.setSysUserIds(sysUserService.resolveSysUserAllSubIds(sysUserService.getCurrentUserOwner()));
        Page<OrderListDto> page = orderBaseService.getOrderListDtoPage(orderQueryDto);
        return success(page);
    }

    @Version(uri = "/list", version = "boliwei", display = {"orderBaseListDto.orderNo", "orderBaseListDto.userName", "orderBaseListDto.mobile", "leaseLocation", "orderBaseListDto.deviceLaunchArea", "orderBaseListDto.deviceMac", "orderBaseListDto.pay", "orderBaseListDto.payTime", "payTypeDesc", "orderBaseListDto.serviceMode", "orderBaseListDto.idx", "orderStatus"})
    public ResponseObject<Page<OrderListDto>> list2(@RequestBody @Valid RequestObject<OrderQueryDto> requestObject) {
        OrderQueryDto orderQueryDto = requestObject.getData();
        orderQueryDto.setSysUserIds(sysUserService.resolveSysUserAllSubIds(sysUserService.getCurrentUserOwner()));
        Page<OrderListDto> page = orderBaseService.getOrderListDtoPageForBattery(orderQueryDto);
        return success(page);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "运营商下的订单列表", consumes = "application/json")
    @PostMapping("/listByOperator")
    public ResponseObject<Page<OrderListDto>> listByOperator(@RequestBody RequestObject<OrderQueryDto> requestObject) {
        return success(orderBaseService.getOrderListDtoPage(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "订单详情", notes = "订单详情", consumes = "application/json")
    @RequestMapping(value = "/orderDetail", method = RequestMethod.POST)
    @DefaultVersion(display = {"payTime", "orderNo", "mobile", "userName", "pay", "idx", "payType", "orderStatus", "payTime", "deviceMac", "deviceLaunchArea\", \"deviceUseTime", "serviceMode", "servicetype"})
        public ResponseObject<OrderDetailDto> orderDetail(@RequestBody @Valid ResponseObject<String> responseObject) {
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(responseObject.getData());
        return success(orderBaseService.orderDetail(orderBase));
    }

    @Version(uri = "/orderDetail", version = "boliwei", display = {"rentalTime", "reTurnTime", "returnPlace", "payTime", "orderNo", "deviceName", "mobile", "userName", "leaseLocation", "barCode", "pay", "idx", "payType", "orderStatus"})
    public ResponseObject<OrderDetailDto> orderDetail2(@RequestBody @Valid ResponseObject<String> responseObject) {
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(responseObject.getData());
        return success(orderBaseService.orderDetail(orderBase));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "App端订单详情", notes = "订单详情", consumes = "application/json")
    @RequestMapping(value = "/orderAppDetail", method = RequestMethod.POST)
    public ResponseObject orderAppDetail(@RequestBody @Valid ResponseObject<String> responseObject) {
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(responseObject.getData());
        return success(orderBaseService.orderAppDetail(orderBase));
    }

    @ApiOperation(value = "提前结束订单", notes = "提前结束订单", consumes = "application/json")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "earlyEnd", method = RequestMethod.POST)
    public ResponseObject<AppOrderVo> earlyEnd(@RequestBody @Valid RequestObject<EarlyEndDto> requestObject) {
        EarlyEndDto earlyEndDto = requestObject.getData();
        earlyEndDto.setOpenid(null);
        orderBaseService.earlyEnd(earlyEndDto);
        return success();
    }

    @ApiOperation(value = "将订单变为已完成并下发结束指令", notes = "将订单变为已完成并下发结束指令", consumes = "application/json")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "finish", method = RequestMethod.POST)
    public ResponseObject finish(@RequestBody @Valid RequestObject<String> requestObject) {
        OrderBase orderBase = orderBaseService.selectById(requestObject.getData());
        if (!orderBase.getOrderStatus().equals(OrderStatus.ABNORMAL.getCode())
                && !orderBase.getOrderStatus().equals(OrderStatus.USING.getCode()) && !orderBase.getOrderStatus().equals(OrderStatus.PAYED.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        //orderBaseService.updateOrderChargeByTime(orderBase);

        SysUser currentUser = sysUserService.getCurrentUser();
        orderDataFlowService.saveFinishData(orderBase, "管理员手动结束 " + currentUser.getUsername());
        orderBaseCommandLogService.savaCommandLog(orderBase.getOrderNo(), 1, orderBase.getMac(), orderBase.getIdx(),
                OrderAbnormalReason.BAOBAO_ORDER_SYSTEM_USER_CLOSS_SUCCESS.getCode().toString(),
                OrderAbnormalReason.BAOBAO_ORDER_SYSTEM_USER_CLOSS_SUCCESS.getDescription() + currentUser.getUsername(), null);

        //syh 修改结束订单逻辑步骤： a.打开柜子门 b. 结束订单 c.设置柜子状态为可用

        //开门(先判断设备是否繁忙)
        DeviceCharge deviceCharge = deviceChargeService.getDeviceChargeInfoBySno(orderBase.getSno());
        if (DeviceStatus.USING.getCode().equals(deviceCharge.getWorkStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
        }

        //开门操作
        Device device = deviceService.selectById(orderBase.getSno());
        BoliweiCtrlACParam param = null;
        param = new BoliweiCtrlACParam(BoliweiCtrlACParam.CTRL_TYPE_FINISH);
        param.setIdx(orderBase.getIdx());
        param.setBtype(orderBase.getBtype());
        param.setTm(orderBase.getTm());

        if (DeviceStatus.USING.getCode().equals(device.getWorkStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
        }
        orderBase.updateById();
        try {
            boliweiCtrlService.FinshOpenChargeDoor(orderBase);

        } catch (SystemException e) {
            logger.error("【宝保】订单" + orderBase.getOrderNo() + "手动结束订单,失败！！！", e);
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CONTROL_FAIL);
        }

        //结束订单 这里先不用updateOrderChargeStatusAndHandle,因为没有定义从using到finish的操作
        //orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.FINISH.getCode());

        //改变柜子状态为可使用
        deviceChargeCabinetDoorService.updateDoorCanuseStatus(orderBase.getSno(), orderBase.getIdx(), 1);


        return success();
    }

    @ApiOperation(value = "将订单变为已完成不下发指令", notes = "将订单变为已完成", consumes = "application/json")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "finishOrder", method = RequestMethod.POST)
    public ResponseObject finishOrder(@RequestBody @Valid RequestObject<String> requestObject) {
        OrderBase orderBase = orderBaseService.selectById(requestObject.getData());
        if (!orderBase.getOrderStatus().equals(OrderStatus.ABNORMAL.getCode())
                && !orderBase.getOrderStatus().equals(OrderStatus.USING.getCode()) && !orderBase.getOrderStatus().equals(OrderStatus.PAYED.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        SysUser currentUser = sysUserService.getCurrentUser();
        orderDataFlowService.saveFinishData(orderBase, "管理员手动结束 " + currentUser.getUsername());
        String command = orderBase.getCommand();
        String remark = orderBase.getRemark();
        if (remark == null) {
            remark = "管理员" + currentUser.getUsername() + "手动结束";
        } else {
            remark = remark + " | " + "管理员" + currentUser.getUsername() + "手动结束";
        }
        orderBaseCommandLogService.savaCommandLog(orderBase.getOrderNo(), 1, orderBase.getMac(), orderBase.getIdx(),
                OrderAbnormalReason.BAOBAO_ORDER_SYSTEM_USER_CLOSS_SUCCESS.getCode().toString(),
                OrderAbnormalReason.BAOBAO_ORDER_SYSTEM_USER_CLOSS_SUCCESS.getDescription() + currentUser.getUsername(), null);

        orderBase.setRemark(remark);
        //syh 修改结束订单逻辑步骤： a.打开柜子门 b. 结束订单 c.设置柜子状态为可用
        orderBase.setOrderStatus(OrderStatus.FINISHBYSYSUSER.getCode());
        orderBase.updateById();

        //改变柜子状态为可使用
        deviceChargeCabinetDoorService.updateDoorCanuseStatus(orderBase.getSno(), orderBase.getIdx(), 1);


        return success();
    }

}
