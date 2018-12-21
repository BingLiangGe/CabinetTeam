package com.gizwits.lease.device.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.dto.DeviceChargeFaultDto;
import com.gizwits.lease.device.service.DeviceChargeService;
import com.gizwits.lease.device.service.DeviceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

}
