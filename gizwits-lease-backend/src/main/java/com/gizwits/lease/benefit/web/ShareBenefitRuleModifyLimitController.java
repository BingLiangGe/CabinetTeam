package com.gizwits.lease.benefit.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.benefit.dto.ShareBenefitRuleModifyLimitDto;
import com.gizwits.lease.benefit.service.ShareBenefitRuleModifyLimitService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <p>
 * 分润规则修改次数限制 前端控制器
 * </p>
 *
 * @author 
 * @since 2017-12-15
 */
@RestController
@RequestMapping("/benefit/shareBenefitRuleModifyLimit")
public class ShareBenefitRuleModifyLimitController extends BaseController {

    @Autowired
    private ShareBenefitRuleModifyLimitService shareBenefitRuleModifyLimitService;

    @Autowired
    private SysUserService sysUserService;

    @ApiOperation(value = "设置分润规则修改次数限制")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/setting", method = RequestMethod.POST)
    public ResponseObject setting(@RequestBody @Valid RequestObject<ShareBenefitRuleModifyLimitDto> requestObject) {
        SysUser userOwner = sysUserService.getCurrentUserOwner();
        shareBenefitRuleModifyLimitService.saveRuleModifyLimit(requestObject.getData(), userOwner.getId());
        return success();
    }

    @ApiOperation(value = "查询分润规则修改次数限制详情")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/detail", method = RequestMethod.POST)
    public ResponseObject detail(@RequestBody @Valid RequestObject requestObject) {
        SysUser userOwner = sysUserService.getCurrentUserOwner();
        return success(shareBenefitRuleModifyLimitService.getRuleModifyLimitDetail(userOwner.getId()));
    }

}
