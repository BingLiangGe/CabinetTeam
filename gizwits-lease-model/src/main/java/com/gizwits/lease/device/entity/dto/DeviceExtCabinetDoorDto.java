package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author yuqing
 * @date 2018-04-18
 */
@Data
public class DeviceExtCabinetDoorDto {

	/**
	 * 电池柜设备序列号
	 */
	private String cabinetSno;
	/**
	 * 门编号
	 */
	private Integer serial;
	/**
	 * 状态，0：正常，1：故障
	 */
	private Integer status;
	/**
	 * 是否有电池，1：有，0：没有
	 */
	private Integer isBatteryInside;
	/**
	 * 门锁状态
	 */
	private Integer doorLock;
	/**
	 * 电池锁状态
	 */
	private Integer batteryLock;

	@ApiModelProperty("电池条码")
	private String barCode;

	private Integer power;
}
