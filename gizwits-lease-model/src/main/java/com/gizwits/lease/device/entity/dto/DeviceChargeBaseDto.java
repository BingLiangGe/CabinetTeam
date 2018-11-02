package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author syh 充电柜信息Dto
 * @date 2018-04-20
 */
public class DeviceChargeBaseDto {

    private String sno;

    private String mac;



    private Date ctime;

    private Date utime;

    private Integer workStatus;

    private Integer onlineStatus;

    private Integer faultStatus;



    private List<ProductServiceDetailForDeviceDto> serviceMode;


    public List<ProductServiceDetailForDeviceDto> getServiceMode() {
        return serviceMode;
    }

    public void setServiceMode(List<ProductServiceDetailForDeviceDto> serviceMode) {
        this.serviceMode = serviceMode;
    }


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


    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Integer getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(Integer workStatus) {
        this.workStatus = workStatus;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public Integer getFaultStatus() {
        return faultStatus;
    }

    public void setFaultStatus(Integer faultStatus) {
        this.faultStatus = faultStatus;
    }

}
