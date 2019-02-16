package com.gizwits.lease.statistical.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class CountPeopleEnergyDto {

    private String sno;
    private String mac;
    /**
     * 站点名称
     */
    private String name;//设备名称
    private Integer doors;//仓门数
    /**
     * 用电量(kwh)
     */
    private BigDecimal energy;
    private String rssi;//信号强度

    private Integer id;
    /**
     * 站点名称
     */
    private String cabinetMac;
    /**
     * 站点每天使用人数
     */
    private Integer countPeople;

    /**
     * 站点每天使用次数
     */
    private Integer countUse;


    /**
     * 当前时间串
     */
    private String timeStr;

    private Date ctime;
    private Date utime;

}
