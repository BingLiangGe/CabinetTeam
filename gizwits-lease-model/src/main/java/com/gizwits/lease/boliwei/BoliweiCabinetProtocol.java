package com.gizwits.lease.boliwei;

import lombok.Data;

@Data
public class BoliweiCabinetProtocol {

	public static final String OP_QRCODE_A = "qrcode_a";	//设备->服务器,设备上电后，向服务器请求一次二维码。
	public static final String OP_QRCODE_R = "qrcode_r";	//服务器->设备

	public static final String OP_HEART_A = "heart_a";		//设备 -> 服务器,设备向服务器上报运行状态
	public static final String OP_HEART_R = "heart_r";		//服务器 ->设备

	public static final String OP_CTRL_A = "ctrl_a";		//服务器 -> 设备,服务器向设备下发控制指令
	public static final String OP_CTRL_R = "ctrl_r";		//设备 -> 服务器

	public static final String OP_CTRL_STATE_A = "ctrl_state_a";  	//服务器->设备,服务器向设备下发控制指令
	public static final String OP_CTRL_STATE_R = "ctrl_state_r";  	//设备->服务器
	public static final String OP_CTRL_STATE_F = "ctrl_state_f";	//服务器->设备,增加订单结束的回复ctrl_state_f

	public static final String OP_INT_REMAND_A = "int_remand_a";	//设备->服务器 还中断,设备主动发起
	public static final String OP_INT_REMAND_R = "int_remand_r";	//服务器->设备

	//syh 充电柜协议增加
	public static final String OP_HEART_AC = "heart_ac";		//服务器 ->设备
	public static final String OP_HEART_RC = "heart_rc";		//服务器 ->设备

	public static final String OP_CTRL_AC = "ctrl_ac";		//服务器 -> 设备,服务器向设备下发控制指令
	public static final String OP_CTRL_RC = "ctrl_rc";		//设备 -> 服务器

	public static final String OP_CTRL_STATE_AC = "ctrl_state_ac";  	//服务器->设备,查询充电单元柜状态
	public static final String OP_CTRL_STATE_RC = "ctrl_state_rc";  	//设备->服务器,回复状态

    public static final String OP_CTRL_CHARGE_RC = "ctrl_charge_rc";    //设备->服务器,告知关门状态
	public static final String OP_CTRL_STATE_FC = "ctrl_state_fc";	//syh 充电柜 服务器->设备,增加订单结束的回复

    public static final String OP_STATE_A = "state_a";
    public static final String OP_STATE_R = "state_r";

    public static final String OP_STATE_AC = "state_ac";    //充电柜整柜查询
    public static final String OP_STATE_RC = "state_rc";    //充电柜整柜查询回复

    //仓门开启和禁用设置
    public static final String OP_CONFIG_A = "config_a";
    public static final String OP_CONFIG_R = "config_r";

	//操作码。“ctrl”、“state”、“qrcode”
	private String op;
	//协议版本号。1.00
    private String ver = "1.8.7";
	//参数。该字段内包含与操作相关的参数，不同项目可能包含的参数也不同。
	private Object param;
	//订单号+操作序号，防止重复操作
	private String ctrl_number;
	//中断通知序号，防止重复上报
	private String index;
	//Unix时间戳。字符串格式，1510030614
	private String ts;
    //TODO 下发密码专用
    private Object crypt_conent;

	public String getCtrl_number()
	{
		return ctrl_number;
	}

	public void setCtrl_number(String ctrl_number)
	{
		this.ctrl_number = ctrl_number;
	}

	public BoliweiCabinetProtocol() {
	}

	public BoliweiCabinetProtocol(String op) {
		this.op = op;
	}
}
