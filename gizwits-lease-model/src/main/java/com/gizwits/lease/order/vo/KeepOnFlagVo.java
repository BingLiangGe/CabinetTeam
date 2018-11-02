package com.gizwits.lease.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.product.entity.ProductServiceMode;
import com.gizwits.lease.product.vo.AppProductServiceDetailVo;
import com.gizwits.lease.product.vo.ProductServiceDetailVo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * syh bug
 */
public class KeepOnFlagVo {


    private String orderNo;
    private Integer flag;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }
}
