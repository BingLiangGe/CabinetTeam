package com.gizwits.lease.device.entity.dto;

import java.util.List;

/**
 * Dto - syh 柜子可用与否详情
 *
 * @author syh
 * @date 2018/08/09
 */
public class DoorsAllDetailDto {


    //syh 2018.10.08加上站点名称
    private String deviceName;

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    private List<DoorsDetailDto> doorsDetailDtos;

    public List<DoorsDetailDto> getDoorsDetailDtos() {
        return doorsDetailDtos;
    }

    public void setDoorsDetailDtos(List<DoorsDetailDto> doorsDetailDtos) {
        this.doorsDetailDtos = doorsDetailDtos;
    }


}
