package com.gizwits.lease.device.entity;


import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 设备表
 * </p>
 *
 * @author syh 充电柜整柜信息(device_charge_cabinet_door表)
 * @since 2018-08-07
 */
@TableName("device_charge_cabinet_door")
public class DeviceChargeCabinetDoor extends Model<DeviceChargeCabinetDoor> {

    private static final long serialVersionUID = 1L;

    /**
     * 设备序列号
     */
    @TableId("sno")
    private String sno;
    /**
     * 柜门编号
     */
    @TableField("idx")
    private Integer idx;
    /**
     * 柜子时长
     */
    @TableField("tm")
    private Integer tm;

    //电池类型
    @TableField("btype")
    private Integer btype;

    @TableField("ctime")
    private Date ctime;

    @TableField("utime")
    private Date utime;

    @TableField("gate_stat")
    private Integer gateStat;
    @TableField("charge_stat")
    private Integer chargeStat;


    //单元柜能否使用
    @TableField("can_use")
    private Integer canUse;

    @TableField("info")
    private String info;

    /**
     * 设备状态,0:正常 1-故障
     */
    private Integer status;


    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }


    public Date getCtime() {
        return ctime;
    }
    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }


    public Integer getIdx() {
        return idx;
    }

    public void setIdx(Integer idx) {
        this.idx = idx;
    }

    public Integer getBtype() {
        return btype;
    }

    public void setBtype(Integer btype) {
        this.btype = btype;
    }




    public Integer getCanUse() {
        return canUse;
    }

    public void setCanUse(Integer canUse) {
        this.canUse = canUse;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }



    public Integer getTm() {
        return tm;
    }

    public void setTm(Integer tm) {
        this.tm = tm;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }


    @Override
    protected Serializable pkVal() {
        return this.sno;
    }

    public Integer getGateStat() {
        return gateStat;
    }

    public void setGateStat(Integer gateStat) {
        this.gateStat = gateStat;
    }

    public Integer getChargeStat() {
        return chargeStat;
    }

    public void setChargeStat(Integer chargeStat) {
        this.chargeStat = chargeStat;
    }
}
