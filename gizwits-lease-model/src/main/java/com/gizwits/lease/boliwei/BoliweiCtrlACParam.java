package com.gizwits.lease.boliwei;

import lombok.Data;

/* syh 宝保项目 */

@Data
public class BoliweiCtrlACParam {

	//“charge”,/“finish”,/ “keepon” ,/”open”

	public static final String CTRL_TYPE_CHARGE = "charge";		//充电指令
	public static final String CTRL_TYPE_FINISH = "finish";		//结束充电
	public static final String CTRL_TYPE_KEEPON = "keepon"; 	//继续充电
    public static final String CTRL_TYPE_USED = "used";        // 同一个仓，20秒内多次指令

	public static final String CTRL_TYPE_OPEN = "open";			//开柜门

	private String ctrl_type;
	private Integer btype;
	private Integer tm;
	private Integer idx;

	public BoliweiCtrlACParam(String ctrl_type) {
		this.ctrl_type = ctrl_type;
	}
}
