package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author yuqing
 * @date 2018-04-17
 */
@Data
public class DeviceExtCabinetDto extends DeviceBaseDto {

    /**
     * 设备序列号
     */
    private String sno;
    /**
     * 柜门数量
     */
    private Integer doors;
    /**
     * 电池数据
     */
    private Integer batterys;
    /**
     * 可还电池数
     */
    private Integer repayAvail;
    /**
     * 可借电池数
     */
    private Integer borrowAvail;
    /**
     * 是否可换
     */
    private Boolean exchangeAvail;

    private Boolean showInClient;

    private String province;

    private String city;

    private String area;

    private String address;

    private Integer type;

    //syh 充电柜状态信息添加
    private Integer using; //空柜子数
    private Integer empty; //在用柜子数
    //syh 0906
    private BigDecimal energy;
    private String rssi;

    private BigDecimal priceStorage;
    private BigDecimal priceCharge;


    @ApiModelProperty("行政区地址")
    private String region;
}