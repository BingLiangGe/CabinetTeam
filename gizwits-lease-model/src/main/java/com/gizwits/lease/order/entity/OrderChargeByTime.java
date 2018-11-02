package com.gizwits.lease.order.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 订单扩展表(按时)
 * </p>
 *
 * @author syh 充电柜订单时长表
 * @since 2017-06-30
 */
@TableName("order_charge_by_time")
public class OrderChargeByTime extends Model<OrderChargeByTime> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键,与订单保持一致
     */
    @TableId("order_no")
    private String orderNo;

    private String sno;

    /*电池类型*/
    private Integer btype;

    private Integer idx;

    private Integer tm;

    //syh bug
    @TableField("flag")
    private Integer flag;


    /**
     * 添加时间
     */
    @TableField("ctime")
    private Date ctime;
    /**
     * 更新时间
     */
    @TableField("utime")
    private Date utime;
    /**
     * 服务开始时间
     */
    @TableField("start_time")
    private Date startTime;
    /**
     * 服务结束时间
     */
    @TableField("end_time")
    private Date endTime;


    /**
     * 实际充电时长
     */
    private Double tmCharge;

    /**
     * 实际储物时长
     */
    private Double tmStorage;

    /**
     * 储物单价
     */
    private Double priceStorage;

    /**
     * 充电单价
     */
    private Double priceCharge;

    /**
     * 储物收费
     */
    private Double amountStorage;

    /**
     * 充电收费
     */
    private Double amountCharge;

    /**
     * 单位,分钟
     */
    private String unit;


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


    //syh 是否续租
    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    //syh 柜门编号
    public Integer getIdx() {
        return idx;
    }

    public void setIdx(Integer idx) {
        this.idx = idx;
    }

    //syh 用户设置的时长
    public Integer getTm() {
        return tm;
    }

    public void setTm(Integer tm) {
        this.tm = tm;
    }

    //syh 用户设置的时长
    public Integer getBtype() {
        return btype;
    }

    public void setBtype(Integer btype) {
        this.btype = btype;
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

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }


    public Double getTmCharge() {
        return tmCharge;
    }

    public void setTmCharge(Double tmCharge) {
        this.tmCharge = tmCharge;
    }

    public Double getTmStorage() {
        return tmStorage;
    }

    public void setTmStorage(Double tmStorage) {
        this.tmStorage = tmStorage;
    }

    public Double getPriceStorage() {
        return priceStorage;
    }

    public void setPriceStorage(Double priceStorage) {
        this.priceStorage = priceStorage;
    }

    public Double getPriceCharge() {
        return priceCharge;
    }

    public void setPriceCharge(Double priceCharge) {
        this.priceCharge = priceCharge;
    }

    public Double getAmountCharge() {
        return amountCharge;
    }

    public void setAmountCharge(Double amountCharge) {
        this.amountCharge = amountCharge;
    }

    public Double getAmountStorage() {
        return amountStorage;
    }

    public void setAmountStorage(Double amountStorage) {
        this.amountStorage = amountStorage;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    protected Serializable pkVal() {
        return this.orderNo;
    }

}
