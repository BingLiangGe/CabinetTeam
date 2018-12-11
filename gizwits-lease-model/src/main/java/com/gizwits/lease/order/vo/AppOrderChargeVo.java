package com.gizwits.lease.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.vo.AppProductServiceDetailVo;
import com.gizwits.lease.product.vo.ProductServiceDetailVo;
import org.apache.commons.beanutils.converters.BigDecimalConverter;
import org.apache.commons.lang.ObjectUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.Objects;

/**
 * syh 充电柜订单详情（计费)
 */
public class AppOrderChargeVo {

    private String orderNo;

    //`order_no`,`byte`,`tm`,`idx`,`tm_charge`,`tm_storage`,`price_storage`,`price_charge`,`amount_charge`,`amount_storage`
    private Integer btype;
    private Integer tm;
    private Integer idx;

    private BigDecimal tmStorage;
    private BigDecimal tmCharge;

    //储物单价(元/分钟)
    private BigDecimal priceStorage;
    //充电单价(元/分钟)
    private BigDecimal priceCharge;
    //充电费用,分钟
    private BigDecimal amountCharge;
    //充储物费用,元
    private BigDecimal amountStorage;
    //总费用
    private BigDecimal amountTotal; //这个要计算出来   //次处要修改

    //充电结束时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date chargeEndTime;

    //免费储物开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date freeStorageStartTime;

    //免费储物结束时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date freeStorageEndTime;

    //闲时储物累计时长(小时)
    private BigDecimal freeStorageTime;

    //忙时累计时长(小时)
    private BigDecimal busyStorageTime;

    //忙时累计金额(元)
    private BigDecimal amountBusyTime;

    //闲时储物费用
    private BigDecimal amountFreetime;

    public BigDecimal getFreeStorageTime() {
        return freeStorageTime;
    }

    public void setFreeStorageTime(BigDecimal freeStorageTime) {
        this.freeStorageTime = freeStorageTime;
    }

    public BigDecimal getBusyStorageTime() {
        return busyStorageTime;
    }

    public void setBusyStorageTime(BigDecimal busyStorageTime) {
        this.busyStorageTime = busyStorageTime;
    }

    public BigDecimal getAmountFreetime() {
        return amountFreetime;
    }

    public void setAmountFreetime(BigDecimal amountFreetime) {
        this.amountFreetime = amountFreetime;
    }

    public BigDecimal getTmStorage() {
        return tmStorage;
    }

    public Date getChargeEndTime() {
        return chargeEndTime;
    }

    public void setChargeEndTime(Date chargeEndTime) {
        this.chargeEndTime = chargeEndTime;
    }

    public Date getFreeStorageStartTime() {
        return freeStorageStartTime;
    }

    public void setFreeStorageStartTime(Date freeStorageStartTime) {
        this.freeStorageStartTime = freeStorageStartTime;
    }

    public Date getFreeStorageEndTime() {
        return freeStorageEndTime;
    }

    public void setFreeStorageEndTime(Date freeStorageEndTime) {
        this.freeStorageEndTime = freeStorageEndTime;
    }

    public BigDecimal getAmountBusyTime() {
        return amountBusyTime;
    }

    public void setAmountBusyTime(BigDecimal amountBusyTime) {
        this.amountBusyTime = amountBusyTime;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getBtype() {
        return btype;
    }

    public void setBtype(Integer btype) {
        this.btype = btype;
    }

    public Integer getTm() {
        return tm;
    }

    public void setTm(Integer tm) {
        this.tm = tm;
    }

    public Integer getIdx() {
        return idx;
    }

    public void setIdx(Integer idx) {
        this.idx = idx;
    }

    public BigDecimal getAmountTotal() {
        return amountTotal;
    }

    public void setTmStorage(BigDecimal tmStorage) {
        this.tmStorage = tmStorage;
    }

    public BigDecimal getTmCharge() {
        return tmCharge;
    }

    public void setTmCharge(BigDecimal tmCharge) {
        this.tmCharge = tmCharge;
    }

    public BigDecimal getPriceStorage() {
        return priceStorage;
    }

    public void setPriceStorage(BigDecimal priceStorage) {
        this.priceStorage = priceStorage;
    }

    public BigDecimal getPriceCharge() {
        return priceCharge;
    }

    public void setPriceCharge(BigDecimal priceCharge) {
        this.priceCharge = priceCharge;
    }

    public BigDecimal getAmountCharge() {
        return amountCharge;
    }

    public void setAmountCharge(BigDecimal amountCharge) {
        this.amountCharge = amountCharge;
    }

    public BigDecimal getAmountStorage() {
        return amountStorage;
    }

    public void setAmountStorage(BigDecimal amountStorage) {
        this.amountStorage = amountStorage;
    }

//    public BigDecimal getAmountTotal() {
//        return this.amountTotal;
//    }
//
//    public void setAmountTotal() {
//        //Integer totalFee = new BigDecimal(tmStorage).multiply(new BigDecimal(100)).intValue();
////        BigDecimal feeStorage = new BigDecimal(tmStorage).multiply(priceStorage);
//        BigDecimal feeCharge = new BigDecimal(tmCharge).multiply(priceCharge);
////        this.amountTotal = feeStorage.add(feeCharge).setScale(2, BigDecimal.ROUND_HALF_UP);
//        //        //总费用 = 闲时储物金额 + 忙时储物金额 + 充电费用
//            this.amountTotal = feeCharge.add(amountBusyTime).add(amountFreetime).setScale(2, BigDecimal.ROUND_HALF_UP);

//
//
//    }

    public void setAmountTotal(BigDecimal amountTotal) {
        this.amountTotal = amountTotal;
    }
}
