package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.order.service.OrderAbnormalReasonService;
import com.gizwits.lease.report.dto.DoorHttpReportDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 设备上报接口
 *
 * @author zsy
 */
@Api(description = "设备HTTP上报")
@RestController
@RequestMapping(value = "/app/resport")
public class DeviceRsportController extends BaseController {

    @Autowired
    private OrderAbnormalReasonService orderAbnormalReasonService;


    /**
     * http上报开门失败接口
     *
     * @author zsy
     */
//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/failureOpenDoor", method = {RequestMethod.POST})
    @ApiOperation(value = " http上报开门失败接口", httpMethod = "POST", notes = " http上报开门失败接口")
    public ResponseObject failureOpenDoor(@RequestBody @Valid RequestObject<DoorHttpReportDto> requestObject) {

        DoorHttpReportDto dto = requestObject.getData();
        orderAbnormalReasonService.failureOpenDoor(dto);

        return success();
    }

}
