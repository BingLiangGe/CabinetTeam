package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 电池柜门
 * </p>
 *
 * @author micheal
 * @since 2018-10-25
 */
@TableName("device_ext_cabinet_door")
public class DeviceExtCabinetDoor extends Model<DeviceExtCabinetDoor> {

    private static final long serialVersionUID = 1L;

    /**
     * 电池柜设备序列号
     */
    @TableId("mac")
    private String mac;
    /**
     * 门编号
     */
    private Integer serial;

    /**
     * 站点名称
     */
    private String name;

    /**
     * 禁用的状态：0启用，1禁用
     */
    @TableField("door_enable")
    private Integer doorEnable;

    /**
     * 更新时间
     */
    private Date utime;

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Integer getSerial() {
        return serial;
    }

    public void setSerial(Integer serial) {
        this.serial = serial;
    }

    public Integer getDoorEnable() {
        return doorEnable;
    }

    public void setDoorEnable(Integer doorEnable) {
        this.doorEnable = doorEnable;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    @Override
    protected Serializable pkVal() {
        return this.mac;
    }

}
