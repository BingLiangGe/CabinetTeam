package com.gizwits.lease.boliwei;

import io.swagger.models.auth.In;
import lombok.Data;

@Data
public class BoliweiCtrlStateRCParam {

	public static final String RESULT_SUCCESS = "success";
	public static final String RESULT_FAILURE = "failure";
	public static final String RESULT_STAT = "stat";
	public static final String RESULT_ERROR = "error";

    //柜子基本信息 仓门详情，包含错误，电压，功率等 十六进制数据
	private String info;
    //门编号
	private Integer idx;
    //门锁状态 0-已关闭 1-已打开
    private Integer gate_stat;
    //充电状态 0-未充电  1-充电中  2-已充满
    private Integer charge_stat;
    //仓门状态：3 禁用 2-故障  1-占用  0-未占用
    private Integer status;
    //充电时长  时长（分钟)
	private Integer tm;

    private Integer btype;
}
