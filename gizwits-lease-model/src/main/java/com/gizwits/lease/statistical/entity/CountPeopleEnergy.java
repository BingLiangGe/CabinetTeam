package com.gizwits.lease.statistical.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@TableName("count_people_energy")
public class CountPeopleEnergy extends Model<CountPeopleEnergy> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，id
     */
    @TableId(value="id", type= IdType.AUTO)
    private int id;

    /**
     * 站点名称
     */
    @TableField("name")
    private String name;

    /**
     * 站点名称
     */
    @TableField("cabinet_sno")
    private String cabinetSno;
    /**
     * 站点名称
     */
    @TableField("cabinet_mac")
    private String cabinetMac;
    /**
     * 站点每天使用人数
     */
    @TableField("count_people")
    private Integer countPeople;

    /**
     * 站点每天使用次数
     */
    @TableField("count_use")
    private Integer countUse;

    /**
     * 用电量(kwh)
     */
    @TableField("energy")
    private BigDecimal energy;

    /**
     * 当前时间串
     */
    @TableField("time_str")
    private String timeStr;

    private Date ctime;
    private Date utime;

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCountPeople() {
        return countPeople;
    }

    public void setCountPeople(Integer countPeople) {
        this.countPeople = countPeople;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public Integer getCountUse() {
        return countUse;
    }

    public void setCountUse(Integer countUse) {
        this.countUse = countUse;
    }

    public BigDecimal getEnergy() {
        return energy;
    }

    public void setEnergy(BigDecimal energy) {
        this.energy = energy;
    }

    public String getTimeStr() {
        return timeStr;
    }

    public void setTimeStr(String timeStr) {
        this.timeStr = timeStr;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }
}
