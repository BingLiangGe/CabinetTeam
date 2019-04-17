package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceChargeCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceCabinetDoorQueryDto;
import org.apache.ibatis.annotations.Param;
import sun.plugin.javascript.navig.Array;

import java.util.Collection;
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
    Integer updateHeartInfoBySnoAndIdx(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("btype") Integer btype,
            @Param("info") String info,
            @Param("tm") Integer tm,
            @Param("gateStat") Integer gate_stat,
            @Param("chargeStat") Integer charge_stat);

    //根据心跳包更新柜子通讯故障
    Integer updateHeartInfoBySnoAndIdxsToStatus(
            @Param("sno") String sno,
            @Param("idxs") Object[] idxs);
    //根据心跳包出入柜子状态
    Integer insertHeartInfoBySnoAndIdx(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("btype") Integer btype,
            @Param("info") String info,
            @Param("tm") Integer tm,
            @Param("gateStat") Integer gate_stat,
            @Param("chargeStat") Integer charge_stat);

    //更新柜子canUse状态
    Integer updateCanuseStatus(
            @Param("sno") String sno,
            @Param("idx") Integer idx,
            @Param("canUse") Integer btype
    );

    //订单完成，仓门打开成功，则更新数据信息
    Integer updateDoorFinshInfo(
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
    Integer getCabinetDoorUsingCount(
         @Param("sno") String sno
    );
    /**
     * 获取充电柜空闲的总数
     * @param sno
     * @return
     */
    Integer getCabinetDoorEmptyCount(
            @Param("sno") String sno
    );
    /**
     * 获取充电柜仓门总数
     * @param sno
     * @return
     */
    Integer getCabinetDoorCount(
            @Param("sno") String sno
    );

    /**
     * 单元仓分页
     * @param pageable
     * @param
     * @return
     */
    List<DeviceCabinetDoorDto> doorPage(Pageable<DeviceCabinetDoorQueryDto> pageable, DeviceCabinetDoorQueryDto queryDto);

}