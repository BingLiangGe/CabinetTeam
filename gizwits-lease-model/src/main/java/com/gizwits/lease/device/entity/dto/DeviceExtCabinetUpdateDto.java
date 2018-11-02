package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public class DeviceExtCabinetUpdateDto {

    @NotNull
    @NotBlank
    @ApiModelProperty("设备序列号")
    private String sno;

    @NotNull
    @NotBlank
    @Size(max = 20)
    @ApiModelProperty("站点名称")
    private String name;

    @NotNull(message = "请填写完整的行政区")
    @ApiModelProperty("行政区-省")
    private String province;

    @NotNull(message = "请填写完整的行政区")
    @ApiModelProperty("行政区-市")
    private String city;

    @NotNull(message = "请填写完整的行政区")
    @ApiModelProperty("行政区-区")
    private String area;

    @ApiModelProperty("详细地址")
    private String address;

    @ApiModelProperty("是否展示在客户端")
    private Boolean showInClient;

    @ApiModelProperty("经度")
    private String longitude;

    @ApiModelProperty("纬度")
    private String latitude;

    @ApiModelProperty("充电价格")
    private BigDecimal priceCharge;

    @ApiModelProperty("储物价格")
    private BigDecimal priceStorage;



    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProvince() { return province; }

    public void setProvince(String province) { this.province = province; }

    public String getCity() { return city; }

    public void setCity(String city) { this.city = city; }

    public String getArea() { return area; }

    public void setArea(String area) { this.area = area; }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getShowInClient() {
        return showInClient;
    }

    public void setShowInClient(Boolean showInClient) {
        this.showInClient = showInClient;
    }

    public String getLongitude() { return longitude; }

    public void setLongitude(String longitude) { this.longitude = longitude; }

    public String getLatitude() { return latitude; }

    public void setLatitude(String latitude) { this.latitude = latitude; }

    public BigDecimal getPriceCharge() { return priceCharge; }
    public void setPriceCharge(BigDecimal priceCharge) { this.priceCharge = priceCharge; }

    public BigDecimal getPriceStorage() { return priceStorage; }
    public void setPriceStorage(BigDecimal priceStorage) { this.priceStorage = priceStorage; }
}
