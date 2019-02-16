package com.gizwits.lease.statistical.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.statistical.dto.CountPeopleEnergyDto;
import com.gizwits.lease.statistical.dto.DataStatisticListDto;
import com.gizwits.lease.statistical.dto.DataStatisticQueryDto;
import com.gizwits.lease.statistical.entity.CountPeopleEnergy;

import java.util.List;

/**
 * <p>
  * 统计数据实体
 * </p>
 *
 * @author gagi
 * @since 2017-07-11
 */
public interface CountPeopleEnergyDao extends BaseMapper<CountPeopleEnergy> {

    List<CountPeopleEnergy> listPage(DataStatisticQueryDto query);

    Integer findTotalSize(DataStatisticQueryDto query);

    //数据统计
    List<CountPeopleEnergyDto> selectCountPeopleEnergy();
}