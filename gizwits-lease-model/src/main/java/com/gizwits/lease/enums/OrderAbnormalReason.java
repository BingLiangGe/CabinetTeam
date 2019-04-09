package com.gizwits.lease.enums;

public enum  OrderAbnormalReason {
	STATUS_COMMAND_NULL(1, "产品没有配置状态数据点"),
	SEND_COMMAND_FAIL(2, "云端下发指令失败"),
	DEVICE_STATUS_WRONG(3, "设备上报状态有误"),
	DEVICE_STATUS_TIMEOUT(4, "设备没有上报"),
	USER_WRONG_OPERATE(5, "用户操作失误"),
	BAOBAO_ORDER_SYSTEM_USER_CLOSS_SUCCESS(1201, "管理员手动关闭订单"),
	BAOBAO_CHARGE_OPEN_DOOR_CAN_ERROR(1200, "通讯断开,柜门打开失败"),
	BAOBAO_CHARGE_OPEN_DOOR_SUCCESS(1105, "柜门已打开"),
	BAOBAO_CHARGE_OPEN_DOOR_STAT(1106, "门锁打开中"),
	BAOBAO_CHARGE_OPEN_DOOR_ERROR(1107, "柜门打开失败"),
	BAOBAO_CHARGE_CLOSE_DOOR_ERROR(1108, "柜门没有关闭"),
	BAOBAO_CHARGE_CLOSE_DOOR_SUCCESS(1109, "柜门已关闭"),;

	OrderAbnormalReason(Integer code, String description) {
		this.code = code;
		this.description = description;
	}

	public static OrderAbnormalReason get(Integer code) {
		for (OrderAbnormalReason orderAbnormalReason : values()) {
			if (orderAbnormalReason.code.equals(code)) {
				return orderAbnormalReason;
			}
		}
		return null;
	}

	private Integer code;
	private String description;

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
