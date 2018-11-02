package com.gizwits.lease.boliwei.dto;

import lombok.Data;

/*syh 备注next 这个很重要*/
@Data
public class BoliweiCtrlStateDto {

	private Integer state;
	private String msg;
	private Boolean next;

}
