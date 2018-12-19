package com.gizwits.lease.device.entity.dto;

import java.util.List;

public class DeviceChargeFaultDto {

    /** sno码 */
    private String sno;

    /** 4,空闲；6，故障 */
    private Integer state;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }
}
