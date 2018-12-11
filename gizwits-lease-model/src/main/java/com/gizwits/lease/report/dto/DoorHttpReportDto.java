package com.gizwits.lease.report.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

/**
 *
 *
 * @author zsy
 *
 */

public class DoorHttpReportDto {

    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 异常原因状态码
     */
    private String type;

    /**
     * MAC地址
     */
    private String mac;
    /**
     * 柜子仓门
     */
    private Integer idx;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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


}
