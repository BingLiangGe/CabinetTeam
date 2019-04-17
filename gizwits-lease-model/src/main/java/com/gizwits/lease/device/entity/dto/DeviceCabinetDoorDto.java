package com.gizwits.lease.device.entity.dto;

import lombok.Data;

/**
 * 查询仓门
 * @author zsy
 * @date 2019-01-16
 */
@Data
public class DeviceCabinetDoorDto {

	/**
	 * 门编号
	 */
	private Integer idx;

	/**
	 * 仓门充电状态 0 未充电 / 1 充电中 / 2 已充满
	 */
	private Integer chargeStat;
    /**
     * 仓门门锁状态  0 关闭/ 1 已打开
     */
    private Integer gateStat;
	/**
	 * 仓门状态，1：能使用，0：不能使用
	 */
	private Integer canUse;

    /**
     * 单元仓通讯状态  0 正常 1 故障
     */
    private Integer status;
}
