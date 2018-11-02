package com.gizwits.lease.boliwei;

import lombok.Data;

@Data
public class BoliweiCtrlStateRCParam {

	public static final String RESULT_SUCCESS = "success";
	public static final String RESULT_FAILURE = "failure";
	public static final String RESULT_STAT = "stat";
	public static final String RESULT_ERROR = "error";

	// 执行结果
	private String result;

	// 执行过程类型
	private String type;

	// 柜子基本信息
	private String info;
	// 执行过程相关的门编号
	private Integer idx;
	// 柜门状态 0-关 1-开
	private Integer ds;

	//时长（分钟)
	private Integer tm;

}
