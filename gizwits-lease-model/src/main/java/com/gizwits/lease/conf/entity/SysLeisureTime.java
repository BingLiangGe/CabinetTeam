package com.gizwits.lease.conf.entity;


import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 订单计费闲是时段配置表
 * </p>
 *
 * @author zsy
 * @since 2018-12-19
 */
@TableName("sys_leisure_time")
public class SysLeisureTime extends Model<SysLeisureTime> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，id
     */
    @TableId(value="id", type= IdType.AUTO)
    private int id;

    /**
     * 闲时开始时间（几点）
     */
    @TableField("start")
    private Integer start;

    /**
     * 闲时结束时间（几点）
     */
    @TableField("end")
    private Integer end;

    public Integer getStart() {
        return start;
    }

    public void setStart(Integer start) {
        this.start = start;
    }

    public Integer getEnd() {
        return end;
    }

    public void setEnd(Integer end) {
        this.end = end;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
