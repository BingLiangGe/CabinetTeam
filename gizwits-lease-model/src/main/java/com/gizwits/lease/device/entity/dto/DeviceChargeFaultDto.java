package com.gizwits.lease.device.entity.dto;

import java.util.List;

public class DeviceChargeFaultDto {

    /**
     * sno码
     */
    private List<String> snos;

    /**
     * 1,正常；6，故障
     */
    private Integer state;

    public List<String> getSnos() {
        return snos;
    }

    public void setSnos(List<String> snos) {
        this.snos = snos;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }
}
