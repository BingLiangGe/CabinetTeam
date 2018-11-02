package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.NotBlank;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtBatteryUpdateDto {

    @ApiModelProperty("电池sno")
    @NotBlank
    private String sno;

    @ApiModelProperty("电池MAC")
    @NotBlank
    private String mac;

    @NotBlank
    @ApiModelProperty("电池条码")
    private String barCode;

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

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }
}
