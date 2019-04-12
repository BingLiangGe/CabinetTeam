package com.gizwits.lease.enums;

public enum BoliweiCtrlStateType {
	STAT_IDLE("0", "设备空闲"),//空闲
    STAT_OFFLINE_PAYOK("10", "设备离线，支付成功"),

	STAT_REMAND_OPENING_D_LOCK("2100", "门锁打开中"),//还电池过程：开门锁中
	STAT_REMAND_OPENING_B_LOCK("2101", "电池锁打开中"),//还电池过程：开电池锁中
	STAT_REMAND_WAITING_BATTERY_IN("2102", "请插入电池"),//还电池过程：等待插入电池
	STAT_REMAND_WAITING_BATTERY_CHECK("2103", "正在识别电池"),//还电池过程：正在识别电池
	STAT_REMAND_WAITING_CLOSE_DOOR("2104", "请关闭仓门"),//借电池过程：等待关门

	STAT_BORROW_OPENING_D_LOCK("1100", "门锁打开中"),//借电池过程：开门锁中
	STAT_BORROW_OPENING_B_LOCK("1101", "电池锁打开中"),//借电池过程：开电池锁中
	STAT_BORROW_WAITING_BATTERY_OUT("1102", "请取出电池"),//借电池过程：等待取出电池
	STAT_BORROW_WAITING_CLOSE_DOOR("1103", "请关闭仓门"),//借电池过程：等待关门

	/**充电柜错误码**/
    BAOBAO_CHARGE_OPEN_DOOR_SUCCESS("1105", "柜门已打开，充电请关闭仓门"),
	BAOBAO_CHARGE_OPEN_DOOR_STAT("1106","门锁打开中"),
    BAOBAO_CHARGE_OPEN_DOOR_ERROR("1107", "柜门打开失败，请联系客服"),
	BAOBAO_CHARGE_CLOSE_DOOR_ERROR("1108","柜门没有关闭"),
    BAOBAO_CHARGE_CLOSE_DOOR_SUCCESS("1109", "柜门已关闭"),
	BAOBAO_CHARGE_OPEN_DOOR_CAN_ERROR("1200", "通讯断开,柜门打开失败"),

	STAT_EXCHANGE_REMAND_OPENING_D_LOCK("100", "门锁打开中"),//换电池过程中的还电池过程：开门锁中
	STAT_EXCHANGE_REMAND_OPENING_B_LOCK("101", "电池锁打开中"),//换电池过程中的还电池过程：开电池锁中
	STAT_EXCHANGE_REMAND_WAITING_BATTERY_IN("102", "请插入旧电池"),//换电池过程中的还电池过程：等待插入电池
	STAT_EXCHANGE_REMAND_WAITING_BATTERY_CHECK("103", "正在识别电池"),//换电池过程中的还电池过程：正在识别电池
	STAT_EXCHANGE_REMAND_WAITING_CLOSE_DOOR("104", "请关闭仓门"),//换电池过程中的还电池过程：等待关门
	STAT_EXCHANGE_REMAND_DONE("105", "归还成功"),//换电池过程中的还电池过程：还结束
	STAT_EXCHANGE_BORROW_OPENING_D_LOCK("200", "门锁打开中"),//换电池过程中的借电池过程：开门锁中
	STAT_EXCHANGE_BORROW_OPEN_D_LOCK_FAIL("8200", "新电池弹出失败，即将退回旧电池"),//换电池过程中的借电池过程：开门锁中出错
	STAT_EXCHANGE_BORROW_OPENING_B_LOCK("201", "电池锁打开中"),//换电池过程中的借电池过程：开电池锁中
	STAT_EXCHANGE_BORROW_OPEN_B_LOCK_FAIL("8201", "新电池弹出失败，即将退回旧电池"),//换电池过程中的借电池过程：开电池锁中出错
	STAT_EXCHANGE_BORROW_WAITING_BATTERY_OUT("202", "请取出新电池"),//换电池过程中的借电池过程：等待取出电池
	STAT_EXCHANGE_BORROW_WAITING_CLOSE_DOOR("203", "请关闭仓门"),//换电池过程中的借电池过程：等待关门
	STAT_EXCHANGE_RETURN_OPENING_D_LOCK("300", "门锁打开中"),//换电池过程中的退电池过程：开门锁中
	STAT_EXCHANGE_RETURN_OPENING_B_LOCK("301", "电池锁打开中"),//换电池过程中的退电池过程：开电池锁中
	STAT_EXCHANGE_RETURN_WAITING_BATTERY_OUT("302", "请取出旧电池"),//换电池过程中的退电池过程：等待取出电池
	STAT_EXCHANGE_RETURN_WAITING_CLOSE_DOOR("303", "请关闭仓门"),//换电池过程中的退电池过程：等待关门

	SUCCESS_BORROW("1104", "租借成功"),//借成功
	SUCCESS_REMAND("2105", "归还成功"),//还成功
	SUCCESS_EXCHANGE("204", "换电成功"),//换成功

	//syh
	SUCCESS_CHARGE("330001", "租借成功"),//借成功
	SUCCESS_KEEPON("330002", "续租成功"),//还成功
	SUCCESS_FINISH("330003", "取货成功"),//换成功

	FAILURE_REMAND_OPEN_D_LOCK("6100", "门锁打开失败，请联系管理员"),//还电池过程：开门锁中出错
	FAILURE_REMAND_OPEN_B_LOCK("6101", "电池锁打开失败，请联系管理员"),//还电池过程：开电池锁中出错
	FAILURE_REMAND_BATTERY_IN("6102", "超时未归还电池，请重新操作"),//还电池过程：没有插入电池
	FAILURE_REMAND_BATTERY_CHECK("6103", "插入的电池无效，请取走电池"),//还电池过程：识别电池出错

	FAILURE_BORROW_OPEN_D_LOCK("7100", "门锁打开失败，请联系管理员"),//借电池过程：开门锁中出错
	FAILURE_BORROW_OPEN_B_LOCK("7101", "电池锁打开失败，请联系管理员"),//借电池过程：开电池锁中出错
	FAILURE_BORROW_BATTERY_OUT("7102", "超时未取走电池，您的账户将被冻结!"),//借电池过程：没有取出电池

	FAILURE_EXCHANGE_REMAND_OPEN_D_LOCK("8100", "门锁打开失败，请联系管理员"),//换电池过程中的还电池过程：开门锁中出错
	FAILURE_EXCHANGE_REMAND_OPEN_B_LOCK("8101", "电池锁打开失败，请联系管理员"),//换电池过程中的还电池过程：开电池锁中出错
	FAILURE_EXCHANGE_REMAND_BATTERY_IN("8102", "超时未归还电池，请重新操作"),//换电池过程中的还电池过程：没有插入电池
	FAILURE_EXCHANGE_REMAND_BATTERY_CHECK("8103", "插入的电池无效，请取走电池"),//换电池过程中的还电池过程：识别电池出错
	FAILURE_EXCHANGE_BORROW_BATTERY_OUT("8202", "超时未取走新电池，您的账户将被冻结!"),//换电池过程中的借电池过程：没有取出电池
	FAILURE_EXCHANGE_RETURN_OPEN_D_LOCK("8300", "旧电池弹出失败，已结束订单"),//换电池过程中的退电池过程：开门锁中出错
	FAILURE_EXCHANGE_RETURN_OPEN_B_LOCK("8301", "旧电池弹出失败，已结束订单"),//换电池过程中的退电池过程：开电池锁中出错
	FAILURE_EXCHANGE_RETURN_BATTERY_OUT("8302", "超时未取走旧电池，您的账户将被冻结!"),//换电池过程中的退电池过程：没有取出电池
	FAILURE_EXCHANGE_RETURN_DONE("304", "退回成功"),//退成功

	ERROR_REMAND_NOT_CLOSE_DOOR("6104", "您没有关闭仓门，请注意！"),//还电池过程：最后没有关门
	ERROR_BORROW_NOT_CLOSE_DOOR("7103", "您没有关闭仓门，请注意！"),//借电池过程：最后没有关门
	ERROR_EXCHANGE_REMAND_NOT_CLOSE_DOOR("8104", "您没有关闭仓门，请注意！"),//换电池过程中的还电池过程：最后没有关门
	ERROR_EXCHANGE_BORROW_NOT_CLOSE_DOOR("8203", "您没有关闭仓门，请注意！"),//换电池过程中的借电池过程：最后没有关门
	ERROR_EXCHANGE_RETURN_NOT_CLOSE_DOOR("8303", "您没有关闭仓门，请注意！"),//换电池过程中的退电池过程：最后没有关门

	TIMEOUT("99999", "获取设备状态超时"),
	;

	public static BoliweiCtrlStateType getByType(String type) {
		for (BoliweiCtrlStateType status : values()) {
			if (status.getType().equals(type)) return status;
		}
		return null;
	}

	private String type;
	private String msg;

	BoliweiCtrlStateType(String type, String msg) {
		this.type = type;
		this.msg = msg;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
