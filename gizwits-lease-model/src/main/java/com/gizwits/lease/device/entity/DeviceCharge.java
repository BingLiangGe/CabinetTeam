package com.gizwits.lease.device.entity;


import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 设备表
 * </p>
 *
 * @author syh 充电柜信息表(device_charge)
 * @since 2018-08-07
 */
@TableName("device_charge")
public class DeviceCharge extends Model<DeviceCharge> {

    private static final long serialVersionUID = 1L;

    /**
     * 设备序列号
     */
    @TableId("sno")
    private String sno;
    /**
     * 添加时间
     */
    private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;

    /**
     * MAC地址,通讯用
     */
    private String mac;

    private Integer empty;

    private Integer using;
    /**
     * 设备工作状态,0:离线,1:空闲 2:使用中 3:故障中 4:禁用
     */
    @TableField("work_status")
    private Integer workStatus;

    /**
     * 设备在线状态
     */
    @TableField("online_status")
    private Integer onlineStatus;

    /**
     * 设备故障状态
     */
    @TableField("fault_status")
    private Integer faultStatus;

    /**
     * 设备状态,0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废
     */
    private Integer status;

    /**
     * 最后上线时间
     */
    @TableField("last_online_time")
    private Date lastOnlineTime;

    /**
     * 删除标识，0：未删除，1：已删除
     */
    @TableField("is_deleted")
    private Integer isDeleted;

    /**
     * 收费模式ID
     */
    @TableField("service_id")
    private Integer serviceId;

    /**
     * 收费模式名称
     */
    @TableField("service_name")
    private String serviceName;


    /**
     * 连续下单异常的次数
     */
    @TableField("abnormal_times")
    private Integer abnormalTimes;

    /**
     * 多次异常后锁定设备
     */
    @TableField("lock")
    private Boolean lock;

    /**
     * 博力威门数量
     */
    private Integer doors;

    /**
     * 是否在客户端显示
     */
    @TableField("show_in_client")
    private Boolean showInClient;


    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
    }

    public Integer getEmpty() {
        return empty;
    }

    public void setEmpty(Integer empty) {
        this.empty = empty;
    }

    public Integer getUsing() {
        return using;
    }

    public void setUsing(Integer using) {
        this.using = using;
    }

    public Boolean getShowInClient() {
        return showInClient;
    }

    public void setShowInClient(Boolean showInClient) {
        this.showInClient = showInClient;
    }

    public Integer getAbnormalTimes() {
        return abnormalTimes;
    }

    public void setAbnormalTimes(Integer abnormalTimes) {
        this.abnormalTimes = abnormalTimes;
    }

    public Boolean getLock() {
        return lock;
    }

    public void setLock(Boolean lock) {
        this.lock = lock;
    }


    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public Integer getFaultStatus() {
        return faultStatus;
    }

    public void setFaultStatus(Integer faultStatus) {
        this.faultStatus = faultStatus;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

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

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Integer getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(Integer workStatus) {
        this.workStatus = workStatus;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }


    public Date getLastOnlineTime() {
        return lastOnlineTime;
    }

    public void setLastOnlineTime(Date lastOnlineTime) {
        this.lastOnlineTime = lastOnlineTime;
    }


    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }


    @Override
    protected Serializable pkVal() {
        return this.sno;
    }

}
