package com.gizwits.lease.device.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 查询仓门
 *
 * @author zsy
 * @date 2019-01-16
 */
@Data
public class DeviceCabinetDoorQueryDto {

    /**
     * 柜子sno
     */
    private String sno;
    /**
     * 门编号
     */
    private Integer idx;

    /**
     * 仓门充电状态 0 未充电 / 1 充电中 / 2 已充满
     */
    private Integer chargeStat;

    /**
     * 仓门状态，1：能使用，0：不能使用
     */
    private Integer canUse;

/*	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date beginTime;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date endTime;*/

    public Integer getIdx() {
        return idx;
    }

    public void setIdx(Integer idx) {
        this.idx = idx;
    }

    public Integer getChargeStat() {
        return chargeStat;
    }

    public void setChargeStat(Integer chargeStat) {
        this.chargeStat = chargeStat;
    }

    public Integer getCanUse() {
        return canUse;
    }

    public void setCanUse(Integer canUse) {
        this.canUse = canUse;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

	/*public Date getBeginTime() {
		return beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}*/
}
