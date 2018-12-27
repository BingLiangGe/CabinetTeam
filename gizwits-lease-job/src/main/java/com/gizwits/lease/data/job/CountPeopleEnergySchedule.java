package com.gizwits.lease.data.job;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.statistical.dao.CountPeopleEnergyDao;
import com.gizwits.lease.statistical.entity.CountPeopleEnergy;
import com.gizwits.lease.statistical.service.CountPeopleEnergyService;
import com.gizwits.lease.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class CountPeopleEnergySchedule {

    private static Logger logger = LoggerFactory.getLogger(CountPeopleEnergySchedule.class);

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CountPeopleEnergyDao countPeopleEnergyDao;

    @Autowired
    private CountPeopleEnergyService countPeopleEnergyService;

    @Scheduled(cron = "#{cronConfig.getEveryMin()}")
    public void makeData() {
        logger.info("定时任务CountPeopleEnergySchedule开始执行，时间为："+ DateKit.getTimestampString(new Date()));
        //取各站点数据
        EntityWrapper<Device> deviceEntityWrapper = new EntityWrapper<>();
        deviceEntityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        List<Device> list = deviceService.selectList(deviceEntityWrapper);

        if(!ObjectUtils.isNullOrEmpty(list)){
            for (int i = 0; i < list.size(); i++) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat form = new SimpleDateFormat("yyyy/MM/dd");

                //获取当天已完成订单数(使用次数)
                EntityWrapper<OrderBase> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("sno",list.get(i).getSno()).eq("order_status",5).like("ctime",format.format(new Date()));
                int countUse = orderBaseService.selectCount(entityWrapper);
                //获取使用人数
                int countPeople = orderBaseService.countPeople(5,list.get(i).getSno(),format.format(new Date()));
                EntityWrapper<CountPeopleEnergy> ec = new EntityWrapper<>();
                ec.eq("name",list.get(i).getName())
                .like("ctime",format.format(new Date()));
                CountPeopleEnergy countPeopleE =countPeopleEnergyService.selectOne(ec);
                //构建存储数据
                CountPeopleEnergy countPeopleEnergy = new CountPeopleEnergy();
                if(Objects.nonNull(countPeopleE)){
                    countPeopleEnergy.setId(countPeopleE.getId());
                    countPeopleEnergy.setCountUse(countUse);
                    if(Objects.nonNull(list.get(i).getEnergy())){
                        countPeopleEnergy.setEnergy(list.get(i).getEnergy().doubleValue());
                    }
                    countPeopleEnergy.setCountPeople(countPeople);
                    countPeopleEnergy.setName(list.get(i).getName());
                    countPeopleEnergy.setTimeStr(form.format(new Date()));
                    countPeopleEnergy.setCtime(new Date());
                    countPeopleEnergyService.updateById(countPeopleEnergy);
                }else {
                    countPeopleEnergy.setCountUse(countUse);
                    if(Objects.nonNull(list.get(i).getEnergy())){
                        countPeopleEnergy.setEnergy(list.get(i).getEnergy().doubleValue());
                    }
                    countPeopleEnergy.setCountPeople(countPeople);
                    countPeopleEnergy.setName(list.get(i).getName());
                    countPeopleEnergy.setTimeStr(form.format(new Date()));
                    countPeopleEnergy.setCtime(new Date());
                    countPeopleEnergyDao.insert(countPeopleEnergy);
                }

            }
        }

        logger.info("定时任务CountPeopleEnergySchedule执行结束，时间为："+ DateKit.getTimestampString(new Date()));





    }



}
