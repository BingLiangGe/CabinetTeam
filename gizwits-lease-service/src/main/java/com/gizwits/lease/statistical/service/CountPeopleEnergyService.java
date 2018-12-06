package com.gizwits.lease.statistical.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.statistical.dto.DataStatisticListDto;
import com.gizwits.lease.statistical.dto.DataStatisticQueryDto;
import com.gizwits.lease.statistical.entity.CountPeopleEnergy;


/**
 * 数据统计service
 */
public interface CountPeopleEnergyService extends IService<CountPeopleEnergy> {

    /**
     * 数据统计list
     *
     * @param dataStatisticQueryDto
     * @return
     */
    Page<CountPeopleEnergy> getDataListDtoPage(DataStatisticQueryDto dataStatisticQueryDto);

}
