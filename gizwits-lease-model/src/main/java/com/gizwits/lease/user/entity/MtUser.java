package com.gizwits.lease.user.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.lang.annotation.Target;
import java.util.Date;

/**
 * Author: syh 美团用户表
 * date 2018-08-01
 */
@TableName(value = "mt_user")
public class MtUser extends Model<MtUser> {

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    @TableField("uid")
    private Integer uid;

    @TableField("openid")
    private String openid;

    @TableField("sno")
    private String sno;

    @TableField("index")
    private Integer index;

    public Integer getId()
    {
        return id;
    }

    public void setId(Integer id)
    {
        this.id = id;
    }

    public Integer getUid()
    {
        return uid;
    }

    public void setUid(Integer uid)
    {
        this.uid = uid;
    }

    public String getOpenid()
    {
        return openid;
    }

    public void setOpenid(String openid)
    {
        this.openid = openid;
    }

    public String getSno()
    {
        return sno;
    }

    public void setSno(String sno)
    {
        this.sno = sno;
    }

    public Integer getIndex()
    {
        return index;
    }

    public void setIndex(Integer index)
    {
        this.index = index;
    }



    @Override
    protected Serializable pkVal() {
        return this.id;
    }
}
