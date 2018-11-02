package com.gizwits.lease.user.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;


import java.util.Date;

/* syh 美团测试 */
@TableName(value = "mt_user_log")
public class MtUserLog extends Model<MtUserLog> {

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    @TableField("mt_uid")
    private Integer mtUid;

    @TableField("ctime")
    private Date ctime;

    public Integer getId()
    {
        return id;
    }

    public void setId(Integer id)
    {
        this.id = id;
    }

    public Integer getMtUid()
    {
        return mtUid;
    }

    public void setMtUid(Integer mtUid)
    {
        this.mtUid = mtUid;
    }

    public Date getCtime()
    {
        return ctime;
    }

    public void setCtime(Date ctime)
    {
        this.ctime = ctime;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}
