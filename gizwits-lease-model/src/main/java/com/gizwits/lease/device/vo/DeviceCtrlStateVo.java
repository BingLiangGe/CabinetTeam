package com.gizwits.lease.device.vo;

import io.swagger.models.auth.In;

/**
 * Created by syh 充电柜下单传递参数vo
 */
public class DeviceCtrlStateVo {

    private String orderNo;
    private Integer btype;
    private Integer tm;
    private Integer idx;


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
}