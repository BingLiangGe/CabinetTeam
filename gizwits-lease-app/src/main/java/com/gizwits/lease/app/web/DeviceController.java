package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.UserBindDeviceService;
import com.gizwits.lease.device.vo.BatchDevicePageDto;
import com.gizwits.lease.device.vo.BatchDeviceWebSocketVo;
import com.gizwits.lease.device.vo.DevicePageDto;
import com.gizwits.lease.device.vo.DeviceWebSocketVo;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.product.dto.AppProductDataPointDto;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import com.gizwits.lease.product.entity.ProductDataPoint;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.service.ProductDataPointService;
import com.gizwits.lease.product.service.ProductServiceModeService;
import com.sun.tools.javac.resources.version;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;

/**
 * Created by GaGi on 2017/8/4.
 */
@EnableSwagger2
@Api(description = "提供设备控制接口")
@RestController
@RequestMapping("/app/device")
public class DeviceController extends BaseController {
    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    private ProductServiceModeService productServiceModeService;

    @Autowired
    private ProductDataPointService productDataPointService;

    @Autowired
    private UserBindDeviceService userBindDeviceService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "发送控制指令", consumes = "application/json")
    @PostMapping("/fire")
    public ResponseObject<Boolean> fire(@RequestBody @Valid RequestObject<DeviceForFireDto> requestObject) {
        DeviceForFireDto dto = requestObject.getData();
        if (ParamUtil.isNullOrEmptyOrZero(requestObject.getData().getAttrs())) {
            return success(deviceService.remoteDeviceControl(dto.getSno(), dto.getName(), dto.getValue()));
        } else {
            return success(deviceService.remoteDeviceControl(dto.getSno(), dto.getAttrs()));
        }
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取控制指令", consumes = "application/json")
    @PostMapping("/get/dataPoint")
    public ResponseObject<Boolean> getDataPoint(@RequestBody @Valid RequestObject<AppProductDataPointDto> requestObject) {
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "刷新页面获取设备详情，userToken,productKey等信息", consumes = "application/json")
    @PostMapping("/intoDevicePage")
    @DefaultVersion()
    public ResponseObject<DeviceWebSocketVo> intoDevicePage(@RequestBody @Valid RequestObject<DevicePageDto> requestObject) {
        DeviceWebSocketVo data = deviceService.getInfoForControlDevice(requestObject.getData());
        return success(data);
    }

    @Version(uri = "/intoDevicePage", version = "1.1")
    public ResponseObject<DeviceWebSocketVo> intoDevicePage2(@RequestBody @Valid RequestObject<DevicePageDto> requestObject) {
        DeviceWebSocketVo data = deviceService.getInfoForControlDevice2(requestObject.getData());
        return success(data);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "刷新页面获取多个设备详情，userToken,productKey等信息", consumes = "application/json")
    @PostMapping("/intoBatchDevicePage")
    public @ResponseBody
    ResponseObject<BatchDeviceWebSocketVo> intoBatchDevicePage(@RequestBody @Valid RequestObject<BatchDevicePageDto> requestObject) {
        BatchDeviceWebSocketVo data = deviceService.getInfoForControlBatchDevice(requestObject.getData());
        return success(data);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "详情", consumes = "application/json")
    @PostMapping("/detail")
    @DefaultVersion
    public ResponseObject<DeviceForDetailDto> detail(@RequestBody RequestObject<String> requestObject) {
        return success(deviceService.detailForApp(requestObject.getData()));
    }

    //syh 充电柜详细状态(单元柜可用与否)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "详情", consumes = "application/json")
    @PostMapping("/doorsDetail")
    @DefaultVersion
    public ResponseObject<DoorsAllDetailDto> doorsDetail(@RequestBody RequestObject<String> requestObject) {
        return success(deviceService.doorsDetailForApp(requestObject.getData()));
    }

    @Version(uri = "/detail", version = "boliwei")
    public ResponseObject<DeviceForDetailDto> detailForBoliwei(@RequestBody RequestObject<String> requestObject) {
        DeviceForDetailDto dto = deviceService.detailForApp(requestObject.getData());
        // 博力威所有设备都用一个收费模式
        ProductServiceMode serviceMode = productServiceModeService.getProductServiceModeByProductId(dto.getProductId());
        ProductServiceDetailForDeviceDto serviceDetailDto = deviceService.resolveServiceMode(serviceMode.getId());
        dto.setServiceMode(Collections.singletonList(serviceDetailDto));
        return success(dto);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取产品的数据点", consumes = "application/json")
    @PostMapping("/datapoint")
    public ResponseObject<List<ProductDataPoint>> datapoint(@RequestBody RequestObject<String> requestObject) {
        return success(productDataPointService.getProdcutAllDataPoint(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "绑定设备", consumes = "application/json")
    @PostMapping("/bindDevice")
    public ResponseObject bindDevice(@RequestBody RequestObject<UserBindDeviceDto> requestObject) {
        return success(userBindDeviceService.bindDevice(requestObject.getData()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "解绑设备", consumes = "application/json")
    @PostMapping("/unBinddevice")
    public ResponseObject unBindDevice(@RequestBody RequestObject<String> requestObject) {
        userBindDeviceService.unBindDevice(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "附近设备列表", consumes = "application/json")
    @PostMapping("/position")
    public ResponseObject<List<DeviceDistanceDto>> position(@RequestBody RequestObject<DevicePositionQueryDto> requestObject) {
        return success(deviceService.findByPosition(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "附近电池柜列表", consumes = "application/json")
    @PostMapping("/cabinetPosition")
    public ResponseObject<List<DeviceExtCabinetPositionDto>> cabinetPosition(@RequestBody RequestObject<DevicePositionQueryDto> requestObject) {
        return success(deviceExtCabinetService.findByPosition(requestObject.getData()));
    }

    /* syh 宝保项目 */
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "电柜详情", consumes = "application/json")
    @PostMapping("/cabinet")
    public ResponseObject<DeviceExtCabinetDto> cabinet(@RequestBody RequestObject<String> requestObject) {
        String version = requestObject.getVersion().toLowerCase();
        if (version.equals("baobao")) {
            return success(deviceExtCabinetService.getForCharge(requestObject.getData()));
        } else {
            return success(deviceExtCabinetService.getForApp(requestObject.getData()));
        }
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取设备最新状态", notes = "获取设备最新状态", consumes = "application/json")
    @PostMapping("/status")
    public ResponseObject status(@RequestBody @Valid RequestObject<String> requestObject) {

        String version = requestObject.getVersion().toLowerCase();
        if (version.equals("baobao")) {
            return success(deviceService.getCurrentStatusChargeBySno(requestObject.getData()));
        } else {
            return success(deviceService.getCurrentStatusBySno(requestObject.getData()));
        }

    }

   /* @ApiOperation(value = "查询用户已绑定的设备列表")
    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @PostMapping(value = "/device/list")
    public ResponseObject<Page<UserDeviceDto>> getUserDeviceList(@RequestBody @Valid RequestObject<Pageable<UserDeviceQueryDto>> requestObject){
        User user = userService.getCurrentUser();
        Pageable<UserDeviceQueryDto> pageable = requestObject.getData();
        if (ParamUtil.isNullOrEmptyOrZero(pageable.getQuery())){
            UserDeviceQueryDto deviceQueryDto = new UserDeviceQueryDto();
            deviceQueryDto.setUserId(user.getId());
            pageable.setQuery(deviceQueryDto);
        }
        return success(userBindDeviceService.getUserDeviceList(requestObject.getData()));
    }*/
}
