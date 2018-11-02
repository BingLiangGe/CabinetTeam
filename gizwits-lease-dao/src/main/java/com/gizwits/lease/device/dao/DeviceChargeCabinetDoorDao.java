package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.entity.DeviceCharge;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import org.apache.ibatis.annotations.Param;

import java.util.Date;


/**
 * <p>
 * 设备表 Mapper 接口
 * </p>
 *
 * @author syh
 * @since 2017-07-11
 */
public interface DeviceChargeCabinetDoorDao extends BaseMapper<DeviceChargeCabinetDoor> {


    //根据心跳包更新柜子状态
    int updateHeartInfoBySnoAndIdx(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("btype") Integer btype,
            @Param("tm") Integer tm,
            @Param("info") String info);

    //根据心跳包出入柜子状态
    int insertHeartInfoBySnoAndIdx(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("btype") Integer btype,
            @Param("tm") Integer tm,
            @Param("info") String info);

    //更新柜子canUse状态
    int updateCanuseStatus(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("canUse") Integer btype
    );

}