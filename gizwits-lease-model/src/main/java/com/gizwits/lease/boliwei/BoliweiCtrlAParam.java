package com.gizwits.lease.boliwei;

import lombok.Data;

@Data
public class BoliweiCtrlAParam {

	public static final String CTRL_TYPE_BORROW = "borrow";		//借
	public static final String CTRL_TYPE_REMAND = "remand";		//还
	public static final String CTRL_TYPE_EXCHANGE = "exchange"; //换
	public static final String CTRL_TYPE_DISABLE = "disable";   //停用
	public static final String CTRL_TYPE_ENABLE = "enable";		//启用

	public static final String CTRL_TYPE_OPEN = "open";			//打开(门锁打开,电池锁打开)
	public static final String CTRL_TYPE_CLOSE = "close";		//关闭(门锁关闭，电池所关闭)

	public static final String DEVICE_TYPE_DEVICE = "device";   //设备类型：柜子
	public static final String DEVICE_TYPE_D_LOCK = "d_lock";	//柜子锁
	public static final String DEVICE_TYPE_B_LOCK = "b_lock";   //电池锁

	private String ctrl_type;
	private String device_type;
	private Integer device_number;
	private String sn;

	public BoliweiCtrlAParam(String ctrl_type) {
		this.ctrl_type = ctrl_type;
	}
}
