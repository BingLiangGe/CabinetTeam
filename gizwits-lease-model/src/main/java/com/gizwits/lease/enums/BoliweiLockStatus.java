package com.gizwits.lease.enums;

public enum BoliweiLockStatus {
	LOCKED(1, "close"),
	OPENED(2, "open");

	public static BoliweiLockStatus getByMassage(String massage) {
		for (BoliweiLockStatus status : values()) {
			if (status.getMessage().equals(massage)) return status;
		}
		return null;
	}

	private Integer code;
	private String message;

	BoliweiLockStatus(Integer code, String message) {
		this.code = code;
		this.message = message;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
