package com.gizwits.lease.data.job;


import cn.jpush.api.device.OnlineStatus;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.statistical.dao.CountPeopleEnergyDao;
import com.gizwits.lease.statistical.dto.CountPeopleEnergyDto;
import com.gizwits.lease.statistical.entity.CountPeopleEnergy;
import com.gizwits.lease.statistical.service.CountPeopleEnergyService;
import com.gizwits.lease.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class CountPeopleEnergySchedule {

    private static Logger logger = LoggerFactory.getLogger(CountPeopleEnergySchedule.class);

    @Autowired
    private CountPeopleEnergyDao countPeopleEnergyDao;


    @Autowired
    private CountPeopleEnergyService countPeopleEnergyService;

    @Scheduled(cron = " 30 0 0/1 * * ? ")
    public void makeData() {
        logger.info("定时任务CountPeopleEnergySchedule开始执行，时间为："+ DateKit.getTimestampString(new Date()));
        //取各站点数据
        /*List<DeviceExtCabinetDto> list = deviceDao.selectCabinetListIsOnline();
        logger.info("==={}===", JSONObject.toJSONString(list));*/
        SimpleDateFormat form = new SimpleDateFormat("yyyy/MM/dd");
        Date time = new Date();
        String timestr = form.format(new Date());
        List<CountPeopleEnergyDto> energyDtoList = countPeopleEnergyDao.selectCountPeopleEnergy();//查询统计数据结果
        List<CountPeopleEnergy> CountPeopleEnergyList = new ArrayList<>();

        for (CountPeopleEnergyDto energyDto : energyDtoList) {
            CountPeopleEnergy countPeopleE = new CountPeopleEnergy();
            logger.info("更新站点统计：{},{}", energyDto.getName(), energyDto.getId());
            if (Objects.nonNull(energyDto.getId())) {
                countPeopleE.setId(energyDto.getId());
            } else {
                countPeopleE.setCtime(time);
            }
            countPeopleE.setUtime(time);
            countPeopleE.setCabinetSno(energyDto.getSno());
            countPeopleE.setCabinetMac(energyDto.getMac());
            countPeopleE.setName(energyDto.getName());
            countPeopleE.setCountPeople(energyDto.getCountPeople());
            countPeopleE.setCountUse(energyDto.getCountUse());
            countPeopleE.setEnergy(energyDto.getEnergy());
            countPeopleE.setTimeStr(timestr);
            CountPeopleEnergyList.add(countPeopleE);
        }
        if (CountPeopleEnergyList.size() > 0) {
            countPeopleEnergyService.insertOrUpdateBatch(CountPeopleEnergyList);
        }

        /*if (!ObjectUtils.isNullOrEmpty(list)) {
            for (DeviceExtCabinetDto device : list) {
                //获取当天已完成订单数(使用次数)
                EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("mac", device.getMac()).eq("order_status", OrderStatus.FINISH.getCode()).like("ctime", time);
                int countUse = orderBaseService.selectCount(entityWrapper);
                //获取使用人数
                int countPeople = orderBaseService.countPeople(OrderStatus.FINISH.getCode(), device.getSno(), time);
                EntityWrapper<CountPeopleEnergy> ec = new EntityWrapper<>();
                ec.eq("cabinet_mac", device.getMac())
                        .like("ctime", time);
                CountPeopleEnergy countPeopleE =countPeopleEnergyService.selectOne(ec);
                logger.info("countPeopleE:{}", JSONObject.toJSONString(countPeopleE));
                //构建存储数据
                if(Objects.nonNull(countPeopleE)){
                    logger.info("更新站点统计：{}", device.getName());
                    countPeopleE.setCabinetMac(device.getMac());
                    countPeopleE.setCabinetSno(device.getSno());
                    countPeopleE.setCountUse(countUse);//每日站点订单数
                    if (Objects.nonNull(device.getEnergy())) {
                        countPeopleE.setEnergy(device.getEnergy());
                    }
                    countPeopleE.setCountPeople(countPeople);//每日站点使用人数
                    countPeopleE.setName(device.getName());
                    countPeopleE.setTimeStr(timestr);
                    countPeopleE.setUtime(new Date());
                    countPeopleEnergyService.updateById(countPeopleE);
                }else {
                    logger.info("新增站点统计：{}", device.getName());
                    countPeopleE = new CountPeopleEnergy();
                    countPeopleE.setCabinetMac(device.getMac());
                    countPeopleE.setCabinetSno(device.getSno());
                    countPeopleE.setCountUse(countUse);//每日站点订单数
                    if (Objects.nonNull(device.getEnergy())) {
                        countPeopleE.setEnergy(device.getEnergy());
                    }
                    countPeopleE.setCountPeople(countPeople);//每日站点使用人数
                    countPeopleE.setName(device.getName());
                    countPeopleE.setTimeStr(timestr);
                    countPeopleE.setCtime(new Date());
                    countPeopleEnergyService.insert(countPeopleE);
                }
            }
        }*/

        logger.info("定时任务CountPeopleEnergySchedule执行结束，时间为："+ DateKit.getTimestampString(new Date()));
    }



}
