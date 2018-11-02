package com.gizwits.lease.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiParam;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单详情dto
 * Created by yinhui on 2017/7/20.
 */
public class OrderDetailDto implements Serializable{
    private String orderNo;
    private String userName;
    private String deviceLaunchArea;
    private String deviceMac;
    private Double pay;
    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date payTime;
    private Integer payTypeCode;
    private String payType;
    private String serviceMode;
    private Integer status;
    private String orderStatus;
    @ApiModelProperty("下单时间")
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date orderTime;
    private String servicetype;
    private Long deviceUseTime;
    private String abnormalReasonDesc;

    @ApiModelProperty("卡券优惠金额")
    private BigDecimal cardDiscount;

    private String barCode;
    @ApiModelProperty("租借地点")
    private String leaseLocation;

    /**
     * 租借时间
     */
    @ApiModelProperty("租借时间")
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date rentalTime;
    /**
     * 归还时间
     */
    @ApiModelProperty("归还时间")
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date reTurnTime;
    /**
     * 归还地点
     */
    @ApiModelProperty("归还地点")
    private String returnPlace;

    public String getAbnormalReasonDesc() {
        return abnormalReasonDesc;
    }

    public void setAbnormalReasonDesc(String abnormalReasonDesc) {
        this.abnormalReasonDesc = abnormalReasonDesc;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getDeviceLaunchArea() {
        return deviceLaunchArea;
    }

    public void setDeviceLaunchArea(String deviceLaunchArea) {
        this.deviceLaunchArea = deviceLaunchArea;
    }

    public String getDeviceMac() {
        return deviceMac;
    }

    public void setDeviceMac(String deviceMac) {
        this.deviceMac = deviceMac;
    }

    public Double getPay() {
        return pay;
    }

    public void setPay(Double pay) {
        this.pay = pay;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    public Integer getPayTypeCode() {
        return payTypeCode;
    }

    public void setPayTypeCode(Integer payTypeCode) {
        this.payTypeCode = payTypeCode;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public String getServiceMode() {
        return serviceMode;
    }

    public void setServiceMode(String serviceMode) {
        this.serviceMode = serviceMode;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    public Long getDeviceUseTime() {return deviceUseTime;}

    public void setDeviceUseTime(Long deviceUseTime) {this.deviceUseTime = deviceUseTime;}

    public String getServicetype() {
        return servicetype;
    }

    public void setServicetype(String servicetype) {
        this.servicetype = servicetype;
    }

    public BigDecimal getCardDiscount() {
        return cardDiscount;
    }

    public void setCardDiscount(BigDecimal cardDiscount) {
        this.cardDiscount = cardDiscount;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getLeaseLocation() {
        return leaseLocation;
    }

    public void setLeaseLocation(String leaseLocation) {
        this.leaseLocation = leaseLocation;
    }

    public Date getRentalTime() {
        return rentalTime;
    }

    public void setRentalTime(Date rentalTime) {
        this.rentalTime = rentalTime;
    }

    public Date getReTurnTime() {
        return reTurnTime;
    }

    public void setReTurnTime(Date reTurnTime) {
        this.reTurnTime = reTurnTime;
    }

    public String getReturnPlace() {
        return returnPlace;
    }

    public void setReturnPlace(String returnPlace) {
        this.returnPlace = returnPlace;
    }
}
