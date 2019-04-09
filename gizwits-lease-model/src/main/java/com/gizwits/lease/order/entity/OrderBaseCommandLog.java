package com.gizwits.lease.order.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;

/**
 * <p>
 * 订单表command，用户操作日志
 * </p>
 *
 * @author fuzball
 * @since 2019-04-01
 */
@TableName("order_base_command_log")
public class OrderBaseCommandLog extends Model<OrderBaseCommandLog> {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    @TableId("order_no")
    private String orderNo;
    /**
     * 上报时间
     */
    private Date ctime;
    /**
     * 上报的柜子Mac地址
     */
    @TableField("cabinet_mac")
    private String cabinetMac;
    /**
     * 上报的柜子单元仓编号
     */
    @TableField("cabinet_door")
    private Integer cabinetDoor;
    /**
     * 上报的电池条码
     */
    @TableField("bar_code")
    private String barCode;
    /**
     * 上报类型 借/还 操作
     */
    private Integer type;
    /**
     * 错误码
     */
    @TableField("err_code")
    private String errCode;
    /**
     * 异常上报内容
     */
    private String message;
    /**
     * 上报原始数据内容
     */
    @TableField("data_info")
    private String dataInfo;


    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Integer getCabinetDoor() {
        return cabinetDoor;
    }

    public void setCabinetDoor(Integer cabinetDoor) {
        this.cabinetDoor = cabinetDoor;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getErrCode() {
        return errCode;
    }

    public void setErrCode(String errCode) {
        this.errCode = errCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDataInfo() {
        return dataInfo;
    }

    public void setDataInfo(String dataInfo) {
        this.dataInfo = dataInfo;
    }

    @Override
    protected Serializable pkVal() {
        return this.orderNo;
    }

}
