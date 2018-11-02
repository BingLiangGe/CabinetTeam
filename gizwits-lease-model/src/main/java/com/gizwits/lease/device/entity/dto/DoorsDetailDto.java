package com.gizwits.lease.device.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.manager.dto.OperatorExtDto;
import com.gizwits.lease.product.dto.ProductCommandForDeviceDetailDto;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Dto - syh 柜子可用与否详情
 *
 * @author syh
 * @date 2018/08/09
 */
public class DoorsDetailDto {


    private Integer idx; //柜子编号

    private Integer canUse; //是否能使用 0-不能 1-能

    private Integer status;  //是否故障 0-正常 1-故障

    private Integer btype;      //电池类型



    public Integer getIdx()
    {
        return idx;
    }

    public void setIdx(Integer idx)
    {
        this.idx = idx;
    }
    public Integer getBtype()
    {
        return btype;
    }

    public void setBtype(Integer btype)
    {
        this.btype = btype;
    }

    public Integer getStatus()
    {
        return status;
    }

    public void setStatus(Integer status)
    {
        this.status = status;
    }

    public Integer getCanUse()
    {
        return canUse;
    }

    public void setCanUse(Integer canUse)
    {
        this.canUse = canUse;
    }


}
