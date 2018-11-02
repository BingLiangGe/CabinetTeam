package com.gizwits.lease.device.vo;

/**
 * Created by syh 美团测试
 */
public class DeviceOpenDoorVo {
    private Integer doorId;
    private String sno;
    private String userOpenId;

    public Integer getDoorId() {
        return doorId;
    }

    public void setDoorId(Integer doorId) {
        this.doorId = doorId;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getUserOpenId() {
        return userOpenId;
    }

    public void setUserOpenId(String userOpenId) {
        this.userOpenId = userOpenId;
    }
}