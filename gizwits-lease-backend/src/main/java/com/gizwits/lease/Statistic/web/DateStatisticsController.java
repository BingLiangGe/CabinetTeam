package com.gizwits.lease.Statistic.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.statistical.dto.DataStatisticQueryDto;
import com.gizwits.lease.statistical.entity.CountPeopleEnergy;
import com.gizwits.lease.statistical.service.CountPeopleEnergyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 *
 * 数据统计
 *
 */
@EnableSwagger2
@Api(description = "提供各种数据统计")
@RestController
@RequestMapping("/data")
public class DateStatisticsController extends BaseController {


    @Autowired
    private CountPeopleEnergyService dateStatisticsService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "分页列表", notes = "分页列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<Page<CountPeopleEnergy>> list(@RequestBody @Valid RequestObject<DataStatisticQueryDto> requestObject) {
        DataStatisticQueryDto orderQueryDto = requestObject.getData();
        Page<CountPeopleEnergy> page = dateStatisticsService.getDataListDtoPage(orderQueryDto);
        return success(page);
    }


}
