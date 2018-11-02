package com.gizwits.lease.stat.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.stat.job.StatScheduler;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@EnableSwagger2
@Api(description = "手动统计")
@RestController
@RequestMapping("/stat")
public class StatController extends BaseController {

	@Autowired
	private StatScheduler statScheduler;

	@RequestMapping(value = "/startDeviceOrderWidget", method = RequestMethod.GET)
	public ResponseObject startDeviceOrderWidget() {
		statScheduler.startDeviceOrderWidget();
		return success();
	}

	@RequestMapping(value = "/startDeviceTrend", method = RequestMethod.GET)
	public ResponseObject startDeviceTrend() {
		statScheduler.startDeviceTrend();
		return success();
	}

	@RequestMapping(value = "/startDeviceLocation", method = RequestMethod.GET)
	public ResponseObject startDeviceLocation() {
		statScheduler.startDeviceLocation();
		return success();
	}

	@RequestMapping(value = "/startOrderAnalysis", method = RequestMethod.GET)
	public ResponseObject startOrderAnalysis() {
		statScheduler.startOrderAnalysis();
		return success();
	}

	@RequestMapping(value = "/startUserWidget", method = RequestMethod.GET)
	public ResponseObject startUserWidget() {
		statScheduler.startUserWidget();
		return success();
	}

	@RequestMapping(value = "/startUserTrend", method = RequestMethod.GET)
	public ResponseObject startUserTrend() {
		statScheduler.startUserTrend();
		return success();
	}

	@RequestMapping(value = "/startUserLocation", method = RequestMethod.GET)
	public ResponseObject startUserLocation() {
		statScheduler.startUserLocation();
		return success();
	}

}
