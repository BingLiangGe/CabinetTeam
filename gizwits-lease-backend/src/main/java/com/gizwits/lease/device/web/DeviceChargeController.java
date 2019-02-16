package com.gizwits.lease.device.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceCabientUpdateDto;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceChargeFaultDto;
import com.gizwits.lease.device.service.DeviceChargeCabinetDoorService;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;


@RestController
@EnableSwagger2
@Api(description = "deviceCharge接口")
@RequestMapping("/device/deviceCharge")
public class DeviceChargeController extends BaseController {

    @Autowired
    private DeviceChargeService deviceChargeService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceChargeCabinetDoorService deviceChargeCabinetDoorService;

    /**
     * 设置充电柜状态为故障/启用
     *
     * @param requestObject
     * @return
     */
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "设置设备为故障/启用", notes = "设置设备为故障/启用", consumes = "application/json")
    @PostMapping("/update")
    public ResponseObject updateDeviceCharge(@RequestBody @Valid RequestObject<DeviceChargeFaultDto> requestObject) {
        DeviceCharge deviceCharge = new DeviceCharge();
        Device device = new Device();
        if (requestObject.getData().getSno() != null) {
            deviceCharge.setSno(requestObject.getData().getSno());
            device.setSno(requestObject.getData().getSno());
            if (DeviceStatus.FAULT.getCode().equals(requestObject.getData().getState())) {
                deviceCharge.setWorkStatus(DeviceStatus.FAULT.getCode());
//                deviceCharge.setOnlineStatus(DeviceStatus.OFFLINE.getCode());
                device.setWorkStatus(DeviceStatus.FAULT.getCode());
                //device.setOnlineStatus(DeviceStatus.OFFLINE.getCode());
            } else {
                deviceCharge.setWorkStatus(DeviceStatus.FREE.getCode());
//                deviceCharge.setOnlineStatus(DeviceStatus.ONLINE.getCode());
                device.setWorkStatus(DeviceStatus.FREE.getCode());
//                device.setOnlineStatus(DeviceStatus.ONLINE.getCode());
            }
            deviceChargeService.updateById(deviceCharge);
            //同时修改device表
            deviceService.updateById(device);
        }
        return success();
    }

    /**
     * 设置仓门是否可用
     *
     * @return
     */
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "设置仓门状态为禁用启用", notes = "设置仓门状态为禁用/启用", consumes = "application/json")
    @PostMapping("/updateDoor")
    public ResponseObject updateDoor(@RequestBody @Valid RequestObject<DeviceCabientUpdateDto> requestObject) {
        DeviceCabientUpdateDto data = requestObject.getData();
        return success(deviceChargeCabinetDoorService.updateDoor(data.getSno(), data.getCanUse(), data.getIdx()));
    }

    /**
     * 查询仓门分页
     *
     * @return
     */
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "仓门分页", notes = "仓门分页", consumes = "application/json")
    @PostMapping("/doorPage")
    public ResponseObject doorPage(@RequestBody @Valid RequestObject<Pageable<DeviceCabinetDoorQueryDto>> requestObject) {
        return success(deviceChargeCabinetDoorService.doorPage(requestObject.getData()));
    }


}
