package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.packages.service.TimePackageService;
import com.gizwits.lease.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * <p>
 * 包时套餐 前端控制器
 * </p>
 *
 * @author Joke
 * @since 2018-05-14
 */
@EnableSwagger2
@Api("包时套餐")
@RestController
@RequestMapping("/app/packages")
public class TimePackageController extends BaseController {

	@Autowired
	private TimePackageService timePackageService;
	@Autowired
	private TimePackageOrderService timePackageOrderService;
	@Autowired
	private UserService userService;

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "套餐列表", notes = "套餐列表", consumes = "application/json")
	@PostMapping(value = "/list")
	public ResponseObject list() {
		return success(timePackageService.list());
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "下单", notes = "下单", consumes = "application/json")
	@PostMapping(value = "/order/add")
	public ResponseObject add(@RequestBody @Valid RequestObject<Integer> requestObject) {
		return success(timePackageOrderService.add(requestObject.getData()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "获取有效订单", notes = "获取有效订单", consumes = "application/json")
	@PostMapping(value = "/order/valid")
	public ResponseObject valid() {
		return success(timePackageOrderService.getValidOrder(userService.getCurrentUser().getId()));
	}
}
