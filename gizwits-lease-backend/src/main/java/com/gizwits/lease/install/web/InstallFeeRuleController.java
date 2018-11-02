package com.gizwits.lease.install.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.install.dto.InstallFeeRuleAddDto;
import com.gizwits.lease.install.dto.InstallFeeRuleEditDto;
import com.gizwits.lease.install.dto.InstallFeeRuleLinkDto;
import com.gizwits.lease.install.dto.InstallFeeRuleQueryDto;
import com.gizwits.lease.install.service.InstallFeeRuleService;
import com.gizwits.lease.maintainer.dto.MaintainerAddDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 初装费规则 前端控制器
 * </p>
 *
 * @author Joke
 * @since 2018-04-16
 */
@RestController
@EnableSwagger2
@Api(description = "初装费规则")
@RequestMapping("/install/installFeeRule")
public class InstallFeeRuleController extends BaseController{

	@Autowired
	private InstallFeeRuleService installFeeRuleService;
	@Autowired
	private SysUserService sysUserService;

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "添加", notes = "添加", consumes = "application/son")
	@RequestMapping(value = "/add", method = RequestMethod.POST)
	public ResponseObject add(@RequestBody @Valid RequestObject<InstallFeeRuleAddDto> requestObject) {
		SysUser currentUserOwner = sysUserService.getCurrentUserOwner();
		requestObject.getData().setSysUser(currentUserOwner);
		installFeeRuleService.add(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "删除", notes = "删除", consumes = "application/son")
	@RequestMapping(value = "/delete", method = RequestMethod.POST)
	public ResponseObject delete(@RequestBody @Valid RequestObject<List<Integer>> requestObject) {
		return success(installFeeRuleService.delete(requestObject.getData()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "编辑", notes = "编辑", consumes = "application/son")
	@RequestMapping(value = "/edit", method = RequestMethod.POST)
	public ResponseObject edit(@RequestBody @Valid RequestObject<InstallFeeRuleEditDto> requestObject) {
		installFeeRuleService.edit(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "详情", notes = "详情", consumes = "application/son")
	@RequestMapping(value = "/detail", method = RequestMethod.POST)
	public ResponseObject detail(@RequestBody @Valid RequestObject<Integer> requestObject) {
		return success(installFeeRuleService.detail(requestObject.getData()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "规则内代理商列表", notes = "规则内代理商列表", consumes = "application/son")
	@RequestMapping(value = "/agentList", method = RequestMethod.POST)
	public ResponseObject agentList(@RequestBody @Valid RequestObject<Pageable<Integer>> requestObject) {
		return success(installFeeRuleService.agentList(requestObject.getData()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "规则内运营商列表", notes = "规则内运营商列表", consumes = "application/son")
	@RequestMapping(value = "/operatorList", method = RequestMethod.POST)
	public ResponseObject operatorList(@RequestBody @Valid RequestObject<Pageable<Integer>> requestObject) {
		return success(installFeeRuleService.operatorList(requestObject.getData()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "列表", notes = "列表", consumes = "application/son")
	@RequestMapping(value = "/list", method = RequestMethod.POST)
	public ResponseObject list(@RequestBody @Valid RequestObject<Pageable<InstallFeeRuleQueryDto>> requestObject) {
		SysUser currentUserOwner = sysUserService.getCurrentUserOwner();
		List<Integer> sysUserIds = sysUserService.resolveSysUserAllSubIds(currentUserOwner);
		if(requestObject.getData().getQuery() == null)requestObject.getData().setQuery(new InstallFeeRuleQueryDto());
		requestObject.getData().getQuery().setSysUserIds(sysUserIds);
		return success(installFeeRuleService.list(requestObject.getData()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "关联", notes = "关联", consumes = "application/son")
	@RequestMapping(value = "/link", method = RequestMethod.POST)
	public ResponseObject link(@RequestBody @Valid RequestObject<InstallFeeRuleLinkDto> requestObject) {
		SysUser currentUserOwner = sysUserService.getCurrentUserOwner();
		requestObject.getData().setSysUser(currentUserOwner);
		installFeeRuleService.link(requestObject.getData());
		return success();
	}
}
