package com.gizwits.lease.device.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtBatteryQueryDto {

    @ApiModelProperty("搜索类型，barCode：电池条码；location：位置，坐标的格式是latitude,longitude；mac：MAC地址")
    private String search;

    @JsonIgnore
    private String longitude;

    @JsonIgnore
    private String latitude;

    @ApiModelProperty("搜索关键字")
    private String keyword;

    @ApiModelProperty("在线状态：2：离线，8：正常，6：故障，9：报警")
    private Integer status;

    private List<String> snos;

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<String> getSnos() {
        return snos;
    }

    public void setSnos(List<String> snos) {
        this.snos = snos;
    }
}
