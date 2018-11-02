package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public class DeviceExtCabinetQueryDto {

    @ApiModelProperty("搜索类型，name：柜点名称；doors：柜门数量；mac：MAC地址")
    private String search;

    @ApiModelProperty("搜索关键字")
    private String keyword;

    @ApiModelProperty("在线状态：1：在线，2：离线")
    private Integer status;

    @ApiModelProperty("省或直辖市")
    private String province;

    @ApiModelProperty("市")
    private String city;

    @ApiModelProperty("区")
    private String area;

    private List<String> snos;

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

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public List<String> getSnos() {
        return snos;
    }

    public void setSnos(List<String> snos) {
        this.snos = snos;
    }
}
