package com.gizwits.lease.boliwei;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.math.BigDecimal;

/* syh 宝保项目 */

@Data
public class BoliweiHeartACParam {

	//总电量，单位：kwh
	private BigDecimal energy;

	//门数
	private Integer doors;

	//可租用数量
	private Integer empty;
	//正在使用数量
	private Integer using;

	//整柜状态
	private String detail;

	private String rssi;//信号强度


	// 充电柜状态：
	// :”fault 故障”/”disable”停用/”normal”正常
	private String status;
}
