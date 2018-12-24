package com.gizwits.lease.statistical.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.statistical.dao.CountPeopleEnergyDao;
import com.gizwits.lease.statistical.dto.DataStatisticListDto;
import com.gizwits.lease.statistical.dto.DataStatisticQueryDto;
import com.gizwits.lease.statistical.entity.CountPeopleEnergy;
import com.gizwits.lease.statistical.service.CountPeopleEnergyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CountPeopleEnergyServiecImpl extends ServiceImpl<CountPeopleEnergyDao, CountPeopleEnergy> implements CountPeopleEnergyService {

    @Autowired
    private CountPeopleEnergyDao countPeopleEnergyDao;

    @Override
    public Page<CountPeopleEnergy> getDataListDtoPage(DataStatisticQueryDto dataStatisticQueryDto) {
        Pageable<DataStatisticQueryDto> pageable = new Pageable<>();
        pageable.setCurrent(dataStatisticQueryDto.getCurrentPage());
        pageable.setSize(dataStatisticQueryDto.getPagesize());
        pageable.setQuery(dataStatisticQueryDto);
        DataStatisticQueryDto query = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        query.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        query.setEnd(pageable.getCurrent() * pageable.getSize());
        query.setPagesize(pageable.getSize());
        List<CountPeopleEnergy> orderBaseListDtos = countPeopleEnergyDao.listPage(query);

        Page<CountPeopleEnergy> page = new Page<>();
        page.setSize(pageable.getSize());
        page.setCurrent(pageable.getCurrent());
        page.setRecords(orderBaseListDtos);
        page.setTotal(countPeopleEnergyDao.findTotalSize(pageable.getQuery()));
        return page;
    }

    @Override
    public Page<CountPeopleEnergy> getDataListDtoPage(Pageable<DataStatisticQueryDto> pageable) {

        DataStatisticQueryDto query = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        query.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        query.setEnd(pageable.getCurrent() * pageable.getSize());
        query.setPagesize(pageable.getSize());
        List<CountPeopleEnergy> orderBaseListDtos = countPeopleEnergyDao.listPage(query);
        Page<CountPeopleEnergy> page = new Page<>();
        page.setSize(pageable.getSize());
        page.setCurrent(pageable.getCurrent());
        page.setRecords(orderBaseListDtos);
        page.setTotal(countPeopleEnergyDao.findTotalSize(pageable.getQuery()));
        return page;
    }

}
