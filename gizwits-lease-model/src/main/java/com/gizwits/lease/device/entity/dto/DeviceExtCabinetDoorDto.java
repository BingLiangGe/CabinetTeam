package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.boliwei.BoliweiCtrlDoorStateRParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-18
 */
@Data
public class DeviceExtCabinetDoorDto {


	/**
     * 设备序列号
	 */
	private String cabinetSno;

    /**
     * 柜子mac地址
     */
    private String mac;

    /**
     * 0=启用，1=禁用，2=整柜禁用, 3=整柜启用,当ctrl_type为2和3时可不发doors内容
     */
    private Integer ctrlType;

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

    /**
     * 柜门数组
     */
    private List<BoliweiCtrlDoorStateRParam.Doors> doors;



}
