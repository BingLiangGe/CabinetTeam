package com.gizwits.lease.device.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUpdateDto;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceImportService;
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
 * @date 2018-04-18
 */
@RestController
@EnableSwagger2
@Api(description = "电池")
@RequestMapping("/device/battery")
public class DeviceExtBatteryController extends BaseController {

    @Autowired
    private DeviceImportService deviceImportService;

    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "下载导入模板", notes = "下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        ImportUtil.downloadTemplate(response, "device_battery", "电池导入模板");
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "设备导入", notes = "设备导入，只能导入一个文件，表单名为file，导入前请先下载导入模板")
    @PostMapping("/upload")
    public ResponseObject upload(@RequestParam("file") MultipartFile file) throws IOException, InvalidFormatException {
        return success(deviceImportService.importBattery(file.getInputStream()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "充电站列表", notes = "充电站列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject list(@RequestBody @Valid RequestObject<Pageable<DeviceExtBatteryQueryDto>> requestObject) {
        return success(deviceExtBatteryService.list(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "详情", consumes = "application/json")
    @PostMapping("/detail")
    public ResponseObject<DeviceExtBatteryDto> detail(@RequestBody RequestObject<String> requestObject) {
        return success(deviceExtBatteryService.detail(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更新", consumes = "application/json")
    @PostMapping("/update")
    public ResponseObject update(@RequestBody @Valid RequestObject<DeviceExtBatteryUpdateDto> requestObject) {
        return success(deviceExtBatteryService.update(requestObject.getData()));
    }

}
