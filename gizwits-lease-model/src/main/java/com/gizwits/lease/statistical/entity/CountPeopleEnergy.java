package com.gizwits.lease.statistical.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

@TableName("count_people_energy")
public class CountPeopleEnergy extends Model<CountPeopleEnergy> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private int id;

    /**
     * 站点名称
     */
    @TableField("name")
    private String name;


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
    private Double energy;

    /**
     * 当前时间串
     */
    @TableField("time_str")
    private String timeStr;

    private Date ctime;

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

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

    public Integer getCountUse() {
        return countUse;
    }

    public void setCountUse(Integer countUse) {
        this.countUse = countUse;
    }

    public Double getEnergy() {
        return energy;
    }

    public void setEnergy(Double energy) {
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
}
