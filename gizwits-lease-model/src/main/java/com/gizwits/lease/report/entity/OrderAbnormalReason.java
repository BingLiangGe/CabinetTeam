package com.gizwits.lease.report.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

@TableName("order_abnormal_reason")
public class OrderAbnormalReason extends Model<OrderAbnormalReason> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 创建时间
     */
    private Date ctime;
    /**
     * 订单号
     */
    @TableField("order_no")
    private String orderNo;
    /**
     * 异常类型
     */
    @TableField("type")
    private String type;
    /**
     * 设备序列号
     */
    @TableField("sno")
    private String sno;
    /**
     * MAC地址
     */
    @TableField("mac")
    private String mac;
    /**
     * 柜子仓门
     */
    @TableField("idx")
    private Integer idx;
    /**
     * 柜子仓门
     */
    @TableField("abnormal_reason")
    private String abnormalReason;

    /**
     * 更新时间
     */
    private Date utime;

    /**
     * 订单状态
     */
    @TableField("order_status")
    private Integer orderStatus;

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Integer getIdx() {
        return idx;
    }

    public void setIdx(Integer idx) {
        this.idx = idx;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAbnormalReason() {
        return abnormalReason;
    }

    public void setAbnormalReason(String abnormalReason) {
        this.abnormalReason = abnormalReason;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}
