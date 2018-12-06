package com.gizwits.boot.gen;

import com.gizwits.lease.Application;
import com.gizwits.lease.order.dao.OrderAbnormalReasonDao;
import com.gizwits.lease.order.service.OrderAbnormalReasonService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.report.dto.DoorHttpReportDto;
import com.gizwits.lease.report.entity.EntityMap;
import com.gizwits.lease.report.entity.OrderAbnormalReason;
import com.gizwits.lease.statistical.dao.CountPeopleEnergyDao;
import com.gizwits.lease.statistical.entity.CountPeopleEnergy;
import com.gizwits.lease.utils.CalendarUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OrderAbnormalReasonService测试类
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
@Transactional
public class OrderAbnormalReasonServiceImplTest {

    @Autowired
    private OrderAbnormalReasonService reasonService;

    @Autowired
    private OrderAbnormalReasonDao orderAbnormalReasonDao;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private CountPeopleEnergyDao countPeopleEnergyDao;

    @Test
    public void saveTest() {


        /*DoorHttpReportDto dto = new DoorHttpReportDto();
        dto.setOrderNo("1015343273620564962");
        dto.setAbnormalCode("10001");
        dto.setSno("SNO100001");
        dto.setMac("MAC10001");
        dto.setIdx(5);
        dto.setAbnormalReason("开门故障");
//        reasonService.failureOpenDoor(dto);
        //构建实体
        OrderAbnormalReason report = new OrderAbnormalReason();
        report.setCtime(new Date());
        report.setOrderNo(dto.getOrderNo());
        report.setAbnormalCode(dto.getAbnormalCode());
        report.setSno(dto.getSno());
        report.setMac(dto.getMac());
        report.setIdx(dto.getIdx());
        report.setAbnormalReason(dto.getAbnormalReason());
        //reasonService.insert(report);
        Assert.assertEquals(true,reasonService.insert(report));*/

       /* List<EntityMap> list = orderAbnormalReasonDao.countBySno(CalendarUtils.getYesterday());
        Assert.assertNotEquals(null,list);
        for (EntityMap map :list) {
            System.out.println(map.getIdx()+";"+map.getSno()+";"+map.getCounts());
        }*/

      /*  String sno = "27723986335316304703";
        String timsStr = "2018-10-15";
        int i = orderBaseService.countPeople(5,sno,timsStr);
        Assert.assertEquals(8,i);*/
        CountPeopleEnergy countPeopleEnergy = new CountPeopleEnergy();
        countPeopleEnergy.setName("AAAAa");
        countPeopleEnergy.setCountPeople(122);
        countPeopleEnergyDao.insert(countPeopleEnergy);

    }


}
