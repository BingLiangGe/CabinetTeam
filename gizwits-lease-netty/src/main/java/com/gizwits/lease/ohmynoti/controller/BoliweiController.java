package com.gizwits.lease.ohmynoti.controller;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlAParam;
import com.gizwits.lease.boliwei.BoliweiQrcodeRParam;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.DeviceControlAPI;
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

@EnableSwagger2
@Api(description = "测试博力威设备")
@RestController
@RequestMapping("/boliwei/")
public class BoliweiController extends BaseController {
	@Autowired
	private DeviceService deviceService;

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "发送控制指令", consumes = "application/json")
	@PostMapping("/control")
	public ResponseObject control(@RequestBody @Valid RequestObject<String> requestObject) {
		BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_CTRL_A);
		protocol.setCtrl_number(BoliweiUtil.generatorCtrlNumber("000"));
		BoliweiCtrlAParam param = new BoliweiCtrlAParam(BoliweiCtrlAParam.CTRL_TYPE_BORROW);
		protocol.setParam(param);
		Device device = deviceService.selectById(requestObject.getData());
		if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), JSONObject.toJSONString(protocol))) {
			LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
		}
		return success();
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "发送二维码", consumes = "application/json")
	@PostMapping("/qrcode")
	public ResponseObject qrcode(@RequestBody @Valid RequestObject<String> requestObject) {
		Device device = deviceService.selectById(requestObject.getData());
		CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);

		BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_QRCODE_R);

		BoliweiQrcodeRParam rParam = new BoliweiQrcodeRParam();
		rParam.setDev_qr(commonSystemConfig.getStaticResourceHost() + "/qrcode/" + requestObject.getData() + ".jpg");
		rParam.setWechat_qr(commonSystemConfig.getStaticResourceHost() + commonSystemConfig.getWxMiniQrcodeUri());

		protocol.setParam(rParam);

		if (!DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), JSONObject.toJSONString(protocol))) {
			LeaseException.throwSystemException(LeaseExceEnums.SEND_CMD_FAIL);
		}
		return success();
	}

}
