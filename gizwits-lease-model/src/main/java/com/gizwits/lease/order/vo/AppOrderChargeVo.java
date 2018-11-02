package com.gizwits.lease.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.vo.AppProductServiceDetailVo;
import com.gizwits.lease.product.vo.ProductServiceDetailVo;
import org.apache.commons.beanutils.converters.BigDecimalConverter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;

/**
 * syh 充电柜订单详情（计费)
 */
public class AppOrderChargeVo {

    private String orderNo;

    //`order_no`,`byte`,`tm`,`idx`,`tm_charge`,`tm_storage`,`price_storage`,`price_charge`,`amount_charge`,`amount_storage`
    private Integer btype;
    private Integer tm;
    private Integer idx;

    private Double tmStorage;
    private Double tmCharge;

    private BigDecimal priceStorage;
    private BigDecimal priceCharge;
    private BigDecimal amountCharge;
    private BigDecimal amountStorage;

    private BigDecimal amountTotal; //这个要计算出来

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

    public Double getTmStorage() {
        return tmStorage;
    }

    public void setTmStorage(Double tmStorage) {
        this.tmStorage = tmStorage;
    }

    public Double getTmCharge() {
        return tmCharge;
    }

    public void setTmCharge(Double tmCharge) {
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

    public BigDecimal getAmountTotal() {
        return this.amountTotal;
    }

    public void setAmountTotal() {
        //Integer totalFee = new BigDecimal(tmStorage).multiply(new BigDecimal(100)).intValue();
        BigDecimal feeStorage = new BigDecimal(tmStorage).multiply(priceStorage);
        BigDecimal feeCharge = new BigDecimal(tmCharge).multiply(priceCharge);
        this.amountTotal = feeStorage.add(feeCharge).setScale(2, BigDecimal.ROUND_HALF_UP);

    }

}
