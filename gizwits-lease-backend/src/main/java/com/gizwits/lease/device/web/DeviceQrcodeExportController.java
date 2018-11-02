package com.gizwits.lease.device.web;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Date;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipOutputStream;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceExcelTemplate;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceExport;
import com.gizwits.lease.device.service.DeviceQrcodeService;
import com.gizwits.lease.device.vo.DeviceQrcodeExportDto;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.utils.ImportExcelUtils;
import com.gizwits.lease.utils.ZipUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controller - 导出设备二维码
 *
 * @author lilh
 * @date 2017/8/30 13:59
 */
@Api(description = "导出设备二维码")
@RestController
@RequestMapping("/device/qrcode")
public class DeviceQrcodeExportController extends BaseController {


    @Autowired
    private DeviceQrcodeService deviceQrcodeService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "导出二维码", consumes = "application/json")
    @PostMapping(value = "/export")
    @DefaultVersion(display = {})
    public void export(@RequestBody @Valid RequestObject<DeviceQrcodeExportDto> requestObject, HttpServletResponse response) throws IOException {
        //1.生成二维码图片：增加设备，生成二维码
        // 一边生成一边压缩发送，否则会超时
        String  zipFileName = DateFormatUtils.format(new Date(), "yyyyMMddHHmmss")+ ".zip";
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(zipFileName, "utf-8"));
        try (ZipOutputStream out = new ZipOutputStream(response.getOutputStream())) {
            deviceQrcodeService.resolveDevices(requestObject.getData(), fileName -> {
                try {
                    ZipUtils.doCompress(fileName, out);
                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                }
                return true;
            });
        }
        //2.生成模板文件
        deviceQrcodeService.initTemplateExcel();
        // //压缩
        // Set<String> files = resolveFiles(devices);
        // ZipUtils.doCompress(files, response);
    }

    @Version(uri = "/export",version = "1.1",display = {})
    public void export2(@RequestBody @Valid RequestObject<DeviceQrcodeExportDto> requestObject, HttpServletResponse response) throws IOException {
        //2.生成模板文件
        deviceQrcodeService.gdmsInitTemplateExcel();
        //压缩
        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        String name = commonSystemConfig.getDeviceExportTemplateFile();
        /*Set<String> files = new HashSet<>();
        files.add(commonSystemConfig.getQrcodePath()+name);
        ZipUtils.doCompress(files, response);*/
        Path path = Paths.get(commonSystemConfig.getQrcodePath()+name);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(name, "utf-8"));
        Files.copy(path,response.getOutputStream());
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "导入设备")
    @PostMapping("/upload")
    @DefaultVersion(display = {})
    public ResponseObject<Boolean> upload(@RequestParam("file") MultipartFile file,
                                          @RequestParam(value = "productId",required = false) Integer productId) throws Exception {
        List<List<Object>> originData = ImportExcelUtils.parse(file.getInputStream(), file.getOriginalFilename());
        return success(deviceQrcodeService.importExcel(convert(originData)));
    }

    @Version(uri = "/upload",version = "1.1",display = {})
    public ResponseObject<Boolean> upload2(@RequestParam("file") MultipartFile file,
                                          @RequestParam(value = "productId",required = true) Integer productId) throws Exception {
        List<List<Object>> originData = ImportExcelUtils.parse(file.getInputStream(), file.getOriginalFilename());
        return success(deviceQrcodeService.importDeviceExcel(convert2(originData),productId));
    }

    private List<DeviceExport> convert2(List<List<Object>> originData) {
        if (CollectionUtils.isEmpty(originData)) {
            LeaseException.throwSystemException(LeaseExceEnums.EXCEL_NO_DATA);
        }
        return originData.stream().filter(this::isValid2).map(list -> new DeviceExport(String.valueOf(list.get(0)))).collect(Collectors.toList());
    }

    private boolean isValid2(List<Object> list) {
        return CollectionUtils.isNotEmpty(list) && list.size() == 1 && Objects.nonNull(list.get(0));
    }

    private List<DeviceExcelTemplate> convert(List<List<Object>> originData) {
        if (CollectionUtils.isEmpty(originData)) {
            LeaseException.throwSystemException(LeaseExceEnums.EXCEL_NO_DATA);
        }
        return originData.stream().filter(this::isValid).map(list -> new DeviceExcelTemplate(String.valueOf(list.get(0)), String.valueOf(list.get(1)))).collect(Collectors.toList());
    }

    private boolean isValid(List<Object> list) {
        return CollectionUtils.isNotEmpty(list) && list.size() == 2 && Objects.nonNull(list.get(0)) && Objects.nonNull(list.get(1));
    }

    private Set<String> resolveFiles(List<Device> devices) {
        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        Set<String> files = devices.stream().map(item -> commonSystemConfig.getQrcodePath() + "/" + item.getSno() + ".jpg").collect(Collectors.toSet());
        files.add(commonSystemConfig.getQrcodePath() + commonSystemConfig.getDefaultDeviceExcelTemplateFile());
        return files;
    }
}
