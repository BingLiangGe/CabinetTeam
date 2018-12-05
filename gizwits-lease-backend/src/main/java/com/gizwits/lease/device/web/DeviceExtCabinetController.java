package com.gizwits.lease.device.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceImportService;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.xls.ImportUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;

/**
 * @author yuqing
 * @date 2018-04-17
 */
@RestController
@EnableSwagger2
@Api(description = "电池柜")
@RequestMapping("/device/cabinet")
public class DeviceExtCabinetController extends BaseController {

    @Autowired
    private DeviceImportService deviceImportService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "下载导入模板", notes = "下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        ImportUtil.downloadTemplate(response, "device_cabinet", "充电站导入模板");
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "设备导入", notes = "设备导入，只能导入一个文件，表单名为file，导入前请先下载导入模板")
    @PostMapping("/upload")
    public ResponseObject upload(@RequestParam("file") MultipartFile file) throws IOException, InvalidFormatException {
        return success(deviceImportService.importCabinet(file.getInputStream()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "充电站列表", notes = "充电站列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject list(@RequestBody @Valid RequestObject<Pageable<DeviceExtCabinetQueryDto>> requestObject) {
        return success(deviceExtCabinetService.list(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "详情", consumes = "application/json")
    @PostMapping("/detail")
    public ResponseObject<DeviceExtCabinetDto> detail(@RequestBody RequestObject<String> requestObject) {
        return success(deviceExtCabinetService.get(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更新", consumes = "application/json")
    @PostMapping("/update")
    public ResponseObject update(@RequestBody @Valid RequestObject<DeviceExtCabinetUpdateDto> requestObject) {
        return success(deviceExtCabinetService.update(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜门列表", consumes = "application/json")
    @PostMapping("/doors")
    public ResponseObject listDoors(@RequestBody @Valid RequestObject<Pageable<DeviceExtCabinetDoorQueryDto>> requestObject) {
        return success(deviceExtCabinetDoorService.list(requestObject.getData()));
    }

    /**
     * 故障仓设置
     *
     * @param requestObject
     * @return
     */
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "设置柜子仓门的启用和禁止状态", notes = "设置柜子仓门的启用和禁止状态", consumes = "application/json")
    @PostMapping("/setCabinetDoorEnableStatus")
    public ResponseObject setCabinetDoorEnableStatus(@RequestBody RequestObject<DeviceExtCabinetDoorDto> requestObject) {
        boolean flag = deviceExtCabinetDoorService.setCabinetDoorEnableStatus(requestObject.getData());
        return success(flag);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "故障仓门列表", notes = "故障仓门列表", consumes = "application/json")
    @PostMapping("/cabinetDoorFaultList")
    public ResponseObject cabinetDoorFaultList(@RequestBody @Valid RequestObject<Pageable<DeviceExtCabinetDoorQueryDto>> requestObject) {

        return success(deviceExtCabinetDoorService.cabinetDoorFaultList(requestObject.getData()));
    }



}
