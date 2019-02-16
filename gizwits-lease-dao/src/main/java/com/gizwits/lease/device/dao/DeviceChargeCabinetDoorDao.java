package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorQueryDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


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
            @Param("info") String info,
            @Param("tm") Integer tm,
            @Param("gateStat") Integer gate_stat,
            @Param("chargeStat") Integer charge_stat);

    //根据心跳包出入柜子状态
    int insertHeartInfoBySnoAndIdx(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("btype") Integer btype,
            @Param("info") String info,
            @Param("tm") Integer tm,
            @Param("gateStat") Integer gate_stat,
            @Param("chargeStat") Integer charge_stat);

    //更新柜子canUse状态
    int updateCanuseStatus(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("canUse") Integer btype
    );

    //订单完成，仓门打开成功，则更新数据信息
    int updateDoorFinshInfo(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("canUse") Integer btype,
            @Param("tm") Integer tm
    );

    /**
     * 获取充电柜使用中的总数
     * @param sno
     * @return
     */
    int getCabinetDoorUsingCount(
         @Param("sno") String sno
    );
    /**
     * 获取充电柜空闲的总数
     * @param sno
     * @return
     */
    int getCabinetDoorEmptyCount(
            @Param("sno") String sno
    );
    /**
     * 获取充电柜仓门总数
     * @param sno
     * @return
     */
    int getCabinetDoorCount(
            @Param("sno") String sno
    );

    /**
     * 单元仓分页
     *
     * @param pageable
     * @param
     * @return
     */
    List<DeviceCabinetDoorDto> doorPage(Pageable<DeviceCabinetDoorQueryDto> pageable, DeviceCabinetDoorQueryDto queryDto);

}