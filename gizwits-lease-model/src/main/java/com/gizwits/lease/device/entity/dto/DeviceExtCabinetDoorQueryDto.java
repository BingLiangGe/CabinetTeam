package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtCabinetDoorQueryDto {

    @ApiModelProperty("充电站sno")
    private String sno;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }
}
