package com.gizwits.lease.work.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.app.utils.BrowserUtil;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.model.DeleteDto;
import com.gizwits.lease.device.entity.dto.DeviceMaintainerDto;
import com.gizwits.lease.work.dto.*;
import com.gizwits.lease.work.entity.WorkOrder;
import com.gizwits.lease.work.service.WorkOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * <p>
 * 工单 前端控制器
 * </p>
 *
 * @author Joke
 * @since 2017-10-19
 */
@RestController
@EnableSwagger2
@Api(description = "工单")
@RequestMapping("/workOrder")
public class WorkOrderController extends BaseController {

	@Autowired
	private WorkOrderService workOrderService;

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "上门时间", notes = "上门时间", consumes = "application/json")
	@RequestMapping(value = "/workTime", method = RequestMethod.POST)
	public ResponseObject workTime(@RequestBody @Valid RequestObject<String> requestObject) {
		List<WorkDateDto> workDateDtoList = workOrderService.getWorkDate(requestObject.getData());
		return success(workDateDtoList);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "检查多个mac是否属于同一投放点，并返回运营信息", notes = "检查多个mac是否属于同一投放点，并返回运营信息", consumes = "application/json")
	@RequestMapping(value = "/checkMac", method = RequestMethod.POST)
	public ResponseObject checkMac(@RequestBody @Valid RequestObject<String> requestObject) {
		WorkOrderOperationInfo operationInfo = workOrderService.checkMac(requestObject.getData());
		return success(operationInfo);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "获取处理人列表", notes = "获取处理人列表", consumes = "application/json")
	@RequestMapping(value = "/handler", method = RequestMethod.POST)
	public ResponseObject handler(@RequestBody @Valid RequestObject<Pageable<WorkOrderHandlerListDto>> requestObject) {
		Page<WorkOrderHandlerDto> selectors = workOrderService.handlerList(requestObject.getData());
		return success(selectors);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "获取投放点列表", notes = "获取投放点列表", consumes = "application/json")
	@RequestMapping(value = "/launchArea", method = RequestMethod.POST)
	public ResponseObject launchArea(@RequestBody @Valid RequestObject<Pageable<WorkOrderLaunchAreaListDto>> requestObject) {
		Page<WorkOrderLaunchAreaDto>  selectors = workOrderService.launchAreaList(requestObject.getData());
		return success(selectors);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "获取维护人列表", notes = "获取维护人列表", consumes = "application/json")
	@RequestMapping(value = "/maintainer", method = RequestMethod.POST)
	public ResponseObject maintainer(@RequestBody @Valid RequestObject<Integer> requestObject) {
		WorkOrderMaintainerListDto dto = new WorkOrderMaintainerListDto();
		dto.setLaunchAreaId(requestObject.getData());
		List selectors = workOrderService.maintainerList(dto);
		return success(selectors);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "后台手工添加工单", notes = "后台手工添加工单", consumes = "application/json")
	@RequestMapping(value = "/manualAdd", method = RequestMethod.POST)
	public ResponseObject manualAdd(@RequestParam(name = "files", required = false) List<MultipartFile> files,
			@RequestParam(name = "userName", required = true) String userName,
			@RequestParam(name = "userMobile", required = true) String userMobile,
			@RequestParam(name = "userDescription", required = false) String userDescription,
			@RequestParam(name = "workDate", required = false) String workDate,
			@RequestParam(name = "workStartTime", required = false) String workStartTime,
			@RequestParam(name = "workEndTime", required = false) String workEndTime,
			@RequestParam(name = "type", required = true) Integer type,
			@RequestParam(name = "mac", required = false) String mac,
			@RequestParam(name = "handlerId", required = false) Integer handlerId,
			@RequestParam(name = "launchAreaId", required = false) Integer launchAreaId,
			@RequestParam(name = "maintainerId", required = false) Integer maintainerId,
			@RequestParam(name = "address", required = false) String address,
			@RequestParam(name = "description", required = false) String description) {
		WorkOrderManualAddDto dto = new WorkOrderManualAddDto();
		dto.setUserName(userName);
		dto.setUserMobile(userMobile);
		dto.setUserDescription(userDescription);
		if (StringUtils.isNotBlank(workDate)) {
			try {
				SimpleDateFormat dateSdf = new SimpleDateFormat("yyyy-MM-dd");
				dto.setWorkDate(dateSdf.parse(workDate));
				SimpleDateFormat timeSdf = new SimpleDateFormat("HH:mm");
				dto.setWorkStartTime(timeSdf.parse(workStartTime));
				dto.setWorkEndTime(timeSdf.parse(workEndTime));
			} catch (ParseException e) {
				e.printStackTrace();
				LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
			}
		}
		dto.setType(type);
		dto.setMac(mac);
		dto.setHandlerId(handlerId);
		dto.setLaunchAreaId(launchAreaId);
		dto.setMaintainerId(maintainerId);
		dto.setAddress(address);
		dto.setDescription(description);
		workOrderService.manualAdd(dto, files);
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "告警转化为工单", notes = "告警转化为工单", consumes = "application/json")
	@RequestMapping(value = "/transform", method = RequestMethod.POST)
	public ResponseObject transform(@RequestBody @Valid RequestObject<WorkOrderTransformDto> requestObject) {
		workOrderService.transform(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "删除工单", notes = "删除工单", consumes = "application/json")
	@RequestMapping(value = "/delete", method = RequestMethod.POST)
	public ResponseObject<DeleteDto> delete(@RequestBody @Valid RequestObject<List<String>> requestObject) {
		workOrderService.delete(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "修改工单详情（待受理、受理中、待处理、处理中状态）", notes = "修改工单详情（待受理、受理中、待处理、处理中状态）", consumes = "application/json")
	@RequestMapping(value = "/edit", method = RequestMethod.POST)
	public ResponseObject edit(@RequestParam(name = "files", required = false) List<MultipartFile> files,
							   @RequestParam(name = "id", required = true) String id,
							   @RequestParam(name = "type", required = true) Integer type,
							   @RequestParam(name = "userName", required = true) String userName,
							   @RequestParam(name = "userMobile", required = true) String userMobile,
							   @RequestParam(name = "userDescription", required = false) String userDescription,
								@RequestParam(name = "workDate", required = false) String workDate,
								@RequestParam(name = "workStartTime", required = false) String workStartTime,
								@RequestParam(name = "workEndTime", required = false) String workEndTime,
							   @RequestParam(name = "mac", required = false) String mac,
							   @RequestParam(name = "handlerId", required = false) Integer handlerId,
							   @RequestParam(name = "launchAreaId", required = false) Integer launchAreaId,
							   @RequestParam(name = "maintainerId", required = false) Integer maintainerId,
							   @RequestParam(name = "address", required = false) String address,
							   @RequestParam(name = "description", required = false) String description) {
		WorkOrderEditDto dto = new WorkOrderEditDto();
		dto.setId(id);
		dto.setType(type);
		dto.setUserName(userName);
		dto.setUserMobile(userMobile);
		dto.setUserDescription(userDescription);
		if (StringUtils.isNotBlank(workDate)) {
			try {
				SimpleDateFormat dateSdf = new SimpleDateFormat("yyyy-MM-dd");
				dto.setWorkDate(dateSdf.parse(workDate));
				SimpleDateFormat timeSdf = new SimpleDateFormat("HH:mm");
				dto.setWorkStartTime(timeSdf.parse(workStartTime));
				dto.setWorkEndTime(timeSdf.parse(workEndTime));
			} catch (ParseException e) {
				e.printStackTrace();
				LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
			}
		}
		dto.setMac(mac);
		dto.setHandlerId(handlerId);
		dto.setLaunchAreaId(launchAreaId);
		dto.setMaintainerId(maintainerId);
		dto.setAddress(address);
		dto.setDescription(description);
		workOrderService.edit(dto, files);
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "后台受理工单（待受理 -> 受理中）", notes = "后台受理工单（待受理 -> 受理中）", consumes = "application/json")
	@RequestMapping(value = "/accept", method = RequestMethod.POST)
	public ResponseObject accept(@RequestBody @Valid RequestObject<String> requestObject) {
		workOrderService.accept(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "后台批量分配维修人员（受理中 -> 待处理）", notes = "后台批量分配维修人员（受理中 -> 待处理）", consumes = "application/json")
	@RequestMapping(value = "/allot", method = RequestMethod.POST)
	public ResponseObject allot(@RequestBody @Valid RequestObject<WorkOrderAllotDto> requestObject) {
		workOrderService.allot(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "维护人员开始处理工单（待处理 -> 处理中）", notes = "维护人员开始处理工单（待处理 -> 处理中）", consumes = "application/json")
	@RequestMapping(value = "/process", method = RequestMethod.POST)
	public ResponseObject process(@RequestBody @Valid RequestObject<String> requestObject) {
		workOrderService.process(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "维护人员完成工单（处理中 -> 已完成）", notes = "维护人员完成工单（处理中 -> 已完成）", consumes = "application/json")
	@RequestMapping(value = "/complete", method = RequestMethod.POST)
	public ResponseObject complete(@RequestBody @Valid RequestObject<String> requestObject) {
		workOrderService.complete(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "后台关闭工单（待受理 -> 已关闭）", notes = "后台关闭工单（待受理 -> 已关闭）", consumes = "application/json")
	@RequestMapping(value = "/close", method = RequestMethod.POST)
	public ResponseObject close(@RequestBody @Valid RequestObject<String> requestObject) {
		workOrderService.close(requestObject.getData());
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "后台工单列表", notes = "后台工单列表", consumes = "application/json")
	@RequestMapping(value = "/list", method = RequestMethod.POST)
	public ResponseObject list(@RequestBody @Valid RequestObject<Pageable<WorkOrderQueryDto>> requestObject) {
		Page<WorkOrderListDto> page = workOrderService.list(requestObject.getData());
		return success(page);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "后台工单详情", notes = "后台工单详情", consumes = "application/json")
	@RequestMapping(value = "/detail", method = RequestMethod.POST)
	public ResponseObject detail(@RequestBody @Valid RequestObject<String> requestObject) {
		WorkOrderDetailDto detail = workOrderService.detail(requestObject.getData());
		return success(detail);
	}
}
